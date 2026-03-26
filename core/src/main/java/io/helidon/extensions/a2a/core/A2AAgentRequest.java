package io.helidon.extensions.a2a.core;

import java.util.List;
import java.util.Objects;

import io.helidon.extensions.a2a.model.A2AMessage;

public record A2AAgentRequest(String taskId,
                              String contextId,
                              A2AMessage message,
                              List<A2AMessage> history) {
    /** Creates a new instance. */
    public A2AAgentRequest {
        Objects.requireNonNull(taskId, "taskId must not be null");
        Objects.requireNonNull(contextId, "contextId must not be null");
        Objects.requireNonNull(message, "message must not be null");
        Objects.requireNonNull(history, "history must not be null");
        history = List.copyOf(history);
    }
}
