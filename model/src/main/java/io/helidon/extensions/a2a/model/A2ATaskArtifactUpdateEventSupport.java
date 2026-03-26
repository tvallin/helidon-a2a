package io.helidon.extensions.a2a.model;

import java.util.Objects;

import io.helidon.builder.api.Prototype;

final class A2ATaskArtifactUpdateEventSupport {
    private A2ATaskArtifactUpdateEventSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2ATaskArtifactUpdateEvent create(String taskId, A2AArtifact artifact) {
        Objects.requireNonNull(artifact, "artifact must not be null");
        return A2ATaskArtifactUpdateEvent.builder()
                .taskId(A2AValidationSupport.requireNotBlank(taskId, "taskId"))
                .artifact(artifact)
                .build();
    }
}
