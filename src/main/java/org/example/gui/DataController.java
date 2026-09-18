package org.example.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.io.CSVWriter;
import org.example.model.Contact;
import org.example.model.Editable;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class DataController {

    @FXML private TableView<Contact> contactsTable;

    @FXML private TableColumn<Contact, String> typeColumn;
    @FXML private TableColumn<Contact, String> nameColumn;
    @FXML private TableColumn<Contact, String> phoneColumn;
    @FXML private TableColumn<Contact, String> emailColumn;
    @FXML private TableColumn<Contact, String> organizationColumn;
    @FXML private TableColumn<Contact, String> positionColumn;
    @FXML private TableColumn<Contact, String> corpPhoneColumn;

    @FXML
    public void initialize() {
        contactsTable.setPlaceholder(new Label("Контакты не загружены"));

        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        organizationColumn.setCellValueFactory(new PropertyValueFactory<>("organization"));
        positionColumn.setCellValueFactory(new PropertyValueFactory<>("position"));
        corpPhoneColumn.setCellValueFactory(new PropertyValueFactory<>("corpPhone"));
    }

    public void setContacts(List<Contact> contacts) {
        if (contacts != null) {
            contactsTable.getItems().setAll(contacts);
        }
    }

    @FXML
    protected void onAddClick(ActionEvent event) {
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
                contactsTable.getItems().add(newContact);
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
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/gui/contact-dialog.fxml")
            );
            Parent root = loader.load();

            DialogController dialogController = loader.getController();
            dialogController.setContact(selectedContact);

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Редактирование контакта");
            dialogStage.initModality(Modality.APPLICATION_MODAL);

            Stage mainStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            dialogStage.initOwner(mainStage);
            dialogStage.setScene(new Scene(root));

            dialogStage.showAndWait();

            Contact updatedContact = dialogController.getCreatedContact();
            if (updatedContact != null) {
                int index = contactsTable.getItems().indexOf(selectedContact);
                if (index != -1) {
                    contactsTable.getItems().set(index, updatedContact);
                }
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
    protected void onBackClick(ActionEvent event) throws IOException {
        Parent nextScreen = FXMLLoader.load(getClass().getResource("/org/example/gui/main-view.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.getScene().setRoot(nextScreen);
    }

    @FXML
    private void onExitClick(ActionEvent event) {
        System.exit(0);
    }
}