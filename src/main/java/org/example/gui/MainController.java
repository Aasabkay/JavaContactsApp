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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.example.io.CSVLoader;
import org.example.model.Contact;

import javax.swing.*;


public class MainController {
    private List<Contact> contacts = new ArrayList<>();
    @FXML
    protected void onLoadDataClick(ActionEvent event) throws IOException {
        FileChooser fileChooser = new FileChooser();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile == null) {
            return;
        }

        try {
            CSVLoader loader = new CSVLoader();
            this.contacts = loader.load(selectedFile.toPath());;

        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Не удалось прочитать файл");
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
        dataController.initialize(this.contacts);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.getScene().setRoot(dataScreen);
    }

    @FXML
    protected void onEditClick(ActionEvent event) throws IOException {
        Parent nextScreen = FXMLLoader.load(getClass().getResource("/org/example/gui/contact-dialog.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.getScene().setRoot(nextScreen);
    }

    @FXML
    private void onExitClick() {
        System.exit(0);
    }
}
