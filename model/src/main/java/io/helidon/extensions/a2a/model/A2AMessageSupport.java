package io.helidon.extensions.a2a.model;

import java.util.List;
import java.util.Objects;

import io.helidon.builder.api.Prototype;

final class A2AMessageSupport {
    private A2AMessageSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2AMessage create(String messageId,
                             A2AMessageRole role,
                             List<A2APart> parts,
                             String taskId,
                             String contextId) {
        Objects.requireNonNull(role, "role must not be null");
        A2AMessage.Builder builder = A2AMessage.builder()
                .messageId(A2AValidationSupport.requireNotBlank(messageId, "messageId"))
                .role(role)
                .addParts(A2AValidationSupport.copyOf(parts, "parts"));
        if (taskId != null) {
            builder.taskId(taskId);
        }
        if (contextId != null) {
            builder.contextId(contextId);
        }
        return builder.build();
    }
}
