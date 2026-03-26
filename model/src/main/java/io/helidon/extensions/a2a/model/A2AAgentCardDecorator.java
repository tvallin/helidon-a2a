package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

final class A2AAgentCardDecorator implements Prototype.BuilderDecorator<A2AAgentCard.BuilderBase<?, ?>> {
    @Override
    public void decorate(A2AAgentCard.BuilderBase<?, ?> builder) {
        builder.protocolVersion().ifPresent(value -> A2AProtocolVersion.requireSupported(value));
        builder.name().ifPresent(value -> A2AValidationSupport.requireNotBlank(value, "name"));
        builder.description().ifPresent(value -> A2AValidationSupport.requireNotBlank(value, "description"));
        A2ATransport.requireSupported(builder.preferredTransport());

        if (builder.defaultInputModes().isEmpty()) {
            throw new IllegalArgumentException("defaultInputModes must not be empty");
        }
        if (builder.defaultOutputModes().isEmpty()) {
            throw new IllegalArgumentException("defaultOutputModes must not be empty");
        }
        if (builder.skills().isEmpty()) {
            throw new IllegalArgumentException("skills must not be empty");
        }
    }
}
