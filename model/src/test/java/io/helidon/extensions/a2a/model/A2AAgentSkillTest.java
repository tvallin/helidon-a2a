package io.helidon.extensions.a2a.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class A2AAgentSkillTest {
    @Test
    void shouldCreateSkill() {
        A2AAgentSkill skill = A2AAgentSkill.create("skill-1", "Skill", "Description");

        assertEquals("skill-1", skill.id());
        assertEquals("Skill", skill.name());
        assertEquals("Description", skill.description());
    }

    @Test
    void shouldRejectNullId() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                                                     () -> A2AAgentSkill.create(null, "Skill", "Description"));

        assertEquals("id must not be null", exception.getMessage());
    }

    @Test
    void shouldRejectNullName() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                                                     () -> A2AAgentSkill.create("skill-1", null, "Description"));

        assertEquals("name must not be null", exception.getMessage());
    }

    @Test
    void shouldRejectNullDescription() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                                                     () -> A2AAgentSkill.create("skill-1", "Skill", null));

        assertEquals("description must not be null", exception.getMessage());
    }

    @Test
    void shouldRejectBlankName() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                         () -> A2AAgentSkill.create("skill-1", " ", "Description"));

        assertEquals("name must not be blank", exception.getMessage());
    }
}
