package io.helidon.extensions.a2a.httpjson;

import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import io.helidon.extensions.a2a.bootstrap.A2AServerFeature;
import io.helidon.extensions.a2a.core.A2AAgentCardProvider;
import io.helidon.extensions.a2a.core.A2AExecutor;
import io.helidon.extensions.a2a.model.A2AArtifact;
import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2AStreamingEvent;
import io.helidon.extensions.a2a.model.A2ATask;
import io.helidon.extensions.a2a.model.A2ATaskArtifactUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATaskCompletedEvent;
import io.helidon.extensions.a2a.model.A2ATaskState;
import io.helidon.extensions.a2a.model.A2ATaskStatus;
import io.helidon.extensions.a2a.model.A2ATaskStatusUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATextPart;
import io.helidon.webserver.WebServer;
import io.helidon.webserver.spi.ServerFeature;
import io.helidon.webserver.testing.junit5.ServerTest;
import io.helidon.webserver.testing.junit5.SetUpFeatures;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ServerTest
class A2AHttpJsonFeatureRouteTest {
    private static final A2AFixtureExecutor EXECUTOR = new A2AFixtureExecutor();

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final WebServer server;

    A2AHttpJsonFeatureRouteTest(WebServer server) {
        this.server = server;
    }

    @SetUpFeatures
    static List<? extends ServerFeature> features() {
        return List.of(A2AServerFeature.create(new A2AAgentCardProvider(testAgentCard()), EXECUTOR));
    }

    @BeforeEach
    void reset() {
        EXECUTOR.reset();
    }

    @Test
    void shouldSendAndGetTaskOverHttpJson() throws Exception {
        JsonObject sendResponse = postJson("/a2a/message:send", """
                {
                  "message": {
                    "messageId": "msg-send",
                    "role": "user",
                    "parts": [{"text": "hello"}]
                  }
                }
                """);

        assertEquals("task-msg-send", sendResponse.getJsonObject("task").getString("id"));
        assertEquals("ctx-msg-send", sendResponse.getJsonObject("task").getString("contextId"));

        JsonObject getResponse = getJson("/a2a/tasks/task-msg-send");
        assertEquals("task-msg-send", getResponse.getString("id"));
        assertEquals("completed", getResponse.getJsonObject("status").getString("state"));
    }

    @Test
    void shouldListAndCancelTasksOverHttpJson() throws Exception {
        JsonObject listResponse = getJson("/a2a/tasks?pageSize=1");

        assertEquals(1, listResponse.getJsonArray("tasks").size());
        assertEquals("task-open", listResponse.getString("nextPageToken"));

        JsonObject cancelResponse = postJson("/a2a/tasks/task-open:cancel", "{}");
        assertEquals("task-open", cancelResponse.getString("id"));
        assertEquals("canceled", cancelResponse.getJsonObject("status").getString("state"));
    }

    @Test
    void shouldStreamMessageOverHttpJson() throws Exception {
        CountDownLatch streamingLatch = EXECUTOR.expectStreamingSubmit();
        String body = postEventStream("/a2a/message:stream", """
                {
                  "message": {
                    "messageId": "msg-stream",
                    "role": "user",
                    "parts": [{"text": "stream"}]
                  }
                }
                """);

        await(streamingLatch);
        assertTrue(body.contains("data:"));
        assertTrue(body.contains("\"statusUpdate\""));
        assertTrue(body.contains("\"artifactUpdate\""));
    }

    @Test
    void shouldSubscribeOverHttpJson() throws Exception {
        CountDownLatch subscribeLatch = EXECUTOR.expectSubscribe();
        String body = postEventStream("/a2a/tasks/task-live:subscribe", "{}");

        await(subscribeLatch);
        assertTrue(body.contains("\"task\""));
        assertTrue(body.contains("\"statusUpdate\""));
        assertTrue(body.contains("\"artifactUpdate\""));
    }

    @Test
    void shouldRejectSubscribeForTerminalTask() throws Exception {
        HttpResponse<String> response = post("/a2a/tasks/task-terminal:subscribe", "{}");

        assertEquals(409, response.statusCode());
        try (var reader = Json.createReader(new StringReader(response.body()))) {
            JsonObject body = reader.readObject();
            assertEquals("Cannot subscribe to a terminal task: task-terminal",
                         body.getJsonObject("error").getString("message"));
        }
    }

