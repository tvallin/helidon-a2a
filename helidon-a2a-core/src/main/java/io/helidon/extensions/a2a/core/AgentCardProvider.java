package io.helidon.extensions.a2a.core;

import io.helidon.extensions.a2a.model.AgentCard;

@FunctionalInterface
public interface AgentCardProvider {
    AgentCard agentCard();
}
