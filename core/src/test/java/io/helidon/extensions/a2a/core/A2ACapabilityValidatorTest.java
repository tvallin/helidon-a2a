package io.helidon.extensions.a2a.core;

import java.net.URI;
import java.util.List;

import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.extensions.a2a.model.A2AMethod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class A2ACapabilityValidatorTest {
    @Test
    void shouldAcceptStreamingMethodWhenCapabilityEnabled() {
        assertDoesNotThrow(() -> A2ACapabilityValidator.requireSupported(agentCard(true),
                                                                         A2AMethod.SEND_STREAMING_MESSAGE));
    }

    @Test
    void shouldRejectStreamingMethodWhenCapabilityDisabled() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                         () -> A2ACapabilityValidator.requireSupported(agentCard(false),
                                                                                                       A2AMethod.SUBSCRIBE_TO_TASK));

        assertEquals("Method tasks/subscribe requires streaming capability", exception.getMessage());
    }

    private static A2AAgentCard agentCard(boolean streaming) {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("agent")
                .description("desc")
                .url(URI.create("http://127.0.0.1"))
                .capabilities(A2AAgentCapabilities.create(streaming, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("skill-1", "Skill", "Description")))
                .build();
    }
}
