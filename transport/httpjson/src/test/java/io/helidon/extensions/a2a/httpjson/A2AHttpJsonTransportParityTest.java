package io.helidon.extensions.a2a.httpjson;

import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import io.helidon.extensions.a2a.bootstrap.A2AServerFeature;
import io.helidon.extensions.a2a.core.A2AAgentCardProvider;
import io.helidon.extensions.a2a.testing.A2AAbstractTransportParityTest;
import io.helidon.extensions.a2a.testing.A2ATestAgentCards;
import io.helidon.extensions.a2a.testing.A2ATransportParityBinding;
import io.helidon.extensions.a2a.testing.A2ATransportParityFixtureExecutor;
import io.helidon.extensions.a2a.testing.A2ATransportParityObservedAgentCard;
import io.helidon.extensions.a2a.testing.A2ATransportParityObservedError;
import io.helidon.extensions.a2a.testing.A2ATransportParityObservedList;
import io.helidon.extensions.a2a.testing.A2ATransportParityObservedStream;
import io.helidon.extensions.a2a.testing.A2ATransportParityObservedTask;
import io.helidon.webserver.WebServer;
import io.helidon.webserver.spi.ServerFeature;
import io.helidon.webserver.testing.junit5.ServerTest;
import io.helidon.webserver.testing.junit5.SetUpFeatures;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import org.junit.jupiter.api.BeforeEach;

@ServerTest
class A2AHttpJsonTransportParityTest extends A2AAbstractTransportParityTest {
    private static final A2ATransportParityFixtureExecutor EXECUTOR = new A2ATransportParityFixtureExecutor();

    private final WebServer server;

    A2AHttpJsonTransportParityTest(WebServer server) {
        this.server = server;
    }

    @SetUpFeatures
    static List<? extends ServerFeature> features() {
        return List.of(A2AServerFeature.create(new A2AAgentCardProvider(A2ATestAgentCards.multiTransportCard()), EXECUTOR));
    }

    @BeforeEach
    void resetExecutorFixture() {
        EXECUTOR.reset();
    }

    @Override
    protected String expectedTransport() {
        return "HTTP+JSON";
    }

    @Override
    protected A2ATransportParityFixtureExecutor fixtureExecutor() {
        return EXECUTOR;
    }

    @Override
    protected A2ATransportParityBinding binding() {
        return new A2AHttpJsonBinding(baseUri());
    }

    private URI baseUri() {
        return URI.create("http://127.0.0.1:" + server.port());
    }

    private static final class A2AHttpJsonBinding implements A2ATransportParityBinding {
        private final HttpClient httpClient = HttpClient.newHttpClient();
        private final URI baseUri;

        A2AHttpJsonBinding(URI baseUri) {
            this.baseUri = baseUri;
        }

        @Override
        public A2ATransportParityObservedAgentCard getAgentCard() throws Exception {
            JsonObject agentCard = getJson("/.well-known/agent-card.json");
            return new A2ATransportParityObservedAgentCard(agentCard.getString("name"),
                                                        agentCard.getString("preferredTransport"),
                                                        agentCard.getJsonObject("capabilities").getBoolean("streaming"),
                                                        agentCard.getJsonObject("capabilities").getBoolean("pushNotifications"),
                                                        agentCard.getJsonArray("skills").getValuesAs(skill -> skill.asJsonObject().getString("id")),
                                                        additionalInterfaces(agentCard)
                                                                .getValuesAs(item -> item.asJsonObject().getString("transport")));
        }

        @Override
        public A2ATransportParityObservedTask sendMessage(String messageId, String text) throws Exception {
            JsonObject response = postJson("/a2a/message:send", """
                    {
                      "message": {
                        "messageId": "%s",
                        "role": "user",
                        "parts": [{"text": "%s"}]
                      }
                    }
                    """.formatted(messageId, text));
            return observedTask(response.getJsonObject("task"));
        }

        @Override
        public A2ATransportParityObservedTask getTask(String taskId) throws Exception {
            return observedTask(getJson("/a2a/tasks/" + taskId));
        }

        @Override
        public A2ATransportParityObservedTask cancelTask(String taskId) throws Exception {
            return observedTask(postJson("/a2a/tasks/" + taskId + ":cancel", "{}"));
        }

