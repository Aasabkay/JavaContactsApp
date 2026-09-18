package org.example.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.example.io.CSVLoader;
import org.example.model.Contact;

public class MainController {
    private List<Contact> contacts = new ArrayList<>();

    @FXML
    protected void onLoadDataClick(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile == null) {
            return;
        }

        try {
            CSVLoader loader = new CSVLoader();
            this.contacts = loader.load(selectedFile.toPath());


        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    protected void onViewDataClick(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                Objects.requireNonNull(getClass().getResource("/org/example/gui/data-view.fxml"))
        );
        Parent dataScreen = loader.load();

        DataController dataController = loader.getController();
        dataController.setContacts(this.contacts);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.getScene().setRoot(dataScreen);
    }

    @FXML
    protected void onAddContactClick(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/gui/contact-dialog.fxml")
            );
            Parent root = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Добавление контакта");
            dialogStage.initModality(Modality.APPLICATION_MODAL);

            Stage mainStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            dialogStage.initOwner(mainStage);
            dialogStage.setScene(new Scene(root));

            dialogStage.showAndWait();

            DialogController dialogController = loader.getController();
            Contact newContact = dialogController.getCreatedContact();
            if (newContact != null) {
                this.contacts.add(newContact);
            }

        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.showAndWait();
        }
    }

    @FXML
    private void onExitClick() {
        System.exit(0);
    }
}