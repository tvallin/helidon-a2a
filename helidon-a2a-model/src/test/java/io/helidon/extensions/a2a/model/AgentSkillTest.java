package io.helidon.extensions.a2a.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AgentSkillTest {
    @Test
    void shouldCreateSkill() {
        AgentSkill skill = new AgentSkill("skill-1", "Skill", "Description");

        assertEquals("skill-1", skill.id());
        assertEquals("Skill", skill.name());
        assertEquals("Description", skill.description());
    }

    @Test
    void shouldRejectNullId() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                                                     () -> new AgentSkill(null, "Skill", "Description"));

        assertEquals("id must not be null", exception.getMessage());
    }

    @Test
    void shouldRejectNullName() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                                                     () -> new AgentSkill("skill-1", null, "Description"));

        assertEquals("name must not be null", exception.getMessage());
    }

    @Test
    void shouldRejectNullDescription() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                                                     () -> new AgentSkill("skill-1", "Skill", null));

        assertEquals("description must not be null", exception.getMessage());
    }
}
