package io.helidon.extensions.a2a.webserver;

import java.net.URI;
import java.time.Instant;
import java.util.List;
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
import io.helidon.extensions.a2a.model.A2ATaskState;
import io.helidon.extensions.a2a.model.A2ATaskStatus;
import io.helidon.extensions.a2a.model.A2ATextPart;
import io.helidon.webclient.jsonrpc.JsonRpcClient;
import io.helidon.webserver.spi.ServerFeature;
import io.helidon.webserver.testing.junit5.ServerTest;
import io.helidon.webserver.testing.junit5.SetUpFeatures;

import jakarta.json.JsonObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@ServerTest
class A2APrototypeJsonRpcServiceRouteTest {
    private static final A2AListingExecutor EXECUTOR = new A2AListingExecutor();

    private final JsonRpcClient client;

    A2APrototypeJsonRpcServiceRouteTest(JsonRpcClient client) {
        this.client = client;
    }

    @SetUpFeatures
    static List<? extends ServerFeature> features() {
        return List.of(A2AServerFeature.create(new A2AAgentCardProvider(testAgentCard()), EXECUTOR));
    }

    @Test
    void shouldListTasksThroughJsonRpcRouteWithPagination() throws Exception {
        JsonObject firstPage = post("list-1", 1, null);

        assertEquals("2.0", firstPage.getString("jsonrpc"));
        assertEquals("list-1", firstPage.getString("id"));
        assertEquals("tasks/list", firstPage.getJsonObject("result").getString("kind"));
        assertEquals(1, firstPage.getJsonObject("result").getJsonArray("tasks").size());
        assertEquals("task-1", firstPage.getJsonObject("result").getString("nextCursor"));
        assertEquals("task-1", firstPage.getJsonObject("result").getJsonArray("tasks").getJsonObject(0).getString("id"));
        assertEquals("ctx-1", firstPage.getJsonObject("result").getJsonArray("tasks").getJsonObject(0).getString("contextId"));
        assertEquals("completed",
                     firstPage.getJsonObject("result")
                             .getJsonArray("tasks")
                             .getJsonObject(0)
                             .getJsonObject("status")
                             .getString("state"));
        assertEquals("text",
                     firstPage.getJsonObject("result")
                             .getJsonArray("tasks")
                             .getJsonObject(0)
                             .getJsonArray("history")
                             .getJsonObject(0)
                             .getJsonArray("parts")
                             .getJsonObject(0)
                             .getString("kind"));
        assertEquals("task-1",
                     firstPage.getJsonObject("result")
                             .getJsonArray("tasks")
                             .getJsonObject(0)
                             .getJsonArray("history")
                             .getJsonObject(0)
                             .getString("taskId"));
        assertEquals("ctx-1",
                     firstPage.getJsonObject("result")
                             .getJsonArray("tasks")
                             .getJsonObject(0)
                             .getJsonArray("history")
                             .getJsonObject(0)
                             .getString("contextId"));
        assertEquals("artifact-task-1",
                     firstPage.getJsonObject("result")
                             .getJsonArray("tasks")
                             .getJsonObject(0)
                             .getJsonArray("artifacts")
                             .getJsonObject(0)
                             .getString("artifactId"));

        JsonObject secondPage = post("list-2", 1, "task-1");

        assertEquals("task-2", secondPage.getJsonObject("result").getJsonArray("tasks").getJsonObject(0).getString("id"));
        assertFalse(secondPage.getJsonObject("result").containsKey("nextCursor"));
    }

    @Test
    void shouldRejectUnknownCursorInListTasksRoute() throws Exception {
        JsonObject response;
        try (var rpcResponse = client.rpcMethod("tasks/list")
                .rpcId("list-invalid")
                .param("cursor", "missing-task")
                .path("/a2a")
                .submit()) {
            response = rpcResponse.asJsonObject();
        }

        assertEquals("2.0", response.getString("jsonrpc"));
        assertEquals("list-invalid", response.getString("id"));
        assertEquals(-32602, response.getJsonObject("error").getInt("code"));
        assertEquals("Unknown cursor: missing-task", response.getJsonObject("error").getString("message"));
    }

    private JsonObject post(String rpcId, int limit, String cursor) throws Exception {
        var request = client.rpcMethod("tasks/list")
                .rpcId(rpcId)
                .param("limit", limit);
        if (cursor != null) {
            request.param("cursor", cursor);
        }
        try (var rpcResponse = request.path("/a2a").submit()) {
            return rpcResponse.asJsonObject();
        }
    }

    private static A2AAgentCard testAgentCard() {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("basic-agent")
                .description("Basic phase 2 agent card used by examples and tests.")
                .url(URI.create("http://127.0.0.1"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("basic-agent",
                                                        "Basic Agent",
                                                        "A simple agent card used for Helidon A2A bootstrap testing.")))
                .build();
    }

    private static final class A2AListingExecutor implements A2AExecutor {
        private final List<A2ATask> tasks = List.of(task("task-1", "ctx-1", "hello"),
                                                 task("task-2", "ctx-2", "world"));

        @Override
        public A2ATask submit(A2AMessage message) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void submitStreaming(A2AMessage message, Consumer<A2AStreamingEvent> consumer) {
            throw new UnsupportedOperationException();
        }

        @Override
        public A2ATask getTask(String taskId) {
            return tasks.stream()
                    .filter(task -> task.taskId().equals(taskId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Unknown taskId: " + taskId));
        }

        @Override
        public List<A2ATask> listTasks() {
            return tasks;
        }

        @Override
        public A2ATask cancelTask(String taskId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void subscribe(String taskId, Consumer<A2AStreamingEvent> consumer) {
            throw new UnsupportedOperationException();
        }

        private static A2ATask task(String taskId, String contextId, String text) {
            A2AMessage request = A2AMessage.create("msg-" + taskId,
                                          A2AMessageRole.USER,
                                          List.of(A2ATextPart.create(text)),
                                          taskId,
                                          contextId);
            A2AMessage reply = A2AMessage.create("reply-" + taskId,
                                        A2AMessageRole.AGENT,
                                        List.of(A2ATextPart.create("Echo: " + text)),
                                        taskId,
                                        contextId);
            A2AArtifact artifact = A2AArtifact.create("artifact-" + taskId,
                                             "response.txt",
                                             "text/plain",
                                             List.of(A2ATextPart.create("Echo: " + text)));
            return A2ATask.create(taskId,
                            contextId,
                            A2ATaskStatus.create(A2ATaskState.COMPLETED, reply, Instant.parse("2026-03-24T10:00:00Z")),
                            List.of(artifact),
                            List.of(request, reply));
        }
    }
}
