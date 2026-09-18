package org.example.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.model.Contact;
import org.example.model.CorporateContact;

public class DialogController {

    private Contact createdContact;
    private Contact editingContact;

    @FXML private ChoiceBox<String> typeChoiceBox;
    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField orgField;
    @FXML private TextField positionField;
    @FXML private TextField corpPhoneField;

    @FXML
    protected void initialize() {
        typeChoiceBox.getItems().addAll("Обычный", "Корпоративный");
        typeChoiceBox.setValue("Обычный");
        positionField.setDisable(true);
        corpPhoneField.setDisable(true);

        typeChoiceBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            boolean isCorporate = "Корпоративный".equals(newValue);

            positionField.setDisable(!isCorporate);
            corpPhoneField.setDisable(!isCorporate);

            if (!isCorporate) {
                positionField.clear();
                corpPhoneField.clear();
            }
        });
    }

    @FXML
    protected void onSaveClick(ActionEvent event) {
        String name = nameField.getText();
        String phone = phoneField.getText();
        String email = emailField.getText();
        String org = orgField.getText();

        if ("Корпоративный".equals(typeChoiceBox.getValue())) {
            this.createdContact = new CorporateContact(
                    name, phone, email, org,
                    positionField.getText(),
                    corpPhoneField.getText()
            );
        } else {
            this.createdContact = new Contact(name, phone, email, org);
        }

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    protected void onCancelClick(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    public void setContact(Contact contact) {
        this.editingContact = contact;
        if (contact == null) return;

        nameField.setText(contact.getName());
        phoneField.setText(contact.getPhone());
        emailField.setText(contact.getEmail());
        orgField.setText(contact.getOrganization());

        if (contact instanceof CorporateContact cc) {
            typeChoiceBox.setValue("Корпоративный");
            positionField.setText(cc.getPosition());
            corpPhoneField.setText(cc.getCorp_phone());
        } else {
            typeChoiceBox.setValue("Обычный");
        }
    }

    public Contact getCreatedContact() {
        return createdContact;
    }
}