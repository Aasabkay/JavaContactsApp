package org.example.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.model.Contact;
import org.example.model.CorporateContact;

import java.util.List;

public class DialogController {

    private Contact createdContact;

    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField orgField;
    @FXML private TextField positionField;
    @FXML private TextField corpPhoneField;
    @FXML private TextField noteField;

    @FXML
    protected void onSaveClick(ActionEvent event) {
        CorporateContact contact = new CorporateContact(
                nameField.getText().trim(),
                phoneField.getText().trim(),
                emailField.getText().trim(),
                orgField.getText().trim(),
                positionField.getText().trim(),
                corpPhoneField.getText().trim()
        );
        contact.setNote(noteField.getText().trim());
        contact.setModified(System.currentTimeMillis());
        List<String> errors = contact.validate();
        if (!errors.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Некорректные данные");
            alert.setHeaderText("Обнаружены ошибки:");
            alert.setContentText("• " + String.join("\n• ", errors));
            alert.showAndWait();
            return;
        }

        this.createdContact = contact;
        closeWindow(event);
    }

    @FXML
    protected void onCancelClick(ActionEvent event) {
        closeWindow(event);
    }

    public void setContact(Contact contact) {
        if (!(contact instanceof CorporateContact cc)) {
            return;
        }

        nameField.setText(cc.getName());
        phoneField.setText(cc.getPhone());
        emailField.setText(cc.getEmail());
        orgField.setText(cc.getOrganization());
        positionField.setText(cc.getPosition());
        corpPhoneField.setText(cc.getCorp_phone());
        noteField.setText(cc.getNote());
    }

    public Contact getCreatedContact() {
        return createdContact;
    }

    private void closeWindow(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
