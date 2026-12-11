package org.example.gui;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.model.Contact;
import org.example.service.ContactService;
import org.example.service.DuplicateException;
import org.example.service.ValidationException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public class MainController {

    private final ContactService service = AppContext.service();

    @FXML
    protected void onLoadDataClick(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile == null) {
            return;
        }

        loadContacts(selectedFile.toPath());
    }

    public void loadContacts(Path file) {
        CsvLoadTask task = new CsvLoadTask(file, service);

        task.setOnSucceeded(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Загрузка завершена");
            alert.setHeaderText(null);
            alert.setContentText("Загружено контактов: " + task.getValue().loaded()
                    + "\nПропущено некорректных строк: " + task.getValue().skipped());
            alert.showAndWait();
        });
        task.setOnFailed(e -> showError(task.getException().getMessage()));

        Thread thread = new Thread(task, "csv-load");
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    protected void onAddContactClick(ActionEvent event) {
        try {
            Stage mainStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Contact newContact = org.example.client.gui.ContactDialog.show(mainStage, "Добавление контакта", null);
            if (newContact != null) {
                service.create(newContact);
            }
        } catch (IOException | DuplicateException | ValidationException e) {
            showError(e.getMessage());
        }
    }

    private static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML private Label serverLabel;

    @FXML
    public void initialize() {
        serverLabel.setText(AppContext.description());
    }

    @FXML
    protected void onViewDataClick(ActionEvent event) throws IOException {
        showScreen(event, "data-view.fxml");
    }

    @FXML
    protected void onTreeClick(ActionEvent event) throws IOException {
        showScreen(event, "trie-view.fxml");
    }

    @FXML
    private void onExitClick() {
        Platform.exit();
    }

    private void showScreen(ActionEvent event, String fxml) throws IOException {
        Parent screen = FXMLLoader.load(Objects.requireNonNull(MainController.class.getResource(fxml)));
        ((Node) event.getSource()).getScene().setRoot(screen);
    }
}
}