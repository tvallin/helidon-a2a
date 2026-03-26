package io.helidon.extensions.a2a.grpc;

import java.net.URI;
import java.util.List;

import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentInterface;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.extensions.a2a.model.A2ATransport;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class A2AGrpcPayloadsTest {
    @Test
    void shouldMapAdditionalInterfacesToGrpcPayload() {
        A2AAgentCard agentCard = A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("grpc-agent")
                .description("desc")
                .url(URI.create("dns:///agent:7443"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("skill-1", "Skill", "Description")))
                .preferredTransport(A2ATransport.GRPC)
                .addAdditionalInterfaces(List.of(A2AAgentInterface.create(URI.create("http://127.0.0.1/a2a"),
                                                                          A2ATransport.JSON_RPC),
                                                A2AAgentInterface.create(URI.create("http://127.0.0.1/http"),
                                                                          A2ATransport.HTTP_JSON)))
                .build();

        AgentCard payload = A2AGrpcPayloads.agentCard(agentCard);

        assertEquals(A2ATransport.GRPC.wireName(), payload.getPreferredTransport());
        assertEquals(2, payload.getAdditionalInterfacesCount());
        assertEquals(A2ATransport.JSON_RPC.wireName(), payload.getAdditionalInterfaces(0).getTransport());
        assertEquals("http://127.0.0.1/a2a", payload.getAdditionalInterfaces(0).getUrl());
    }
}
