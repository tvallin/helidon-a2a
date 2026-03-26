package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

final class A2AAgentSkillSupport {
    private A2AAgentSkillSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2AAgentSkill create(String id, String name, String description) {
        return A2AAgentSkill.builder()
                .id(A2AValidationSupport.requireNotBlank(id, "id"))
                .name(A2AValidationSupport.requireNotBlank(name, "name"))
                .description(A2AValidationSupport.requireNotBlank(description, "description"))
                .build();
    }
}
