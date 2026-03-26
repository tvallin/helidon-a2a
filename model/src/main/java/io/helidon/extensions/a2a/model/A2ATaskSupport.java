package io.helidon.extensions.a2a.model;

import java.util.List;
import java.util.Objects;

import io.helidon.builder.api.Prototype;

final class A2ATaskSupport {
    private A2ATaskSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2ATask create(String taskId,
                          String contextId,
                          A2ATaskStatus status,
                          List<A2AArtifact> artifacts,
                          List<A2AMessage> history) {
        Objects.requireNonNull(status, "status must not be null");
        return A2ATask.builder()
                .taskId(A2AValidationSupport.requireNotBlank(taskId, "taskId"))
                .contextId(A2AValidationSupport.requireNotBlank(contextId, "contextId"))
                .status(status)
                .addArtifacts(A2AValidationSupport.copyOfAllowEmpty(artifacts, "artifacts"))
                .addHistory(A2AValidationSupport.copyOfAllowEmpty(history, "history"))
                .build();
    }
}
