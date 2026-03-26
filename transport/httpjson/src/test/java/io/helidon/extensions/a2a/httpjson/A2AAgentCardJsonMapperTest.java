package io.helidon.extensions.a2a.httpjson;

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

class A2AAgentCardJsonMapperTest {
    @Test
    void shouldProjectHttpJsonAsPrimaryInterface() {
        JsonObject json = new A2AAgentCardJsonMapper().map(testAgentCard(), URI.create("http://127.0.0.1/a2a"));

        assertEquals("http://127.0.0.1/a2a", json.getString("url"));
        assertEquals(A2ATransport.HTTP_JSON.wireName(), json.getString("preferredTransport"));
        assertEquals(2, json.getJsonArray("additionalInterfaces").size());
        assertEquals(A2ATransport.JSON_RPC.wireName(),
                     json.getJsonArray("additionalInterfaces").getJsonObject(0).getString("transport"));
    }

    private static A2AAgentCard testAgentCard() {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("httpjson-agent")
                .description("HTTP JSON phase 6 agent card used by tests.")
                .url(URI.create("http://127.0.0.1/jsonrpc"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("httpjson-agent",
                                                        "HTTP JSON Agent",
                                                        "A simple agent card used for HTTP+JSON transport testing.")))
                .preferredTransport(A2ATransport.JSON_RPC)
                .addAdditionalInterfaces(List.of(A2AAgentInterface.create(URI.create("http://127.0.0.1/original-http"),
                                                                          A2ATransport.HTTP_JSON),
                                                A2AAgentInterface.create(URI.create("dns:///agent:7443"),
                                                                          A2ATransport.GRPC)))
                .build();
    }
}
