package org.example.gui;

import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.example.generator.ContactGenerator;
import org.example.model.Contact;
import org.example.structure.NodeView;
import org.example.structure.Tree;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Random;

public class TrieController {

    private static final int MAX_GENERATE = 1_000_000;
    private static final int MAX_LISTED_RESULTS = 200;
    private static final int PROGRESS_STEP = 1000;

    @FXML private TextField nameField;
    @FXML private TextField countField;
    @FXML private Button addButton;
    @FXML private Button findButton;
    @FXML private Button removeButton;
    @FXML private Button autocompleteButton;
    @FXML private Button countButton;
    @FXML private Button subtreeButton;
    @FXML private Button wholeTreeButton;
    @FXML private Button generateButton;
    @FXML private Button loadButton;
    @FXML private Button cancelButton;
    @FXML private Button backButton;
    @FXML private Button clearButton;
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;
    @FXML private Label sizeLabel;
    @FXML private TextArea resultArea;
    @FXML private Canvas canvas;
    @FXML private Button exportButton;
    @FXML private Button importButton;

    private final Tree tree = ContactStorage.contacts();
    private final TrieDrawer drawer = new TrieDrawer();

    private String viewPrefix = "";
    private Task<?> currentTask;

    @FXML
    public void initialize() {
        redraw();
    }

    @FXML
    protected void onFindClick() {
        String name = nameField.getText();
        Contact contact = tree.findByName(name);
        resultArea.setText(contact == null
                ? "Контакт «" + name + "» не найден."
                : "Найден контакт:\n" + describe(contact));
        redraw();
    }

    @FXML
    protected void onRemoveClick() {
        String name = nameField.getText();
        boolean removed = tree.removeByName(name);
        resultArea.setText(removed
                ? "Контакт «" + name + "» удалён."
                : "Контакт «" + name + "» не найден, удалять нечего.");
        redraw();
    }

    @FXML
    protected void onAutocompleteClick() {
        String prefix = nameField.getText();
        Contact[] found = tree.autocomplete(prefix);

        StringBuilder text = new StringBuilder("Имена с префиксом «" + prefix + "»: " + found.length + "\n\n");
        int shown = Math.min(found.length, MAX_LISTED_RESULTS);
        for (int i = 0; i < shown; i++) {
            text.append(found[i].getName()).append('\n');
        }
        if (found.length > shown) {
            text.append("... и ещё ").append(found.length - shown);
        }
        resultArea.setText(text.toString());
        redraw();
    }

    @FXML
    protected void onCountClick() {
        String prefix = nameField.getText();
        resultArea.setText("Контактов в поддереве «" + prefix + "»: " + tree.countByPrefix(prefix));
        redraw();
    }

