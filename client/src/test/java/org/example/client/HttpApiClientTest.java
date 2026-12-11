package org.example.client;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HttpApiClientTest {

    private static final Duration TIMEOUT = Duration.ofMillis(500);
    private static final long SLOW_ANSWER_MILLIS = 1500;

    private HttpServer server;
    private ApiClient client;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.start();
        client = new HttpApiClient("http://localhost:" + server.getAddress().getPort(), TIMEOUT);
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private void serverReturns(int status, String body) {
        server.createContext("/api", exchange -> respond(exchange, status, body));
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
    @Test
    void getReturnsContact() {
        serverReturns(200, "{\"type\":\"regular\",\"name\":\"Анна\",\"modified\":1}");

        assertEquals("Анна", client.get("Анна").name());
    }

    @Test
    void status404BecomesNotFound() {
        serverReturns(404, "{\"code\":\"NOT_FOUND\",\"detail\":\"нет\"}");

        assertThrows(NotFoundApiException.class, () -> client.get("Анна"));
    }

    @Test
    void status409BecomesConflict() {
        serverReturns(409, "{\"code\":\"DUPLICATE\",\"detail\":\"есть\"}");
        ContactDto contact = new ContactDto("regular", "Анна", null, null, null, null, null, null, 0);

        assertThrows(ConflictApiException.class, () -> client.create(contact));
    }

    @Test
    void status422ReadOnlyBecomesReadOnly() {
        serverReturns(422, "{\"code\":\"READ_ONLY\",\"detail\":\"нельзя\"}");
        ContactDto contact = new ContactDto("emergency", "112", null, null, null, null, null, null, 0);

        assertThrows(ReadOnlyApiException.class, () -> client.update("112", contact));
    }

    @Test
    void stoppedServerBecomesUnavailable() {
        server.stop(0);

        assertThrows(ServerUnavailableException.class, () -> client.get("Анна"));
    }

    @Test
    void slowServerBecomesUnavailable() {
        server.createContext("/api", exchange -> {
            try {
                Thread.sleep(SLOW_ANSWER_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            respond(exchange, 200, "{}");
        });

        assertThrows(ServerUnavailableException.class, () -> client.get("Анна"));
    }

    @Test
    void brokenJsonBecomesApiException() {
        serverReturns(200, "{это не json");

        assertThrows(ApiException.class, () -> client.get("Анна"));
    }
}
