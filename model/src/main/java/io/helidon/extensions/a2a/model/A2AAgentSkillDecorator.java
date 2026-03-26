package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

final class A2AAgentSkillDecorator implements Prototype.BuilderDecorator<A2AAgentSkill.BuilderBase<?, ?>> {
    @Override
    public void decorate(A2AAgentSkill.BuilderBase<?, ?> builder) {
        builder.id().ifPresent(value -> A2AValidationSupport.requireNotBlank(value, "id"));
        builder.name().ifPresent(value -> A2AValidationSupport.requireNotBlank(value, "name"));
        builder.description().ifPresent(value -> A2AValidationSupport.requireNotBlank(value, "description"));
    }
}
