package io.helidon.extensions.a2a.core;

import java.util.Objects;

import io.helidon.extensions.a2a.model.A2AAgentCard;

public final class A2AAgentCardProvider implements A2AAgentCardSupplier {
    private final A2AAgentCard agentCard;

    /**
     * Creates a new provider.
     *
     * @param agentCard supplied agent card
     */
    public A2AAgentCardProvider(A2AAgentCard agentCard) {
        this.agentCard = Objects.requireNonNull(agentCard, "agentCard must not be null");
    }

    @Override
    public A2AAgentCard agentCard() {
        return agentCard;
    }
}
