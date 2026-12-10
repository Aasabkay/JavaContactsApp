package org.example.gui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.example.model.Contact;

import java.io.IOException;

final class ContactDialog {

    private ContactDialog() {
    }

    static Contact show(Window owner, String title, Contact editing) throws IOException {
        FXMLLoader loader = new FXMLLoader(ContactDialog.class.getResource("contact-dialog.fxml"));
        Parent root = loader.load();

        DialogController controller = loader.getController();
        if (editing != null) {
            controller.setContact(editing);
        }

        Stage dialogStage = new Stage();
        dialogStage.setTitle(title);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.initOwner(owner);
        dialogStage.setScene(new Scene(root));
        dialogStage.showAndWait();

        return controller.getCreatedContact();
    }
}
