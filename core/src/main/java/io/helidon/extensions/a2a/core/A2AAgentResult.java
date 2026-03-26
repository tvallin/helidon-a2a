package io.helidon.extensions.a2a.core;

import java.util.List;
import java.util.Objects;

import io.helidon.extensions.a2a.model.A2AArtifact;
import io.helidon.extensions.a2a.model.A2AMessage;

public record A2AAgentResult(A2AMessage message,
                             List<A2AArtifact> artifacts) {
    /** Creates a new instance. */
    public A2AAgentResult {
        Objects.requireNonNull(message, "message must not be null");
        Objects.requireNonNull(artifacts, "artifacts must not be null");
        artifacts = List.copyOf(artifacts);
    }
}
