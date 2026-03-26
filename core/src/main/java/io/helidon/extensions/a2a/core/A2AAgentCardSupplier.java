package io.helidon.extensions.a2a.core;

import io.helidon.extensions.a2a.model.A2AAgentCard;

/**
 * Supplies the active agent card.
 */
@FunctionalInterface
public interface A2AAgentCardSupplier {
    /**
     * Returns the active agent card.
     *
     * @return active agent card
     */
    A2AAgentCard agentCard();
}
