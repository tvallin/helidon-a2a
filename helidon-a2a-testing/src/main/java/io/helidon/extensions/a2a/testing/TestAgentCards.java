package io.helidon.extensions.a2a.testing;

import java.net.URI;
import java.util.List;

import io.helidon.extensions.a2a.model.AgentCapabilities;
import io.helidon.extensions.a2a.model.AgentCard;
import io.helidon.extensions.a2a.model.AgentSkill;

public final class TestAgentCards {
    private TestAgentCards() {
    }

    public static AgentCard basicCard() {
        return new AgentCard("1.0",
                             "helidon-a2a-basic-agent",
                             "Basic phase 2 agent card used by examples and tests.",
                             URI.create("http://127.0.0.1"),
                             new AgentCapabilities(true, false, false),
                             List.of("text/plain"),
                             List.of("text/plain"),
                             List.of(new AgentSkill("basic-agent",
                                                    "Basic Agent",
                                                    "A simple agent card used for Helidon A2A bootstrap testing.")));
    }
}
