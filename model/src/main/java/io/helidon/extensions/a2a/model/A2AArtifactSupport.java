package io.helidon.extensions.a2a.model;

import java.util.List;

import io.helidon.builder.api.Prototype;

final class A2AArtifactSupport {
    private A2AArtifactSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2AArtifact create(String artifactId, String name, String mimeType, List<A2APart> parts) {
        return A2AArtifact.builder()
                .artifactId(A2AValidationSupport.requireNotBlank(artifactId, "artifactId"))
                .name(A2AValidationSupport.requireNotBlank(name, "name"))
                .mimeType(A2AValidationSupport.requireNotBlank(mimeType, "mimeType"))
                .addParts(A2AValidationSupport.copyOf(parts, "parts"))
                .build();
    }
}
