package io.helidon.extensions.a2a.model;

import java.util.Objects;

import io.helidon.builder.api.Prototype;

final class A2AMessageSendRequestSupport {
    private A2AMessageSendRequestSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2AMessageSendRequest create(A2AMessage message) {
        Objects.requireNonNull(message, "message must not be null");
        return A2AMessageSendRequest.builder()
                .message(message)
                .build();
    }
}
