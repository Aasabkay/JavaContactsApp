package org.example.client.gui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.example.client.api.ContactDto;
import org.example.gui.DialogController;

import java.io.IOException;
import java.io.UncheckedIOException;

final class ContactDialog {

    private ContactDialog() {
    }

    /** @return введённый контакт или null, если окно закрыли без сохранения */
    static ContactDto show(Window owner, String title, ContactDto editing) {
        try {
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

            return controller.getResult();
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось открыть окно контакта", e);
        }
    }
}