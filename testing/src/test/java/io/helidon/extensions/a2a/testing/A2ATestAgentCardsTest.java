package io.helidon.extensions.a2a.testing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class A2ATestAgentCardsTest {
    @Test
    void shouldCreateExpectedBasicCard() {
        var card = A2ATestAgentCards.basicCard();

        assertEquals("1.0", card.protocolVersion());
        assertEquals("basic-agent", card.name());
        assertEquals("Basic phase 2 agent card used by examples and tests.", card.description());
        assertEquals("http://127.0.0.1", card.url().toString());
        assertTrue(card.capabilities().streaming());
        assertFalse(card.capabilities().pushNotifications());
        assertFalse(card.capabilities().stateTransitionHistory());
        assertEquals(1, card.defaultInputModes().size());
        assertEquals(1, card.defaultOutputModes().size());
        assertEquals(1, card.skills().size());
    }

    @Test
    void shouldReturnNewCardInstanceForEachCall() {
        var first = A2ATestAgentCards.basicCard();
        var second = A2ATestAgentCards.basicCard();

        assertNotSame(first, second);
        assertEquals(first, second);
    }
}
