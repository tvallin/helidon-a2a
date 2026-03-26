package io.helidon.extensions.a2a.examples.httpjson;

import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import io.helidon.webserver.WebServer;
import io.helidon.webserver.spi.ServerFeature;
import io.helidon.webserver.testing.junit5.ServerTest;
import io.helidon.webserver.testing.junit5.SetUpFeatures;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ServerTest
class HttpJsonAgentMainTest {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final WebServer server;

    HttpJsonAgentMainTest(WebServer server) {
        this.server = server;
    }

    @SetUpFeatures
    static List<? extends ServerFeature> features() {
        return List.of(HttpJsonAgentMain.serverFeature());
    }

    @Test
    void shouldCreateServerWithoutStartingIt() {
        assertNotNull(HttpJsonAgentMain.createServer(8080));
    }

    @Test
    void shouldExposeHttpJsonDiscoveryAndSendMessage() throws Exception {
        JsonObject agentCard = getJson("/.well-known/agent-card.json");
        JsonObject sendResponse = postJson("/a2a/message:send", """
                {
                  "message": {
                    "messageId": "msg-httpjson",
                    "role": "user",
                    "parts": [{"text": "hello"}]
                  }
                }
                """);

        assertEquals("httpjson-agent", agentCard.getString("name"));
        assertEquals("HTTP+JSON", agentCard.getString("preferredTransport"));
        assertEquals("task", sendResponse.getJsonObject("task").getString("kind"));
    }

    private JsonObject getJson(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(baseUri().resolve(path))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        try (var reader = Json.createReader(new StringReader(response.body()))) {
            return reader.readObject();
        }
    }

    private JsonObject postJson(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(baseUri().resolve(path))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        try (var reader = Json.createReader(new StringReader(response.body()))) {
            return reader.readObject();
        }
    }

    private URI baseUri() {
        return HttpJsonAgentMain.baseUri(server.port());
    }
}