    private JsonObject getJson(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(baseUri().resolve(path))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        try (var reader = Json.createReader(new StringReader(response.body()))) {
            return reader.readObject();
        }
    }

    private JsonObject postJson(String path, String body) throws Exception {
        HttpResponse<String> response = post(path, body);

        assertEquals(200, response.statusCode());
        try (var reader = Json.createReader(new StringReader(response.body()))) {
            return reader.readObject();
        }
    }

    private String postEventStream(String path, String body) throws Exception {
        HttpResponse<String> response = post(path, body, "text/event-stream");

        assertEquals(200, response.statusCode());
        return response.body();
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        return post(path, body, "application/json");
    }

    private HttpResponse<String> post(String path, String body, String accept) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(baseUri().resolve(path))
                .header("Content-Type", "application/json")
                .header("Accept", accept)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private URI baseUri() {
        return URI.create("http://127.0.0.1:" + server.port());
    }

    private static void await(CountDownLatch latch) throws InterruptedException {
        assertTrue(latch.await(5, TimeUnit.SECONDS), "timed out waiting for server-side interaction");
    }

    private static A2AAgentCard testAgentCard() {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("httpjson-agent")
                .description("HTTP JSON phase 4 agent card used by tests.")
                .url(URI.create("http://127.0.0.1"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("httpjson-agent",
                                                        "HTTP JSON Agent",
                                                        "A simple agent card used for HTTP+JSON transport testing.")))
                .build();
    }

    private static final class A2AFixtureExecutor implements A2AExecutor {
        private final Map<String, A2ATask> tasks = new LinkedHashMap<>();
        private final Map<String, List<A2AStreamingEvent>> histories = new LinkedHashMap<>();
        private CountDownLatch streamingSubmitLatch;
        private CountDownLatch subscribeLatch;

        void reset() {
            tasks.clear();
            histories.clear();
            streamingSubmitLatch = null;
            subscribeLatch = null;

            A2ATask openTask = task("task-open", "ctx-open", A2ATaskState.WORKING, "working");
            A2ATask liveTask = task("task-live", "ctx-live", A2ATaskState.WORKING, "live");
            A2ATask terminalTask = task("task-terminal", "ctx-terminal", A2ATaskState.COMPLETED, "done");
            tasks.put(openTask.taskId(), openTask);
            tasks.put(liveTask.taskId(), liveTask);
            tasks.put(terminalTask.taskId(), terminalTask);
            histories.put(openTask.taskId(), new ArrayList<>(List.of(A2ATaskStatusUpdateEvent.create(openTask.taskId(), openTask.status()))));
            histories.put(liveTask.taskId(), new ArrayList<>(List.of(A2ATaskStatusUpdateEvent.create(liveTask.taskId(), liveTask.status()))));
            histories.put(terminalTask.taskId(), new ArrayList<>(List.of(A2ATaskCompletedEvent.create(terminalTask.taskId(), terminalTask.status()))));
        }

        CountDownLatch expectStreamingSubmit() {
            streamingSubmitLatch = new CountDownLatch(1);
            return streamingSubmitLatch;
        }

        CountDownLatch expectSubscribe() {
            subscribeLatch = new CountDownLatch(1);
            return subscribeLatch;
        }

        @Override
        public A2ATask submit(A2AMessage message) {
            A2ATask task = completedTask(message);
            tasks.put(task.taskId(), task);
            histories.put(task.taskId(), completedHistory(task));
            return task;
        }

        @Override
        public void submitStreaming(A2AMessage message, Consumer<A2AStreamingEvent> consumer) {
            A2ATask task = submit(message);
            histories.get(task.taskId()).forEach(consumer);
            countDown(streamingSubmitLatch);
        }

        @Override
        public A2ATask getTask(String taskId) {
            A2ATask task = tasks.get(taskId);
            if (task == null) {
                throw new IllegalArgumentException("Unknown taskId: " + taskId);
            }
            return task;
        }

        @Override
        public List<A2ATask> listTasks() {
            return List.copyOf(tasks.values());
        }

