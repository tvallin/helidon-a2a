package io.helidon.extensions.a2a.core;

import java.util.Objects;

import io.helidon.extensions.a2a.model.AgentCard;

public final class StaticAgentCardProvider implements AgentCardProvider {
    private final AgentCard agentCard;

    public StaticAgentCardProvider(AgentCard agentCard) {
        this.agentCard = Objects.requireNonNull(agentCard, "agentCard must not be null");
    }

    @Override
    public AgentCard agentCard() {
        return agentCard;
    }
}