    @FXML
    protected void onAddClick(ActionEvent event) {
        try {
            Contact contact = ContactDialog.show(windowOf(event), "Добавление контакта", null);
            if (contact != null) {
                tree.add(contact);
                resultArea.setText("Добавлен контакт:\n" + describe(contact));
                redraw();
            }
        } catch (IOException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    protected void onShowSubtreeClick() {
        viewPrefix = Tree.normalize(nameField.getText());
        redraw();
    }

    @FXML
    protected void onShowWholeTreeClick() {
        viewPrefix = "";
        redraw();
    }

    @FXML
    protected void onClearClick() {
        tree.clear();
        viewPrefix = "";
        resultArea.setText("Дерево очищено.");
        redraw();
    }

    @FXML
    protected void onGenerateClick() {
        int count;
        try {
            count = Integer.parseInt(countField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Количество должно быть целым числом.");
            return;
        }
        if (count < 1 || count > MAX_GENERATE) {
            showError("Количество должно быть от 1 до " + MAX_GENERATE + ".");
            return;
        }

        Task<Integer> task = new Task<>() {
            @Override
            protected Integer call() {
                ContactGenerator generator = new ContactGenerator(new Random());
                int done = 0;
                while (done < count && !isCancelled()) {
                    tree.add(generator.next());
                    done++;
                    if (done % PROGRESS_STEP == 0 || done == count) {
                        updateProgress(done, count);
                        updateMessage("Сгенерировано " + done + " из " + count);
                    }
                }
                return done;
            }
        };
        task.setOnSucceeded(e -> finishTask("Генерация завершена: создано " + task.getValue() + " контактов."));
        task.setOnCancelled(e -> finishTask("Генерация отменена. " + task.getMessage()));
        task.setOnFailed(e -> finishTask("Ошибка генерации: " + task.getException().getMessage()));
        startTask(task);
    }

    @FXML
    protected void onLoadClick(ActionEvent event) {
        File file = new FileChooser().showOpenDialog(windowOf(event));
        if (file == null) {
            return;
        }

        loadFile(file.toPath());
    }

    public void loadFile(Path file) {
        CsvLoadTask task = new CsvLoadTask(file, tree);
        task.setOnSucceeded(e -> finishTask("Загружено контактов: " + task.getValue().loaded()
                + ", пропущено некорректных строк: " + task.getValue().skipped() + "."));
        task.setOnCancelled(e -> finishTask("Загрузка отменена. " + task.getMessage()));
        task.setOnFailed(e -> {
            finishTask("Ошибка чтения файла.");
            showError(task.getException().getMessage());
        });
        startTask(task);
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
        ExportTask task = new ExportTask(file, tree, version);
        task.setOnSucceeded(e -> finishTask("Экспортировано контактов: " + task.getValue()
                + ", версия формата " + version + " (" + file.getFileName() + ")."));
        task.setOnCancelled(e -> finishTask("Экспорт отменён."));
        task.setOnFailed(e -> {
            finishTask("Ошибка экспорта.");
            showError(SerializationDialogs.messageOf(task.getException()));
        });
        startTask(task);
    }

    @FXML
    protected void onImportClick(ActionEvent event) {
        Path file = SerializationDialogs.chooseImportFile(windowOf(event));
        if (file == null) {
            return;
        }
        ImportTask task = new ImportTask(file, tree, SerializationDialogs::confirmMigration);
        task.setOnSucceeded(e -> {
            ImportTask.Result result = task.getValue();
            finishTask(result.applied()
                    ? "Импорт завершён. Версия файла: " + result.fileVersion()
                    + ", контактов: " + result.loaded() + "."
                    : "Импорт отменён: файл версии " + result.fileVersion() + " не загружен.");
        });
        task.setOnCancelled(e -> finishTask("Импорт отменён."));
        task.setOnFailed(e -> {
            finishTask("Ошибка импорта.");
            SerializationDialogs.showImportError(task.getException());
        });
        startTask(task);
    }

    @FXML
    protected void onCancelClick() {
        if (currentTask != null) {
            currentTask.cancel();
        }
    }

    private void startTask(Task<?> task) {
        currentTask = task;
        setBusy(true);
        progressBar.progressProperty().bind(task.progressProperty());
        statusLabel.textProperty().bind(task.messageProperty());

        Thread thread = new Thread(task, "trie-background-task");
        thread.setDaemon(true);
        thread.start();
    }

    private void finishTask(String message) {
        progressBar.progressProperty().unbind();
        statusLabel.textProperty().unbind();
        statusLabel.setText(message);
        resultArea.setText(message);
        currentTask = null;
        setBusy(false);
        viewPrefix = "";
        redraw();
    }

    private void setBusy(boolean busy) {
        Button[] operations = {addButton, findButton, removeButton, autocompleteButton, countButton,
                subtreeButton, wholeTreeButton, generateButton, loadButton, backButton, clearButton,
                exportButton, importButton};
        for (Button button : operations) {
            button.setDisable(busy);
        }
        countField.setDisable(busy);
        cancelButton.setDisable(!busy);
    }

    private void redraw() {
        NodeView shown = findView(tree.snapshot(), viewPrefix);
        if (shown == null) {
            drawer.drawMessage(canvas, "Префикса «" + viewPrefix + "» в дереве нет.");
        } else {
            drawer.draw(canvas, shown, tree.getLastPath());
        }
        sizeLabel.setText("Контактов в дереве: " + tree.size()
                + (viewPrefix.isEmpty() ? "" : "   |   показано поддерево «" + viewPrefix + "»"));
    }

    private static NodeView findView(NodeView root, String prefix) {
        NodeView current = root;
        for (int i = 0; i < prefix.length() && current != null; i++) {
            String letter = String.valueOf(prefix.charAt(i));
            NodeView next = null;
            for (NodeView child : current.children()) {
                if (child.letter().equals(letter)) {
                    next = child;
                }
            }
            current = next;
        }
        return current;
    }

    @FXML
    protected void onBackClick(ActionEvent event) throws IOException {
        Parent mainScreen = FXMLLoader.load(Objects.requireNonNull(
                getClass().getResource("/org/example/gui/main-view.fxml")));
        ((Stage) windowOf(event)).getScene().setRoot(mainScreen);
    }

    private static String describe(Contact contact) {
        return contact.getName() + "\nТип: " + contact.getType()
                + "\nТелефон: " + contact.getPhone()
                + "\nОрганизация: " + contact.getOrganization();
    }

    private static Window windowOf(ActionEvent event) {
        return ((Node) event.getSource()).getScene().getWindow();
    }

    private static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
