package io.helidon.extensions.a2a.model;

import java.util.Objects;

import io.helidon.builder.api.Prototype;

final class A2ATaskStatusUpdateEventSupport {
    private A2ATaskStatusUpdateEventSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2ATaskStatusUpdateEvent create(String taskId, A2ATaskStatus status) {
        Objects.requireNonNull(status, "status must not be null");
        return A2ATaskStatusUpdateEvent.builder()
                .taskId(A2AValidationSupport.requireNotBlank(taskId, "taskId"))
                .status(status)
                .build();
    }
}
