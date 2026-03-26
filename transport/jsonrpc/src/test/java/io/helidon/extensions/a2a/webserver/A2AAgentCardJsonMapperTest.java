package io.helidon.extensions.a2a.webserver;

import java.net.URI;
import java.util.List;

import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentInterface;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.extensions.a2a.model.A2ATransport;

import jakarta.json.JsonObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class A2AAgentCardJsonMapperTest {
    @Test
    void shouldMapAgentCardToJson() {
        JsonObject json = new A2AAgentCardJsonMapper().map(testAgentCard());

        assertEquals("1.0", json.getString("protocolVersion"));
        assertEquals("basic-agent", json.getString("name"));
        assertEquals("Basic phase 2 agent card used by examples and tests.", json.getString("description"));
        assertEquals("http://127.0.0.1", json.getString("url"));
        assertEquals(A2ATransport.JSON_RPC.wireName(), json.getString("preferredTransport"));
        assertTrue(json.getJsonObject("capabilities").getBoolean("streaming"));
        assertFalse(json.getJsonObject("capabilities").getBoolean("pushNotifications"));
        assertFalse(json.getJsonObject("capabilities").getBoolean("stateTransitionHistory"));
        assertEquals("text/plain", json.getJsonArray("defaultInputModes").getString(0));
        assertEquals("text/plain", json.getJsonArray("defaultOutputModes").getString(0));
        assertEquals(1, json.getJsonArray("skills").size());
        assertEquals("basic-agent", json.getJsonArray("skills").getJsonObject(0).getString("id"));
        assertEquals("Basic Agent", json.getJsonArray("skills").getJsonObject(0).getString("name"));
        assertEquals(2, json.getJsonArray("additionalInterfaces").size());
        assertEquals("HTTP+JSON", json.getJsonArray("additionalInterfaces").getJsonObject(0).getString("transport"));
    }

    private static A2AAgentCard testAgentCard() {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("basic-agent")
                .description("Basic phase 2 agent card used by examples and tests.")
                .url(URI.create("http://127.0.0.1"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("basic-agent",
                                                        "Basic Agent",
                                                        "A simple agent card used for Helidon A2A bootstrap testing.")))
                .preferredTransport(A2ATransport.JSON_RPC)
                .addAdditionalInterfaces(List.of(A2AAgentInterface.create(URI.create("http://127.0.0.1/a2a"),
                                                                          A2ATransport.HTTP_JSON),
                                                A2AAgentInterface.create(URI.create("dns:///basic-agent:7443"),
                                                                          A2ATransport.GRPC)))
                .build();
    }
}
