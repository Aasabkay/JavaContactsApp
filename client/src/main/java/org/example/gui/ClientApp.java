package org.example.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.client.fake.FakeApiClient;
import org.example.gui.AppContext;

public class ClientApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Пока настоящего HTTP-клиента нет, работаем с имитацией сервера.
        long delay = Long.getLong("api.fake.delay", 0L);
        FakeApiClient fake = FakeApiClient.withSampleData(delay);
        fake.setUnavailable(Boolean.getBoolean("api.fake.down"));
        AppContext.set(fake, "Режим: имитация сервера (данные в памяти)");

        // U7: когда Рома выложит HttpApiClient, замени блок выше на:
        // String baseUrl = System.getProperty("api.baseUrl", "http://localhost:8080");
        // AppContext.set(new HttpApiClient(baseUrl), "Сервер: " + baseUrl);

        FXMLLoader loader = new FXMLLoader(ClientApp.class.getResource("main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1200, 800);
        stage.setTitle("Contacts Client");
        stage.setScene(scene);
        stage.show();
    }
}