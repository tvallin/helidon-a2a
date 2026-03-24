package io.helidon.extensions.a2a.testing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TestAgentCardsTest {
    @Test
    void shouldCreateExpectedBasicCard() {
        var card = TestAgentCards.basicCard();

        assertEquals("1.0", card.protocolVersion());
        assertEquals("helidon-a2a-basic-agent", card.name());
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
        var first = TestAgentCards.basicCard();
        var second = TestAgentCards.basicCard();

        assertNotSame(first, second);
        assertEquals(first, second);
    }
}
