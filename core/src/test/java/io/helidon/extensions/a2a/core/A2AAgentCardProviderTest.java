package io.helidon.extensions.a2a.core;

import java.net.URI;
import java.util.List;

import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentSkill;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class A2AAgentCardProviderTest {
    @Test
    void shouldReturnProvidedAgentCard() {
        A2AAgentCard agentCard = A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("agent")
                .description("desc")
                .url(URI.create("http://127.0.0.1"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("skill-1", "Skill", "Description")))
                .build();
        A2AAgentCardProvider provider = new A2AAgentCardProvider(agentCard);

        assertSame(agentCard, provider.agentCard());
    }

    @Test
    void shouldRejectNullAgentCard() {
        assertThrows(NullPointerException.class, () -> new A2AAgentCardProvider(null));
    }
}
