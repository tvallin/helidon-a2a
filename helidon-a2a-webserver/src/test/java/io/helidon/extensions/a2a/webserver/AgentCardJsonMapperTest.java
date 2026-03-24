package io.helidon.extensions.a2a.webserver;

import jakarta.json.JsonObject;

import org.junit.jupiter.api.Test;

import io.helidon.extensions.a2a.testing.TestAgentCards;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AgentCardJsonMapperTest {
    @Test
    void shouldMapAgentCardToJson() {
        JsonObject json = new AgentCardJsonMapper().map(TestAgentCards.basicCard());

        assertEquals("1.0", json.getString("protocolVersion"));
        assertEquals("helidon-a2a-basic-agent", json.getString("name"));
        assertEquals("Basic phase 2 agent card used by examples and tests.", json.getString("description"));
        assertEquals("http://127.0.0.1", json.getString("url"));
        assertTrue(json.getJsonObject("capabilities").getBoolean("streaming"));
        assertFalse(json.getJsonObject("capabilities").getBoolean("pushNotifications"));
        assertFalse(json.getJsonObject("capabilities").getBoolean("stateTransitionHistory"));
        assertEquals("text/plain", json.getJsonArray("defaultInputModes").getString(0));
        assertEquals("text/plain", json.getJsonArray("defaultOutputModes").getString(0));
        assertEquals(1, json.getJsonArray("skills").size());
        assertEquals("basic-agent", json.getJsonArray("skills").getJsonObject(0).getString("id"));
        assertEquals("Basic Agent", json.getJsonArray("skills").getJsonObject(0).getString("name"));
    }
}
