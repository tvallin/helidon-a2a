package io.helidon.extensions.a2a.webserver;

import java.time.Instant;
import java.util.List;

import io.helidon.extensions.a2a.core.A2AStreamingResult;
import io.helidon.extensions.a2a.core.A2ATaskListResult;
import io.helidon.extensions.a2a.core.A2ATaskResult;
import io.helidon.extensions.a2a.model.A2AArtifact;
import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2ATask;
import io.helidon.extensions.a2a.model.A2ATaskArtifactUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATaskCompletedEvent;
import io.helidon.extensions.a2a.model.A2ATaskState;
import io.helidon.extensions.a2a.model.A2ATaskStatus;
import io.helidon.extensions.a2a.model.A2ATaskStatusUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATextPart;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class A2APrototypePayloadsTest {
    @Test
    void shouldBuildSendMessagePayload() {
        A2ATask task = task(A2ATaskState.COMPLETED);
        JsonObject result = A2APrototypePayloads.sendMessageResult(new A2ATaskResult(task));

        assertEquals("task-123", result.getString("id"));
        assertEquals("task-123", result.getString("contextId"));
        assertEquals("completed", result.getJsonObject("status").getString("state"));
        assertEquals("msg-456", result.getJsonArray("history").getJsonObject(0).getString("messageId"));
        assertEquals("hello",
                     result.getJsonArray("history")
                             .getJsonObject(0)
                             .getJsonArray("parts")
                             .getJsonObject(0)
                             .getString("text"));
        assertEquals("artifact-1", result.getJsonArray("artifacts").getJsonObject(0).getString("artifactId"));
        assertEquals("task", result.getString("kind"));
    }

    @Test
    void shouldBuildStreamingEnvelope() {
        A2AArtifact artifact = A2AArtifact.create("artifact-1",
                                         "response.txt",
                                         "text/plain",
                                         List.of(A2ATextPart.create("Echo: hello")));
        JsonObject envelope = A2APrototypePayloads.streamEnvelope(Json.createValue("rpc-1"),
                                                              new A2AStreamingResult(A2ATaskArtifactUpdateEvent.create("task-123", artifact)));

        assertEquals("2.0", envelope.getString("jsonrpc"));
        assertEquals("rpc-1", envelope.getString("id"));
        assertEquals("artifact-update", envelope.getJsonObject("result").getString("kind"));
        assertEquals("response.txt", envelope.getJsonObject("result").getJsonObject("artifact").getString("name"));
        assertEquals("Echo: hello",
                     envelope.getJsonObject("result")
                             .getJsonObject("artifact")
                             .getJsonArray("parts")
                             .getJsonObject(0)
                             .getString("text"));
        assertEquals("text/plain",
                     envelope.getJsonObject("result")
                             .getJsonObject("artifact")
                             .getJsonObject("metadata")
                             .getString("mimeType"));
    }

    @Test
    void shouldPreserveNullRpcId() {
        JsonObject envelope = A2APrototypePayloads.streamEnvelope(JsonValue.NULL,
                                                              new A2AStreamingResult(A2ATaskCompletedEvent.create("task-123",
                                                                                                           status(A2ATaskState.COMPLETED))));

        assertEquals(JsonValue.ValueType.NULL, envelope.get("id").getValueType());
    }

    @Test
    void shouldSkipArtifactForNonArtifactEvents() {
        JsonObject envelope = A2APrototypePayloads.streamEnvelope(Json.createValue("rpc-1"),
                                                              new A2AStreamingResult(A2ATaskStatusUpdateEvent.create("task-123",
                                                                                                              status(A2ATaskState.WORKING))));

        assertFalse(envelope.getJsonObject("result").containsKey("artifact"));
        assertEquals("status-update", envelope.getJsonObject("result").getString("kind"));
        assertEquals(false, envelope.getJsonObject("result").getBoolean("final"));
    }

    @Test
    void shouldMapCompletedEventToFinalStatusUpdate() {
        JsonObject envelope = A2APrototypePayloads.streamEnvelope(Json.createValue("rpc-1"),
                                                              new A2AStreamingResult(A2ATaskCompletedEvent.create("task-123",
                                                                                                           status(A2ATaskState.COMPLETED))));

        assertEquals("status-update", envelope.getJsonObject("result").getString("kind"));
        assertEquals(true, envelope.getJsonObject("result").getBoolean("final"));
        assertEquals("completed", envelope.getJsonObject("result").getJsonObject("status").getString("state"));
    }

    @Test
    void shouldBuildListTasksPayload() {
        JsonObject result = A2APrototypePayloads.listTasksResult(new A2ATaskListResult(List.of(task(A2ATaskState.COMPLETED)), "task-123"));

        assertEquals("tasks/list", result.getString("kind"));
        assertEquals(1, result.getJsonArray("tasks").size());
        assertEquals("task-123", result.getString("nextCursor"));
    }

    private static A2ATask task(A2ATaskState state) {
        A2AMessage message = A2AMessage.create("msg-456",
                                      A2AMessageRole.USER,
                                      List.of(A2ATextPart.create("hello")),
                                      "task-123",
                                      "task-123");
        A2AArtifact artifact = A2AArtifact.create("artifact-1",
                                         "response.txt",
                                         "text/plain",
                                         List.of(A2ATextPart.create("Echo: hello")));
        return A2ATask.create("task-123",
                        "task-123",
                        status(state),
                        List.of(artifact),
                        List.of(message));
    }

    private static A2ATaskStatus status(A2ATaskState state) {
        return A2ATaskStatus.create(state,
                              A2AMessage.create("msg-456",
                                          A2AMessageRole.AGENT,
                                          List.of(A2ATextPart.create("Echo: hello")),
                                          "task-123",
                                          "task-123"),
                              Instant.parse("2026-03-24T10:00:00Z"));
    }
}
