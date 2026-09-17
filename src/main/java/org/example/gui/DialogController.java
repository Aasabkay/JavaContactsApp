package org.example.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Stage;

import java.io.IOException;

public class DialogController {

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
}
