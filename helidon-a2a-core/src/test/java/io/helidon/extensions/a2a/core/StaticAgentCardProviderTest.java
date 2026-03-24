package io.helidon.extensions.a2a.core;

import org.junit.jupiter.api.Test;

import io.helidon.extensions.a2a.testing.TestAgentCards;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StaticAgentCardProviderTest {
    @Test
    void shouldReturnProvidedAgentCard() {
        var agentCard = TestAgentCards.basicCard();
        StaticAgentCardProvider provider = new StaticAgentCardProvider(agentCard);

        assertSame(agentCard, provider.agentCard());
    }

    @Test
    void shouldRejectNullAgentCard() {
        assertThrows(NullPointerException.class, () -> new StaticAgentCardProvider(null));
    }
}
