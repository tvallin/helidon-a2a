package io.helidon.extensions.a2a.webserver;

import java.time.Instant;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonValue;

final class PrototypePayloads {
    private PrototypePayloads() {
    }

    static JsonObject sendMessageResult(String taskId, String messageId, String message) {
        return Json.createObjectBuilder()
                .add("accepted", true)
                .add("taskId", taskId)
                .add("messageId", messageId)
                .add("echo", message)
                .add("state", "submitted")
                .build();
    }

    static JsonObject streamEnvelope(JsonValue rpcId, String eventType, String taskId, String state, String message) {
        JsonObjectBuilder result = Json.createObjectBuilder()
                .add("eventType", eventType)
                .add("taskId", taskId)
                .add("state", state)
                .add("message", message)
                .add("timestamp", Instant.now().toString());

        if ("artifact-update".equals(eventType)) {
            result.add("artifact", Json.createObjectBuilder()
                    .add("name", "response.txt")
                    .add("mimeType", "text/plain")
                    .add("parts", Json.createArrayBuilder().add("Echo: " + message)));
        }

        JsonObjectBuilder envelope = Json.createObjectBuilder()
                .add("jsonrpc", "2.0")
                .add("result", result);

        if (rpcId == JsonValue.NULL) {
            envelope.add("id", JsonValue.NULL);
        } else {
            envelope.add("id", rpcId);
        }

        return envelope.build();
    }
}
