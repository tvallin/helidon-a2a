package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

final class A2ATaskQueryRequestSupport {
    private A2ATaskQueryRequestSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2ATaskQueryRequest create(String taskId) {
        return A2ATaskQueryRequest.builder()
                .taskId(A2AValidationSupport.requireNotBlank(taskId, "taskId"))
                .build();
    }
}
