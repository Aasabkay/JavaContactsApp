package org.example.gui;

import javafx.event.ActionEvent;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.TableView;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.Parent;
import javafx.stage.Stage;
import org.example.model.Contact;
import java.io.IOException;
import java.util.List;

public class DataController{
    @FXML
    protected  void onEditClick(ActionEvent event) throws IOException {
        Parent nextScreen = FXMLLoader.load(getClass().getResource("/org/example/gui/contact-dialog.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.getScene().setRoot(nextScreen);
    }
    @FXML
    protected void onSaveClick(){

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

    @FXML private TableView<Contact> contactsTable;

    @FXML private TableColumn<Contact, String> typeColumn;
    @FXML private TableColumn<Contact, String> nameColumn;
    @FXML private TableColumn<Contact, String> phoneColumn;
    @FXML private TableColumn<Contact, String> emailColumn;
    @FXML private TableColumn<Contact, String> organizationColumn;
    @FXML private TableColumn<Contact, String> positionColumn;
    @FXML private TableColumn<Contact, String> corpPhoneColumn;

    @FXML
    public void initialize(List<Contact> contacts) {
        contactsTable.getItems().setAll(contacts);
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        organizationColumn.setCellValueFactory(new PropertyValueFactory<>("organization"));

    }
}
