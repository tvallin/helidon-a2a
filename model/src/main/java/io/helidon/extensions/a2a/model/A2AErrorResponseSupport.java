package io.helidon.extensions.a2a.model;

import java.util.Objects;

import io.helidon.builder.api.Prototype;

final class A2AErrorResponseSupport {
    private A2AErrorResponseSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2AErrorResponse create(String requestId, A2AError error) {
        Objects.requireNonNull(error, "error must not be null");
        return A2AErrorResponse.builder()
                .requestId(A2AValidationSupport.requireNotBlank(requestId, "requestId"))
                .error(error)
                .build();
    }
}
