package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

/**
 * Skill advertised by an agent card.
 */
@Prototype.Blueprint(decorator = A2AAgentSkillDecorator.class)
@Prototype.CustomMethods(A2AAgentSkillSupport.class)
interface A2AAgentSkillBlueprint {
    /**
     * Stable skill identifier.
     *
     * @return skill identifier
     */
    String id();

    /**
     * Human-readable skill name.
     *
     * @return skill name
     */
    String name();

    /**
     * Human-readable skill description.
     *
     * @return skill description
     */
    String description();
}
