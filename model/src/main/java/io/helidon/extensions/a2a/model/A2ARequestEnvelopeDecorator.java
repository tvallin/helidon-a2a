package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

final class A2ARequestEnvelopeDecorator
        implements Prototype.BuilderDecorator<A2ARequestEnvelope.BuilderBase<?, ?, ?>> {
    @Override
    public void decorate(A2ARequestEnvelope.BuilderBase<?, ?, ?> builder) {
        builder.requestId().ifPresent(value -> A2AValidationSupport.requireNotBlank(value, "requestId"));
        builder.method().ifPresent(value -> A2AValidationSupport.requireNotBlank(value, "method"));
    }
}