        @Override
        public A2ATask cancelTask(String taskId) {
            A2ATask existing = getTask(taskId);
            A2ATask canceled = A2ATask.create(existing.taskId(),
                                     existing.contextId(),
                                     A2ATaskStatus.create(A2ATaskState.CANCELED, existing.status().message(), Instant.parse("2026-03-24T10:00:00Z")),
                                     existing.artifacts(),
                                     existing.history());
            tasks.put(taskId, canceled);
            histories.computeIfAbsent(taskId, ignored -> new ArrayList<>())
                    .add(A2ATaskStatusUpdateEvent.create(taskId, canceled.status()));
            return canceled;
        }

        @Override
        public void subscribe(String taskId, Consumer<A2AStreamingEvent> consumer) {
            A2ATask current = getTask(taskId);
            A2AArtifact artifact = A2AArtifact.create("artifact-" + taskId,
                                             "response.txt",
                                             "text/plain",
                                             List.of(A2ATextPart.create("Echo: " + taskId)));
            A2ATaskStatus completedStatus = A2ATaskStatus.create(A2ATaskState.COMPLETED,
                                                        current.status().message(),
                                                        Instant.parse("2026-03-24T10:00:00Z"));
            A2ATask completedTask = A2ATask.create(taskId,
                                          current.contextId(),
                                          completedStatus,
                                          List.of(artifact),
                                          current.history());
            tasks.put(taskId, completedTask);
            consumer.accept(A2ATaskStatusUpdateEvent.create(taskId, current.status()));
            consumer.accept(A2ATaskArtifactUpdateEvent.create(taskId, artifact));
            consumer.accept(A2ATaskCompletedEvent.create(taskId, completedStatus));
            countDown(subscribeLatch);
        }

        private static void countDown(CountDownLatch latch) {
            if (latch != null) {
                latch.countDown();
            }
        }

        private static A2ATask completedTask(A2AMessage message) {
            String taskId = "task-" + message.messageId();
            String contextId = "ctx-" + message.messageId();
            A2AMessage normalized = A2AMessage.create(message.messageId(),
                                             message.role(),
                                             message.parts(),
                                             taskId,
                                             contextId);
            A2AMessage reply = A2AMessage.create("reply-" + message.messageId(),
                                        A2AMessageRole.AGENT,
                                        List.of(A2ATextPart.create("Echo: " + ((A2ATextPart) message.parts().getFirst()).text())),
                                        taskId,
                                        contextId);
            return A2ATask.create(taskId,
                            contextId,
                            A2ATaskStatus.create(A2ATaskState.COMPLETED, reply, Instant.parse("2026-03-24T10:00:00Z")),
                            List.of(A2AArtifact.create("artifact-" + message.messageId(),
                                                 "response.txt",
                                                 "text/plain",
                                                 List.of(A2ATextPart.create("Echo: " + ((A2ATextPart) message.parts().getFirst()).text())))),
                            List.of(normalized, reply));
        }

        private static List<A2AStreamingEvent> completedHistory(A2ATask task) {
            return List.of(A2ATaskStatusUpdateEvent.create(task.taskId(),
                                                     A2ATaskStatus.create(A2ATaskState.SUBMITTED,
                                                                    task.history().getFirst(),
                                                                    Instant.parse("2026-03-24T10:00:00Z"))),
                           A2ATaskStatusUpdateEvent.create(task.taskId(),
                                                     A2ATaskStatus.create(A2ATaskState.WORKING,
                                                                    task.history().getFirst(),
                                                                    Instant.parse("2026-03-24T10:00:00Z"))),
                           A2ATaskArtifactUpdateEvent.create(task.taskId(), task.artifacts().getFirst()),
                           A2ATaskCompletedEvent.create(task.taskId(), task.status()));
        }

        private static A2ATask task(String taskId, String contextId, A2ATaskState state, String text) {
            A2AMessage message = A2AMessage.create("msg-" + taskId,
                                          A2AMessageRole.USER,
                                          List.of(A2ATextPart.create(text)),
                                          taskId,
                                          contextId);
            return A2ATask.create(taskId,
                            contextId,
                            A2ATaskStatus.create(state, message, Instant.parse("2026-03-24T10:00:00Z")),
                            List.of(),
                            List.of(message));
        }
    }
}
