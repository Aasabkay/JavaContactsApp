package org.example.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ContactsAppUI extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Ищет main-view.fxml по аналогичному пути (org/example/gui/) в папке resources
        FXMLLoader fxmlLoader = new FXMLLoader(ContactsAppUI.class.getResource("main-view.fxml"));

        Scene scene = new Scene(fxmlLoader.load(), 400, 300);
        primaryStage.setTitle("Java Contacts App");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}