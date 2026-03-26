package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

final class A2ATextPartSupport {
    private A2ATextPartSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2ATextPart create(String text) {
        return A2ATextPart.builder()
                .text(A2AValidationSupport.requireNotBlank(text, "text"))
                .build();
    }
}
