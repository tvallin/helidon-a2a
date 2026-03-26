package io.helidon.extensions.a2a.core;

import java.util.Objects;

import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AMethod;

public final class A2ACapabilityValidator {
    private A2ACapabilityValidator() {
    }

    /**
     * Validates that the advertised agent capabilities support a method.
     *
     * @param agentCard agent card to inspect
     * @param method requested method
     */
    public static void requireSupported(A2AAgentCard agentCard, A2AMethod method) {
        Objects.requireNonNull(agentCard, "agentCard must not be null");
        Objects.requireNonNull(method, "method must not be null");

        if (method.requiresStreaming() && !agentCard.capabilities().streaming()) {
            throw new IllegalArgumentException("Method " + method.wireName() + " requires streaming capability");
        }
    }
}
