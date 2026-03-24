package io.helidon.extensions.a2a.model;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AgentCardTest {
    @Test
    void shouldCopyCollectionsDefensively() {
        List<String> inputModes = new ArrayList<>(List.of("text/plain"));
        List<String> outputModes = new ArrayList<>(List.of("text/plain"));
        List<AgentSkill> skills = new ArrayList<>(List.of(new AgentSkill("skill-1", "Skill", "Description")));

        AgentCard card = new AgentCard("1.0",
                                       "agent",
                                       "desc",
                                       URI.create("http://127.0.0.1"),
                                       new AgentCapabilities(true, false, false),
                                       inputModes,
                                       outputModes,
                                       skills);

        inputModes.add("application/json");
        outputModes.add("application/json");
        skills.add(new AgentSkill("skill-2", "Skill 2", "Description 2"));

        assertEquals(List.of("text/plain"), card.defaultInputModes());
        assertEquals(List.of("text/plain"), card.defaultOutputModes());
        assertEquals(1, card.skills().size());

        assertThrows(UnsupportedOperationException.class, () -> card.defaultInputModes().add("application/json"));
        assertThrows(UnsupportedOperationException.class, () -> card.defaultOutputModes().add("application/json"));
        assertThrows(UnsupportedOperationException.class,
                     () -> card.skills().add(new AgentSkill("skill-3", "Skill 3", "Description 3")));
    }

    @Test
    void shouldRejectNullProtocolVersion() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                                                     () -> new AgentCard(null,
                                                                         "agent",
                                                                         "desc",
                                                                         URI.create("http://127.0.0.1"),
                                                                         new AgentCapabilities(true, false, false),
                                                                         List.of("text/plain"),
                                                                         List.of("text/plain"),
                                                                         List.of(new AgentSkill("skill-1", "Skill", "Description"))));

        assertEquals("protocolVersion must not be null", exception.getMessage());
    }

    @Test
    void shouldRejectNullCapabilities() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                                                     () -> new AgentCard("1.0",
                                                                         "agent",
                                                                         "desc",
                                                                         URI.create("http://127.0.0.1"),
                                                                         null,
                                                                         List.of("text/plain"),
                                                                         List.of("text/plain"),
                                                                         List.of(new AgentSkill("skill-1", "Skill", "Description"))));

        assertEquals("capabilities must not be null", exception.getMessage());
    }
}
