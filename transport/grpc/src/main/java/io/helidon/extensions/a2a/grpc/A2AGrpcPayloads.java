package io.helidon.extensions.a2a.grpc;

import java.time.Instant;
import java.util.List;

import io.helidon.extensions.a2a.core.A2ATaskResult;
import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentInterface;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.extensions.a2a.model.A2AArtifact;
import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2APart;
import io.helidon.extensions.a2a.model.A2AStreamingEvent;
import io.helidon.extensions.a2a.model.A2ATask;
import io.helidon.extensions.a2a.model.A2ATaskArtifactUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATaskCompletedEvent;
import io.helidon.extensions.a2a.model.A2ATaskState;
import io.helidon.extensions.a2a.model.A2ATaskStatus;
import io.helidon.extensions.a2a.model.A2ATaskStatusUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATextPart;

import com.google.protobuf.Timestamp;

final class A2AGrpcPayloads {
    private A2AGrpcPayloads() {
    }

    /** Executes the operation. */
    static A2AMessage message(SendMessageRequest request) {
        if (!request.hasRequest()) {
            throw new IllegalArgumentException("message is required");
        }
        return message(request.getRequest());
    }

    /** Executes the operation. */
    static A2AMessage message(Message message) {
        List<A2APart> parts = message.getContentList().stream()
                .map(A2AGrpcPayloads::part)
                .toList();
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("message must include at least one text part");
        }
        return A2AMessage.create(message.getMessageId(),
                                 message.getRole() == Role.ROLE_AGENT ? A2AMessageRole.AGENT : A2AMessageRole.USER,
                                 parts,
                                 blankToNull(message.getTaskId()),
                                 blankToNull(message.getContextId()));
    }

    /** Performs the requested operation. */
    static SendMessageResponse sendMessageResponse(A2ATaskResult taskResult) {
        return SendMessageResponse.newBuilder()
                .setTask(task(taskResult.task()))
                .build();
    }

    /** Executes the operation. */
    static StreamResponse streamTask(A2ATask task) {
        return StreamResponse.newBuilder()
                .setTask(task(task))
                .build();
    }

    /** Executes the operation. */
    static StreamResponse streamEvent(A2AStreamingEvent event) {
        return switch (event) {
            case A2ATaskStatusUpdateEvent updateEvent -> StreamResponse.newBuilder()
                    .setStatusUpdate(taskStatusUpdate(updateEvent.taskId(),
                                                      updateEvent.status(),
                                                      isTerminal(updateEvent.status().state())))
                    .build();
            case A2ATaskArtifactUpdateEvent artifactUpdateEvent -> StreamResponse.newBuilder()
                    .setArtifactUpdate(taskArtifactUpdate(artifactUpdateEvent))
                    .build();
            case A2ATaskCompletedEvent completedEvent -> StreamResponse.newBuilder()
                    .setStatusUpdate(taskStatusUpdate(completedEvent.taskId(), completedEvent.status(), true))
                    .build();
            default -> throw new IllegalArgumentException("Unsupported streaming event: " + event.getClass().getName());
        };
    }

    /** Returns the requested value. */
    static AgentCard agentCard(A2AAgentCard agentCard) {
        return AgentCard.newBuilder()
                .setProtocolVersion(agentCard.protocolVersion())
                .setName(agentCard.name())
                .setDescription(agentCard.description())
                .setUrl(agentCard.url().toString())
                .setPreferredTransport(agentCard.preferredTransport().wireName())
                .setVersion(agentCard.protocolVersion())
                .setCapabilities(agentCapabilities(agentCard.capabilities()))
                .addAllDefaultInputModes(agentCard.defaultInputModes())
                .addAllDefaultOutputModes(agentCard.defaultOutputModes())
                .addAllSkills(agentCard.skills().stream().map(A2AGrpcPayloads::agentSkill).toList())
                .addAllAdditionalInterfaces(agentCard.additionalInterfaces()
                                                    .stream()
                                                    .map(A2AGrpcPayloads::agentInterface)
                                                    .toList())
                .build();
    }

    /** Executes the operation. */
    static Task task(A2ATask task) {
        return Task.newBuilder()
                .setId(task.taskId())
                .setContextId(task.contextId())
                .setStatus(taskStatus(task.status()))
                .addAllArtifacts(task.artifacts().stream().map(A2AGrpcPayloads::artifact).toList())
                .addAllHistory(task.history().stream().map(A2AGrpcPayloads::message).toList())
                .build();
    }

    /** Executes the operation. */
    private static Message message(A2AMessage message) {
        Message.Builder builder = Message.newBuilder()
                .setMessageId(message.messageId())
                .setRole(message.role() == A2AMessageRole.AGENT ? Role.ROLE_AGENT : Role.ROLE_USER)
                .addAllContent(message.parts().stream().map(A2AGrpcPayloads::part).toList());
        if (message.taskId() != null) {
            builder.setTaskId(message.taskId());
        }
        if (message.contextId() != null) {
            builder.setContextId(message.contextId());
        }
        return builder.build();
    }

    /** Executes the operation. */
    private static TaskStatus taskStatus(A2ATaskStatus status) {
        TaskStatus.Builder builder = TaskStatus.newBuilder()
                .setState(taskState(status.state()))
                .setTimestamp(timestamp(status.timestamp()));
        if (status.message() != null) {
            builder.setUpdate(message(status.message()));
        }
        return builder.build();
    }

    /**
     * Builds a task status update event payload.
     *
     * @param taskId task identifier
     * @param status task status
     * @param isFinal whether the state is terminal
     * @return gRPC task status update event
     */
    private static TaskStatusUpdateEvent taskStatusUpdate(String taskId, A2ATaskStatus status, boolean isFinal) {
        TaskStatusUpdateEvent.Builder builder = TaskStatusUpdateEvent.newBuilder()
                .setTaskId(taskId)
                .setStatus(taskStatus(status))
                .setFinal(isFinal);
        if (status.message() != null && status.message().contextId() != null) {
            builder.setContextId(status.message().contextId());
        }
        return builder.build();
    }

    /** Executes the operation. */
    private static TaskArtifactUpdateEvent taskArtifactUpdate(A2ATaskArtifactUpdateEvent event) {
        TaskArtifactUpdateEvent.Builder builder = TaskArtifactUpdateEvent.newBuilder()
                .setTaskId(event.taskId())
                .setArtifact(artifact(event.artifact()))
                .setAppend(false)
                .setLastChunk(true);
        return builder.build();
    }

    /** Executes the operation. */
    private static Artifact artifact(A2AArtifact artifact) {
        return Artifact.newBuilder()
                .setArtifactId(artifact.artifactId())
                .setName(artifact.name())
                .setDescription(artifact.mimeType())
                .addAllParts(artifact.parts().stream().map(A2AGrpcPayloads::part).toList())
                .build();
    }

    /** Executes the operation. */
    private static Part part(A2APart part) {
        return switch (part) {
        case A2ATextPart textPart -> Part.newBuilder().setText(textPart.text()).build();
        default -> throw new IllegalArgumentException("Unsupported part type: " + part.getClass().getName());
        };
    }

    /** Executes the operation. */
    private static A2APart part(Part part) {
        return switch (part.getPartCase()) {
        case TEXT -> A2ATextPart.create(part.getText());
        case FILE, DATA, PART_NOT_SET -> throw new IllegalArgumentException("Only text parts are currently supported");
        };
    }

    /** Executes the operation. */
    private static AgentCapabilities agentCapabilities(A2AAgentCapabilities capabilities) {
        return AgentCapabilities.newBuilder()
                .setStreaming(capabilities.streaming())
                .setPushNotifications(capabilities.pushNotifications())
                .build();
    }

    /** Executes the operation. */
    private static AgentSkill agentSkill(A2AAgentSkill skill) {
        return AgentSkill.newBuilder()
                .setId(skill.id())
                .setName(skill.name())
                .setDescription(skill.description())
                .build();
    }

    /** Executes the operation. */
    private static AgentInterface agentInterface(A2AAgentInterface agentInterface) {
        return AgentInterface.newBuilder()
                .setUrl(agentInterface.url().toString())
                .setTransport(agentInterface.transport().wireName())
                .build();
    }

    /** Executes the operation. */
    private static TaskState taskState(A2ATaskState taskState) {
        return switch (taskState) {
        case SUBMITTED -> TaskState.TASK_STATE_SUBMITTED;
        case WORKING -> TaskState.TASK_STATE_WORKING;
        case INPUT_REQUIRED -> TaskState.TASK_STATE_INPUT_REQUIRED;
        case AUTH_REQUIRED -> TaskState.TASK_STATE_AUTH_REQUIRED;
        case COMPLETED -> TaskState.TASK_STATE_COMPLETED;
        case CANCELED -> TaskState.TASK_STATE_CANCELLED;
        case FAILED -> TaskState.TASK_STATE_FAILED;
        case REJECTED -> TaskState.TASK_STATE_REJECTED;
        default -> throw new IllegalArgumentException("Unsupported task state: " + taskState);
        };
    }

    /** Executes the operation. */
    private static Timestamp timestamp(Instant instant) {
        return Timestamp.newBuilder()
                .setSeconds(instant.getEpochSecond())
                .setNanos(instant.getNano())
                .build();
    }

    /** Returns whether the condition is met. */
    private static boolean isTerminal(A2ATaskState state) {
        return switch (state) {
        case COMPLETED, CANCELED, FAILED, REJECTED -> true;
        case SUBMITTED, WORKING, INPUT_REQUIRED, AUTH_REQUIRED -> false;
        default -> throw new IllegalArgumentException("Unsupported task state: " + state);
        };
    }

    /** Executes the operation. */
    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
