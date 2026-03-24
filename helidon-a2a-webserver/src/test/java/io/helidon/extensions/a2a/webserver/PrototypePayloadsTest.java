package io.helidon.extensions.a2a.webserver;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrototypePayloadsTest {
    @Test
    void shouldBuildSendMessagePayload() {
        JsonObject result = PrototypePayloads.sendMessageResult("task-123", "msg-456", "hello");

        assertTrue(result.getBoolean("accepted"));
        assertEquals("task-123", result.getString("taskId"));
        assertEquals("msg-456", result.getString("messageId"));
        assertEquals("submitted", result.getString("state"));
    }

    @Test
    void shouldBuildStreamingEnvelope() {
        JsonObject envelope = PrototypePayloads.streamEnvelope(Json.createValue("rpc-1"),
                                                              "artifact-update",
                                                              "task-123",
                                                              "working",
                                                              "hello");

        assertEquals("2.0", envelope.getString("jsonrpc"));
        assertEquals("rpc-1", envelope.getString("id"));
        assertEquals("artifact-update", envelope.getJsonObject("result").getString("eventType"));
        assertEquals("response.txt", envelope.getJsonObject("result").getJsonObject("artifact").getString("name"));
        assertEquals("Echo: hello",
                     envelope.getJsonObject("result").getJsonObject("artifact").getJsonArray("parts").getString(0));
        assertNotNull(envelope.getJsonObject("result").getString("timestamp"));
    }

    @Test
    void shouldPreserveNullRpcId() {
        JsonObject envelope = PrototypePayloads.streamEnvelope(JsonValue.NULL,
                                                              "task-complete",
                                                              "task-123",
                                                              "completed",
                                                              "hello");

        assertEquals(JsonValue.ValueType.NULL, envelope.get("id").getValueType());
    }

    @Test
    void shouldSkipArtifactForNonArtifactEvents() {
        JsonObject envelope = PrototypePayloads.streamEnvelope(Json.createValue("rpc-1"),
                                                              "status-update",
                                                              "task-123",
                                                              "working",
                                                              "hello");

        assertEquals(false, envelope.getJsonObject("result").containsKey("artifact"));
    }

    @Test
    void shouldCreateHttpFeature() {
        A2aServerFeature feature = A2aServerFeature.create(io.helidon.extensions.a2a.testing.TestAgentCards::basicCard);

        assertNotNull(feature);
        assertNotNull(feature.get());
    }
}
