package io.helidon.extensions.a2a.testing;

import java.net.URI;
import java.util.List;

import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentInterface;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.extensions.a2a.model.A2ATransport;

public final class A2ATestAgentCards {
    private A2ATestAgentCards() {
    }

    /**
     * Returns the single-transport test card.
     *
     * @return basic test agent card
     */
    public static A2AAgentCard basicCard() {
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
                .build();
    }

    /**
     * Returns the multi-transport test card.
     *
     * @return multi-transport test agent card
     */
    public static A2AAgentCard multiTransportCard() {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("basic-agent")
                .description("Basic phase 2 agent card used by examples and tests.")
                .url(URI.create("http://127.0.0.1/a2a"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("basic-agent",
                                                        "Basic Agent",
                                                        "A simple agent card used for Helidon A2A bootstrap testing.")))
                .preferredTransport(A2ATransport.JSON_RPC)
                .addAdditionalInterfaces(List.of(A2AAgentInterface.create(URI.create("http://127.0.0.1/http-json"),
                                                                          A2ATransport.HTTP_JSON),
                                                A2AAgentInterface.create(URI.create("http://127.0.0.1/grpc"),
                                                                          A2ATransport.GRPC)))
                .build();
    }
}