        @Override
        public A2ATransportParityObservedStream sendStreamingMessage(String messageId, String text) throws Exception {
            String body = postEventStream("/a2a/message:stream", """
                    {
                      "message": {
                        "messageId": "%s",
                        "role": "user",
                        "parts": [{"text": "%s"}]
                      }
                    }
                    """.formatted(messageId, text));
            return observedStream(body);
        }

        @Override
        public A2ATransportParityObservedStream subscribeToTask(String taskId) throws Exception {
            return observedStream(postEventStream("/a2a/tasks/" + taskId + ":subscribe", "{}"));
        }

        @Override
        public A2ATransportParityObservedError unknownTaskError() throws Exception {
            JsonObject error = errorBody(get("/a2a/tasks/missing-task"));
            return new A2ATransportParityObservedError("NOT_FOUND", error.getJsonObject("error").getString("message"));
        }

        @Override
        public A2ATransportParityObservedList listTasks(int limit, String cursor) throws Exception {
            String suffix = cursor == null ? "" : "&pageToken=" + cursor;
            JsonObject response = getJson("/a2a/tasks?pageSize=" + limit + suffix);
            return new A2ATransportParityObservedList(response.getJsonArray("tasks").getValuesAs(item -> observedTask(item.asJsonObject())),
                                                   response.getString("nextPageToken", null));
        }

        @Override
        public A2ATransportParityObservedError invalidMessageError() throws Exception {
            JsonObject error = errorBody(post("/a2a/message:send", "{\"message\":{}}"));
            return new A2ATransportParityObservedError("INVALID_ARGUMENT", error.getJsonObject("error").getString("message"));
        }

        @Override
        public boolean supportsListTasks() {
            return true;
        }

        @Override
        public boolean supportsInvalidMessageProbe() {
            return true;
        }

        private JsonObject getJson(String path) throws Exception {
            HttpResponse<String> response = get(path);
            try (var reader = Json.createReader(new StringReader(response.body()))) {
                return reader.readObject();
            }
        }

        private HttpResponse<String> get(String path) throws Exception {
            HttpRequest request = HttpRequest.newBuilder(baseUri.resolve(path))
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        }

        private JsonObject postJson(String path, String body) throws Exception {
            HttpResponse<String> response = post(path, body);
            try (var reader = Json.createReader(new StringReader(response.body()))) {
                return reader.readObject();
            }
        }

        private String postEventStream(String path, String body) throws Exception {
            HttpResponse<String> response = post(path, body, "text/event-stream");
            return response.body();
        }

        private HttpResponse<String> post(String path, String body) throws Exception {
            return post(path, body, "application/json");
        }

        private HttpResponse<String> post(String path, String body, String accept) throws Exception {
            HttpRequest request = HttpRequest.newBuilder(baseUri.resolve(path))
                    .header("Content-Type", "application/json")
                    .header("Accept", accept)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        }

        private static JsonObject errorBody(HttpResponse<String> response) {
            try (var reader = Json.createReader(new StringReader(response.body()))) {
                return reader.readObject();
            }
        }

        private static JsonArray additionalInterfaces(JsonObject agentCard) {
            JsonArray interfaces = agentCard.getJsonArray("additionalInterfaces");
            return interfaces == null ? Json.createArrayBuilder().build() : interfaces;
        }

        private static A2ATransportParityObservedTask observedTask(JsonObject task) {
            return new A2ATransportParityObservedTask(task.getString("id"),
                                                   task.getString("contextId"),
                                                   task.getJsonObject("status").getString("state"),
                                                   task.getJsonArray("history").getJsonObject(0).getString("messageId"),
                                                   task.getJsonArray("history").getJsonObject(0).getJsonArray("parts").getJsonObject(0).getString("text"),
                                                   task.getJsonArray("artifacts").getJsonObject(0).getJsonArray("parts").getJsonObject(0).getString("text"));
        }

        private static A2ATransportParityObservedStream observedStream(String body) {
            return new A2ATransportParityObservedStream(body.contains("\"task\""),
                                                     body.contains("\"statusUpdate\""),
                                                     body.contains("\"artifactUpdate\""),
                                                     body.contains("\"final\":true"));
        }
    }
}
