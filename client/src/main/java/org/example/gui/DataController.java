package org.example.gui;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.example.client.api.ApiClient;
import org.example.client.api.ContactDto;
import org.example.client.api.ContactTypes;
import org.example.gui.AppContext;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

public class DataController {

    private static final String ALL_TYPES = "все типы";
    private static final String NO_DATE = "—";
    private static final DateTimeFormatter MODIFIED_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.systemDefault());

    private static final FileChooser.ExtensionFilter JSON_FILTER =
            new FileChooser.ExtensionFilter("JSON (*.json)", "*.json");
    private static final FileChooser.ExtensionFilter BIN_FILTER =
            new FileChooser.ExtensionFilter("Binary (*.bin)", "*.bin");
    private static final FileChooser.ExtensionFilter ALL_FILTER =
            new FileChooser.ExtensionFilter("JSON и Binary (*.json, *.bin)", "*.json", "*.bin");

    private final ApiClient api = AppContext.api();

    @FXML private Node root;
    @FXML private Label statusLabel;
    @FXML private ChoiceBox<String> typeFilter;
    @FXML private TextField organizationFilter;
    @FXML private TextField nameFilter;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    @FXML private TableView<ContactDto> contactsTable;
    @FXML private TableColumn<ContactDto, String> typeColumn;
    @FXML private TableColumn<ContactDto, String> nameColumn;
    @FXML private TableColumn<ContactDto, String> phoneColumn;
    @FXML private TableColumn<ContactDto, String> emailColumn;
    @FXML private TableColumn<ContactDto, String> organizationColumn;
    @FXML private TableColumn<ContactDto, String> positionColumn;
    @FXML private TableColumn<ContactDto, String> corpPhoneColumn;
    @FXML private TableColumn<ContactDto, String> noteColumn;
    @FXML private TableColumn<ContactDto, String> modifiedColumn;

    @FXML
    public void initialize() {
        contactsTable.setPlaceholder(new Label("Контактов нет"));

        bind(typeColumn, contact -> ContactTypes.label(contact.type()));
        bind(nameColumn, ContactDto::name);
        bind(phoneColumn, ContactDto::phone);
        bind(emailColumn, ContactDto::email);
        bind(organizationColumn, ContactDto::organization);
        bind(positionColumn, ContactDto::position);
        bind(corpPhoneColumn, ContactDto::corpPhone);
        bind(noteColumn, ContactDto::note);
        bind(modifiedColumn, contact -> formatModified(contact.modified()));

        typeFilter.getItems().addAll(ALL_TYPES, ContactTypes.REGULAR, ContactTypes.CORPORATE, ContactTypes.EMERGENCY);
        typeFilter.setValue(ALL_TYPES);

        editButton.setDisable(true);
        deleteButton.setDisable(true);
        contactsTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selected) -> {
            editButton.setDisable(!ContactTypes.isEditable(selected));
            deleteButton.setDisable(selected == null);
        });

        reload();
    }

    private static void bind(TableColumn<ContactDto, String> column, Function<ContactDto, String> getter) {
        column.setCellValueFactory(cell -> {
            String value = getter.apply(cell.getValue());
            return new ReadOnlyStringWrapper(value == null ? "" : value);
        });
    }

    private static String formatModified(long millis) {
        return millis == 0 ? NO_DATE : MODIFIED_FORMAT.format(Instant.ofEpochMilli(millis));
    }

    private void reload() {
        String type = ALL_TYPES.equals(typeFilter.getValue()) ? null : typeFilter.getValue();
        String organization = organizationFilter.getText();
        String name = nameFilter.getText();

        org.example.client.gui.Async.call(root, statusLabel, () -> api.findAll(type, organization, name), contacts -> {
            contactsTable.getItems().setAll(contacts);
            statusLabel.setText("Контактов: " + contacts.size());
        });
    }

    @FXML
    protected void onRefreshClick() {
        reload();
    }

    @FXML
    protected void onApplyFilterClick() {
        reload();
    }

    @FXML
    protected void onResetFilterClick() {
        typeFilter.setValue(ALL_TYPES);
        organizationFilter.clear();
        nameFilter.clear();
        reload();
    }

    @FXML
    protected void onAddClick(ActionEvent event) {
        ContactDto contact = org.example.client.gui.ContactDialog.show(windowOf(event), "Добавление контакта", null);
        if (contact == null) {
            return;
        }
        org.example.client.gui.Async.call(root, statusLabel, () -> api.create(contact), created -> reload());
    }

    @FXML
    protected void onEditClick(ActionEvent event) {
        ContactDto selected = contactsTable.getSelectionModel().getSelectedItem();
        if (!ContactTypes.isEditable(selected)) {
            return;
        }
        ContactDto updated = org.example.client.gui.ContactDialog.show(windowOf(event), "Редактирование контакта", selected);
        if (updated == null) {
            return;
        }
        org.example.client.gui.Async.call(root, statusLabel, () -> api.update(selected.name(), updated), result -> reload());
    }

    @FXML
    protected void onDeleteClick() {
        ContactDto selected = contactsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить контакт «" + selected.name() + "»?", ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText(null);
        if (confirm.showAndWait().filter(button -> button == ButtonType.OK).isEmpty()) {
            return;
        }
        org.example.client.gui.Async.callVoid(root, statusLabel, () -> api.delete(selected.name()), this::reload);
    }

    @FXML
    protected void onExportClick(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Экспорт контактов");
        chooser.getExtensionFilters().addAll(JSON_FILTER, BIN_FILTER);
        File chosen = chooser.showSaveDialog(windowOf(event));
        if (chosen == null) {
            return;
        }
        Path file = withExtension(chosen.toPath(), chooser.getSelectedExtensionFilter());
        String format = formatOf(file);

        org.example.client.gui.Async.call(root, statusLabel, () -> {
            byte[] content = api.export(format);
            Files.write(file, content);
            return content.length;
        }, size -> showInfo("Экспорт завершён", "Файл: " + file + "\nРазмер: " + size + " байт"));
    }

    @FXML
    protected void onImportClick(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Импорт контактов");
        chooser.getExtensionFilters().addAll(ALL_FILTER, JSON_FILTER, BIN_FILTER);
        File chosen = chooser.showOpenDialog(windowOf(event));
        if (chosen == null) {
            return;
        }
        Path file = chosen.toPath();

        org.example.client.gui.Async.call(root, statusLabel,
                () -> api.importFile(file.getFileName().toString(), Files.readAllBytes(file)),
                result -> {
                    showInfo("Импорт завершён", "Версия файла: " + result.fileVersion()
                            + "\nЗагружено контактов: " + result.loaded());
                    reload();
                });
    }

    @FXML
    protected void onBackClick(ActionEvent event) throws IOException {
        Parent main = FXMLLoader.load(Objects.requireNonNull(DataController.class.getResource("main-view.fxml")));
        ((Node) event.getSource()).getScene().setRoot(main);
    }

    @FXML
    private void onExitClick() {
        Platform.exit();
    }

    private static Window windowOf(ActionEvent event) {
        return ((Node) event.getSource()).getScene().getWindow();
    }

    /** Диалог не везде сам дописывает расширение. */
    private static Path withExtension(Path path, FileChooser.ExtensionFilter filter) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".json") || name.endsWith(".bin")) {
            return path;
        }
        return path.resolveSibling(path.getFileName() + (filter == BIN_FILTER ? ".bin" : ".json"));
    }

    private static String formatOf(Path file) {
        return file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".bin") ? "bin" : "json";
    }

    private static void showInfo(String title, String text) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }
}