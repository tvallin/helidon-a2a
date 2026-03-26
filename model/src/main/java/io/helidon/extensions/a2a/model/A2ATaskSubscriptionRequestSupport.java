package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

final class A2ATaskSubscriptionRequestSupport {
    private A2ATaskSubscriptionRequestSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2ATaskSubscriptionRequest create(String taskId) {
        return A2ATaskSubscriptionRequest.builder()
                .taskId(A2AValidationSupport.requireNotBlank(taskId, "taskId"))
                .build();
    }
}
