package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

final class A2ATaskCancelRequestSupport {
    private A2ATaskCancelRequestSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2ATaskCancelRequest create(String taskId) {
        return A2ATaskCancelRequest.builder()
                .taskId(A2AValidationSupport.requireNotBlank(taskId, "taskId"))
                .build();
    }
}
