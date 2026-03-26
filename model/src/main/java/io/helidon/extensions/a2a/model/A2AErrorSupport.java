package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

final class A2AErrorSupport {
    private A2AErrorSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2AError create(int code, String message) {
        return A2AError.builder()
                .code(code)
                .message(A2AValidationSupport.requireNotBlank(message, "message"))
                .build();
    }
}
