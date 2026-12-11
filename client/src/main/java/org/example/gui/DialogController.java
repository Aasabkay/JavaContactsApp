package org.example.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.client.api.ContactDto;
import org.example.client.api.ContactTypes;
import org.example.model.Contact;
import org.example.model.CorporateContact;

import java.util.ArrayList;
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
    private ContactDto result;
    @FXML
    protected void onSaveClick(ActionEvent event) {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String position = positionField.getText().trim();
        String corpPhone = corpPhoneField.getText().trim();

        List<String> errors = validate(name, email, position, corpPhone);
        if (!errors.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Некорректные данные");
            alert.setHeaderText("Обнаружены ошибки:");
            alert.setContentText("• " + String.join("\n• ", errors));
            alert.showAndWait();
            return;
        }

        result = new ContactDto(ContactTypes.CORPORATE, name, phoneField.getText().trim(), email,
                orgField.getText().trim(), position, corpPhone, noteField.getText().trim(), 0);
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

    public void setContact(ContactDto contact) {
        nameField.setText(contact.name());
        phoneField.setText(contact.phone());
        emailField.setText(contact.email());
        orgField.setText(contact.organization());
        positionField.setText(contact.position());
        corpPhoneField.setText(contact.corpPhone());
        noteField.setText(contact.note());
        nameField.setDisable(true);   // имя служит ключом, менять его нельзя
    }

    public ContactDto getResult() {
        return result;
    }

    private static List<String> validate(String name, String email, String position, String corpPhone) {
        List<String> errors = new ArrayList<>();
        if (name.isEmpty()) {
            errors.add("Имя не может быть пустым");
        }
        if (position.isEmpty()) {
            errors.add("Должность не может быть пустой");
        }
        if (!email.isEmpty() && !email.contains("@")) {
            errors.add("E-mail должен содержать «@»");
        }
        if (!corpPhone.isEmpty() && !corpPhone.chars().allMatch(Character::isDigit)) {
            errors.add("Внутренний номер должен содержать только цифры");
        }
        return errors;
    }

    private void closeWindow(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
}
