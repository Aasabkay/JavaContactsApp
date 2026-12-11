package org.example.client;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.net.http.HttpTimeoutException;

public class HttpApiClient implements ApiClient{
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(30);

    private static final int FIRST_NOT_SUCCESS = 300;
    private static final int BAD_REQUEST = 400;
    private static final int NOT_FOUND = 404;
    private static final int CONFLICT = 409;
    private static final int UNPROCESSABLE = 422;

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .build();
    private final String apiUrl;
    private final Duration timeout;

    public HttpApiClient(String serverUrl) {
        this(serverUrl, REQUEST_TIMEOUT);
    }

    // для теста
    HttpApiClient(String serverUrl, Duration timeout) {
        this.apiUrl = serverUrl + "/api";
        this.timeout = timeout;
    }

    @Override
    public ContactDto[] findAll(String type, String organization, String name) {
        String path = "/contacts?type=" + encode(type)
                + "&organization=" + encode(organization)
                + "&name=" + encode(name);
        String json = send(request(path).GET());
        return ContactJson.read(json, ContactDto[].class);
    }

    @Override
    public ContactDto get(String name) {
        String json = send(request("/contacts/" + encode(name)).GET());
        return ContactJson.read(json, ContactDto.class);
    }

    @Override
    public ContactDto create(ContactDto contact) {
        String json = send(request("/contacts")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(ContactJson.write(contact))));
        return ContactJson.read(json, ContactDto.class);
    }

    @Override
    public ContactDto update(String name, ContactDto contact) {
        String json = send(request("/contacts/" + encode(name))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(ContactJson.write(contact))));
        return ContactJson.read(json, ContactDto.class);
    }

    @Override
    public void delete(String name) {
        send(request("/contacts/" + encode(name)).DELETE());
    }

    @Override
    public ContactDto[] search(String prefix) {
        String json = send(request("/contacts/search?prefix=" + encode(prefix)).GET());
        return ContactJson.read(json, ContactDto[].class);
    }

    @Override
    public int count(String prefix) {
        String json = send(request("/contacts/count?prefix=" + encode(prefix)).GET());
        return ContactJson.read(json, CountResponse.class).count();
    }

    @Override
    public byte[] exportData(String format) {
        return sendBytes(request("/export?format=" + encode(format))
                .POST(HttpRequest.BodyPublishers.noBody()));
    }

    @Override
    public ImportResult importData(Path file) throws IOException {
        String fileName = file.getFileName().toString();
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1);
        String boundary = "----contacts" + System.nanoTime();

        String head = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"contacts." + extension + "\"\r\n"
                + "Content-Type: application/octet-stream\r\n\r\n";
        String tail = "\r\n--" + boundary + "--\r\n";

        String json = send(request("/import")
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.concat(
                        HttpRequest.BodyPublishers.ofString(head),
                        HttpRequest.BodyPublishers.ofFile(file),
                        HttpRequest.BodyPublishers.ofString(tail))));
        return ContactJson.read(json, ImportResult.class);
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(apiUrl + path)).timeout(timeout);
    }
    private String send(HttpRequest.Builder builder) {
        return new String(sendBytes(builder), StandardCharsets.UTF_8);
    }

    private byte[] sendBytes(HttpRequest.Builder builder) {
        try {
            HttpResponse<byte[]> response = http.send(builder.build(),
                    HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() >= FIRST_NOT_SUCCESS) {
                throw toException(response.statusCode(),
                        new String(response.body(), StandardCharsets.UTF_8));
            }
            return response.body();
        } catch (HttpTimeoutException e) {
            throw new ServerUnavailableException("Сервер не ответил вовремя", e);
        } catch (IOException e) {
            throw new ServerUnavailableException("Не удалось связаться с сервером", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Запрос прерван", e);
        }
    }

    private ApiException toException(int status, String body) {
        ProblemResponse problem;
        try {
            problem = ContactJson.read(body, ProblemResponse.class);
        } catch (ApiException e) {
            problem = new ProblemResponse(null, null, null);
        }
        String message = problem.detail() != null ? problem.detail() : "Ошибка сервера: " + status;

        return switch (status) {
            case BAD_REQUEST -> new ValidationApiException(message, problem.errors());
            case NOT_FOUND -> new NotFoundApiException(message);
            case CONFLICT -> new ConflictApiException(message);
            case UNPROCESSABLE -> "READ_ONLY".equals(problem.code())
                    ? new ReadOnlyApiException(message)
                    : new ApiException(message);
            default -> new ApiException(message);
        };
    }

    private static String encode(String text) {
        if (text == null) {
            return "";
        }
        return URLEncoder.encode(text, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
