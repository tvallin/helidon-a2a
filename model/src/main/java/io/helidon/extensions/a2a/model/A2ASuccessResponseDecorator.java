package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

final class A2ASuccessResponseDecorator
        implements Prototype.BuilderDecorator<A2ASuccessResponse.BuilderBase<?, ?, ?>> {
    @Override
    public void decorate(A2ASuccessResponse.BuilderBase<?, ?, ?> builder) {
        builder.requestId().ifPresent(value -> A2AValidationSupport.requireNotBlank(value, "requestId"));
    }
}
