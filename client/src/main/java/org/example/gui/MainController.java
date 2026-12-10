package org.example.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

import org.example.model.Contact;
import org.example.structure.Tree;

public class MainController {
    private final Tree contacts = ContactStorage.contacts();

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
        CsvLoadTask task = new CsvLoadTask(file, contacts);

        task.setOnSucceeded(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Загрузка завершена");
            alert.setHeaderText(null);
            alert.setContentText("Загружено контактов: " + task.getValue().loaded()
                    + "\nПропущено некорректных строк: " + task.getValue().skipped());
            alert.showAndWait();
        });
        task.setOnFailed(e -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setContentText(task.getException().getMessage());
            alert.showAndWait();
        });

        Thread thread = new Thread(task, "csv-load");
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    protected void onViewDataClick(ActionEvent event) throws IOException {
        showScreen(event, "/org/example/gui/data-view.fxml");
    }

    @FXML
    protected void onTreeClick(ActionEvent event) throws IOException {
        showScreen(event, "/org/example/gui/trie-view.fxml");
    }

    @FXML
    protected void onAddContactClick(ActionEvent event) {
        try {
            Stage mainStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Contact newContact = ContactDialog.show(mainStage, "Добавление контакта", null);
            if (newContact != null) {
                contacts.add(newContact);
            }
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void onExitClick() {
        System.exit(0);
    }

    private void showScreen(ActionEvent event, String fxml) throws IOException {
        Parent screen = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxml)));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.getScene().setRoot(screen);
    }
}
