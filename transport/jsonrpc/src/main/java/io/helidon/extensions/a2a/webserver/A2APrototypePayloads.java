package io.helidon.extensions.a2a.webserver;

import io.helidon.extensions.a2a.core.A2AStreamingResult;
import io.helidon.extensions.a2a.core.A2ATaskListResult;
import io.helidon.extensions.a2a.core.A2ATaskResult;
import io.helidon.extensions.a2a.model.A2AArtifact;
import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMethod;
import io.helidon.extensions.a2a.model.A2APart;
import io.helidon.extensions.a2a.model.A2AStreamingEvent;
import io.helidon.extensions.a2a.model.A2ATask;
import io.helidon.extensions.a2a.model.A2ATaskArtifactUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATaskCompletedEvent;
import io.helidon.extensions.a2a.model.A2ATaskStatus;
import io.helidon.extensions.a2a.model.A2ATaskStatusUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATextPart;

import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonValue;

final class A2APrototypePayloads {
    private A2APrototypePayloads() {
    }

    /** Performs the requested operation. */
    static JsonObject sendMessageResult(A2ATaskResult result) {
        return task(result.task());
    }

    /** Executes the operation. */
    static JsonObject taskResult(A2ATaskResult result) {
        return task(result.task());
    }

    /** Returns the requested value. */
    static JsonObject listTasksResult(A2ATaskListResult result) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("tasks", messagesAsTasks(result.tasks()))
                .add("kind", A2AMethod.LIST_TASKS.wireName());
        if (result.nextCursor() != null) {
            builder.add("nextCursor", result.nextCursor());
        }
        return builder.build();
    }

    /** Executes the operation. */
    static JsonObject streamEnvelope(JsonValue rpcId, A2AStreamingResult result) {
        JsonObjectBuilder envelope = Json.createObjectBuilder()
                .add("jsonrpc", "2.0")
                .add("result", streamingEvent(result.event()));

        if (rpcId == JsonValue.NULL) {
            envelope.add("id", JsonValue.NULL);
        } else {
            envelope.add("id", rpcId);
        }

        return envelope.build();
    }

    /** Executes the operation. */
    private static JsonObject task(A2ATask task) {
        return Json.createObjectBuilder()
                .add("id", task.taskId())
                .add("contextId", task.contextId())
                .add("status", taskStatus(task.status()))
                .add("artifacts", artifacts(task.artifacts()))
                .add("history", messages(task.history()))
                .add("kind", "task")
                .build();
    }

    /** Executes the operation. */
    private static JsonObject streamingEvent(A2AStreamingEvent event) {
        if (event instanceof A2ATaskArtifactUpdateEvent artifactUpdateEvent) {
            JsonObjectBuilder builder = Json.createObjectBuilder()
                    .add("taskId", artifactUpdateEvent.taskId())
                    .add("artifact", artifact(artifactUpdateEvent.artifact()))
                    .add("append", false)
                    .add("lastChunk", true)
                    .add("kind", "artifact-update");
            return builder.build();
        }
        if (event instanceof A2ATaskCompletedEvent completedEvent) {
            return statusUpdateEvent(completedEvent.taskId(), completedEvent.status(), true);
        }
        if (event instanceof A2ATaskStatusUpdateEvent statusUpdateEvent) {
            return statusUpdateEvent(statusUpdateEvent.taskId(),
                                     statusUpdateEvent.status(),
                                     isTerminal(statusUpdateEvent.status()));
        }
        throw new IllegalArgumentException("Unsupported streaming event: " + event.getClass().getName());
    }

    /** Executes the operation. */
    private static JsonObject taskStatus(A2ATaskStatus status) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("state", status.state().name().toLowerCase())
                .add("timestamp", status.timestamp().toString());
        if (status.message() != null) {
            builder.add("message", message(status.message()));
        }
        return builder.build();
    }

    /** Executes the operation. */
    private static JsonArrayBuilder artifacts(java.util.List<A2AArtifact> artifacts) {
        JsonArrayBuilder builder = Json.createArrayBuilder();
        artifacts.forEach(artifact -> builder.add(artifact(artifact)));
        return builder;
    }

    /** Executes the operation. */
    private static JsonObject artifact(A2AArtifact artifact) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("artifactId", artifact.artifactId())
                .add("name", artifact.name())
                .add("parts", parts(artifact.parts()));
        if (artifact.mimeType() != null && !artifact.mimeType().isBlank()) {
            builder.add("metadata",
                        Json.createObjectBuilder().add("mimeType", artifact.mimeType()));
        }
        return builder.build();
    }

    /** Executes the operation. */
    private static JsonArrayBuilder messages(java.util.List<A2AMessage> messages) {
        JsonArrayBuilder builder = Json.createArrayBuilder();
        messages.forEach(message -> builder.add(message(message)));
        return builder;
    }

    /** Executes the operation. */
    private static JsonArrayBuilder messagesAsTasks(java.util.List<A2ATask> tasks) {
        JsonArrayBuilder builder = Json.createArrayBuilder();
        tasks.forEach(task -> builder.add(task(task)));
        return builder;
    }

    /** Executes the operation. */
    private static JsonObject message(A2AMessage message) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("role", message.role().name().toLowerCase())
                .add("parts", parts(message.parts()))
                .add("messageId", message.messageId())
                .add("kind", "message");
        if (message.contextId() != null) {
            builder.add("contextId", message.contextId());
        }
        if (message.taskId() != null) {
            builder.add("taskId", message.taskId());
        }
        return builder.build();
    }

    /** Executes the operation. */
    private static JsonArrayBuilder parts(java.util.List<? extends A2APart> parts) {
        JsonArrayBuilder builder = Json.createArrayBuilder();
        for (A2APart part : parts) {
            if (part instanceof A2ATextPart textPart) {
                builder.add(Json.createObjectBuilder()
                                    .add("text", textPart.text())
                                    .add("kind", textPart.kind()));
            }
        }
        return builder;
    }

    /** Executes the operation. */
    private static JsonObject statusUpdateEvent(String taskId, A2ATaskStatus status, boolean finalState) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("taskId", taskId)
                .add("status", taskStatus(status))
                .add("final", finalState)
                .add("kind", "status-update");
        if (status.message() != null && status.message().contextId() != null) {
            builder.add("contextId", status.message().contextId());
        }
        return builder.build();
    }

    /** Returns whether the condition is met. */
    private static boolean isTerminal(A2ATaskStatus status) {
        return switch (status.state()) {
        case COMPLETED, CANCELED, FAILED, REJECTED -> true;
        case SUBMITTED, WORKING, INPUT_REQUIRED, AUTH_REQUIRED -> false;
        default -> throw new IllegalArgumentException("Unsupported task state: " + status.state());
        };
    }
}
