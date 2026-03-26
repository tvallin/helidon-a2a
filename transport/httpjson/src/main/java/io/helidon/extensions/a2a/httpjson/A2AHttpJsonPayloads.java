package io.helidon.extensions.a2a.httpjson;

import io.helidon.extensions.a2a.core.A2AStreamingResult;
import io.helidon.extensions.a2a.core.A2ATaskListResult;
import io.helidon.extensions.a2a.core.A2ATaskResult;
import io.helidon.extensions.a2a.model.A2AArtifact;
import io.helidon.extensions.a2a.model.A2AMessage;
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

final class A2AHttpJsonPayloads {
    private A2AHttpJsonPayloads() {
    }

    /** Performs the requested operation. */
    static JsonObject sendMessageResponse(A2ATaskResult result) {
        return Json.createObjectBuilder()
                .add("task", task(result.task()))
                .build();
    }

    /** Executes the operation. */
    static JsonObject taskResponse(A2ATaskResult result) {
        return task(result.task());
    }

    /** Returns the requested value. */
    static JsonObject listTasksResponse(A2ATaskListResult result, Integer pageSize) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("tasks", tasks(result.tasks()));
        if (pageSize != null) {
            builder.add("pageSize", pageSize);
        }
        if (result.nextCursor() != null) {
            builder.add("nextPageToken", result.nextCursor());
        }
        return builder.build();
    }

    /** Executes the operation. */
    static JsonObject streamTask(A2ATaskResult result) {
        return Json.createObjectBuilder()
                .add("task", task(result.task()))
                .build();
    }

    /** Executes the operation. */
    static JsonObject streamEvent(A2AStreamingResult result) {
        return streamingEvent(result.event());
    }

    /** Executes the operation. */
    private static JsonObject streamingEvent(A2AStreamingEvent event) {
        if (event instanceof A2ATaskArtifactUpdateEvent artifactUpdateEvent) {
            return Json.createObjectBuilder()
                    .add("artifactUpdate", Json.createObjectBuilder()
                            .add("taskId", artifactUpdateEvent.taskId())
                            .add("artifact", artifact(artifactUpdateEvent.artifact()))
                            .add("append", false)
                            .add("lastChunk", true))
                    .build();
        }
        if (event instanceof A2ATaskCompletedEvent completedEvent) {
            return Json.createObjectBuilder()
                    .add("statusUpdate", statusUpdateEvent(completedEvent.taskId(), completedEvent.status(), true))
                    .build();
        }
        if (event instanceof A2ATaskStatusUpdateEvent statusUpdateEvent) {
            return Json.createObjectBuilder()
                    .add("statusUpdate", statusUpdateEvent(statusUpdateEvent.taskId(),
                                                          statusUpdateEvent.status(),
                                                          isTerminal(statusUpdateEvent.status())))
                    .build();
        }
        throw new IllegalArgumentException("Unsupported streaming event: " + event.getClass().getName());
    }

    /** Executes the operation. */
    private static JsonArrayBuilder tasks(java.util.List<A2ATask> tasks) {
        JsonArrayBuilder builder = Json.createArrayBuilder();
        tasks.forEach(task -> builder.add(task(task)));
        return builder;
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
            builder.add("metadata", Json.createObjectBuilder().add("mimeType", artifact.mimeType()));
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
