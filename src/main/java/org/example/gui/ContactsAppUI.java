package org.example.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.ServerApp;
import org.springframework.boot.builder.SpringApplicationBuilder;

public class ContactsAppUI extends Application {

    @Override
    public void init() {
        // init() выполняется не в потоке интерфейса, поэтому запуск Spring (несколько секунд) окно не морозит
        AppContext.set(new SpringApplicationBuilder(ServerApp.class).run());
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(ContactsAppUI.class.getResource("main-view.fxml"));

        Scene scene = new Scene(fxmlLoader.load(), 1200, 800);
        primaryStage.setTitle("Java Contacts App");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        AppContext.close();
    }
}