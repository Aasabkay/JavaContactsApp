package org.example.gui;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.io.CSVWriter;
import org.example.model.Contact;
import org.example.model.Editable;
import org.example.structure.Tree;
import javafx.concurrent.Task;
import javafx.stage.Window;
import java.nio.file.Path;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class DataController {

    private final Tree contacts = ContactStorage.contacts();

    @FXML private TableView<Contact> contactsTable;

    @FXML private TableColumn<Contact, String> typeColumn;
    @FXML private TableColumn<Contact, String> nameColumn;
    @FXML private TableColumn<Contact, String> phoneColumn;
    @FXML private TableColumn<Contact, String> emailColumn;
    @FXML private TableColumn<Contact, String> organizationColumn;
    @FXML private TableColumn<Contact, String> positionColumn;
    @FXML private TableColumn<Contact, String> corpPhoneColumn;
    @FXML private TableColumn<Contact, String> noteColumn;
    @FXML private TableColumn<Contact, String> modifiedColumn;

    @FXML private Button editButton;

    @FXML
    public void initialize() {
        contactsTable.setPlaceholder(new Label("Контакты не загружены"));

        editButton.setDisable(true);
        contactsTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> editButton.setDisable(!(newValue instanceof Editable))
        );

        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        organizationColumn.setCellValueFactory(new PropertyValueFactory<>("organization"));
        positionColumn.setCellValueFactory(new PropertyValueFactory<>("position"));
        corpPhoneColumn.setCellValueFactory(new PropertyValueFactory<>("corpPhone"));
        noteColumn.setCellValueFactory(new PropertyValueFactory<>("note"));
        modifiedColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(formatModified(cell.getValue().getModified())));
        refresh();
    }

    private static String formatModified(long millis) {
        return millis == Contact.UNKNOWN_MODIFIED ? NO_DATE : MODIFIED_FORMAT.format(Instant.ofEpochMilli(millis));
    }

    private void refresh() {
        contactsTable.getItems().setAll(contacts.autocomplete(""));
    }

    @FXML
    protected void onAddClick(ActionEvent event) {
        try {
            Stage mainStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Contact newContact = ContactDialog.show(mainStage, "Добавление контакта", null);
            if (newContact != null) {
                contacts.add(newContact);
                refresh();
            }
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    protected void onEditClick(ActionEvent event) {
        Contact selectedContact = contactsTable.getSelectionModel().getSelectedItem();

        if (selectedContact == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Предупреждение");
            alert.setHeaderText(null);
            alert.setContentText("Выберите контакт из таблицы для редактирования.");
            alert.showAndWait();
            return;
        }

        if (!(selectedContact instanceof Editable)) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Ограничение доступа");
            alert.setHeaderText(null);
            alert.setContentText("Экстренные контакты (EmergencyContact) недоступны для редактирования.");
            alert.showAndWait();
            return;
        }

        try {
            Stage mainStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Contact updatedContact = ContactDialog.show(mainStage, "Редактирование контакта", selectedContact);
            if (updatedContact != null) {
                contacts.removeByName(selectedContact.getName());
                contacts.add(updatedContact);
                refresh();
            }
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    protected void onSaveClick(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        File selectedFile = fileChooser.showSaveDialog(stage);

        if (selectedFile != null) {
            try {
                CSVWriter writer = new CSVWriter();
                writer.save(contactsTable.getItems(), selectedFile.toPath());
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Файл успешно сохранён!");
                alert.showAndWait();
            } catch (IOException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage());
                alert.showAndWait();
            }
        }
    }

    @FXML
    protected void onExportClick(ActionEvent event) {
        int version = SerializationDialogs.chooseExportVersion(windowOf(event));
        if (version == SerializationDialogs.CANCELLED) {
            return;
        }
        Path file = SerializationDialogs.chooseExportFile(windowOf(event));
        if (file == null) {
            return;
        }
        ExportTask task = new ExportTask(file, contacts, version);
        task.setOnSucceeded(e -> showInfo("Экспорт завершён",
                "Сохранено контактов: " + task.getValue() + "\nВерсия формата: " + version + "\nФайл: " + file));
        task.setOnFailed(e -> showError("Ошибка экспорта",
                SerializationDialogs.messageOf(task.getException())));
        runInBackground(task, "export");
    }

    @FXML
    protected void onImportClick(ActionEvent event) {
        Path file = SerializationDialogs.chooseImportFile(windowOf(event));
        if (file == null) {
            return;
        }
        ImportTask task = new ImportTask(file, contacts, SerializationDialogs::confirmMigration);
        task.setOnSucceeded(e -> {
            ImportTask.Result result = task.getValue();
            if (!result.applied()) {
                showInfo("Импорт отменён", "Файл версии " + result.fileVersion()
                        + " не загружен, данные не изменены.");
                return;
            }
            refresh();
            showInfo("Импорт завершён", "Версия файла: " + result.fileVersion()
                    + "\nЗагружено контактов: " + result.loaded());
        });
        task.setOnFailed(e -> SerializationDialogs.showImportError(task.getException()));
        runInBackground(task, "import");
    }

    private static Window windowOf(ActionEvent event) {
        return ((Node) event.getSource()).getScene().getWindow();
    }

    private static void runInBackground(Task<?> task, String name) {
        Thread thread = new Thread(task, name);
        thread.setDaemon(true);
        thread.start();
    }

    private static void showInfo(String title, String text) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }

    private static void showError(String title, String text) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }

    @FXML
    protected void onBackClick(ActionEvent event) throws IOException {
        Parent nextScreen = FXMLLoader.load(getClass().getResource("/org/example/gui/main-view.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.getScene().setRoot(nextScreen);
    }

    private static final DateTimeFormatter MODIFIED_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.systemDefault());
    private static final String NO_DATE = "—";

    @FXML
    private void onExitClick(ActionEvent event) {
        System.exit(0);
    }
}