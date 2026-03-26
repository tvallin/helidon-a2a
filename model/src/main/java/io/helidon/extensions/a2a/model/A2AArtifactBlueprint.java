package io.helidon.extensions.a2a.model;

import java.util.List;

import io.helidon.builder.api.Option;
import io.helidon.builder.api.Prototype;

/**
 * Artifact emitted by a task.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2AArtifactSupport.class)
interface A2AArtifactBlueprint {
    /**
     * Stable artifact identifier.
     *
     * @return artifact identifier
     */
    String artifactId();

    /**
     * Human-readable artifact name.
     *
     * @return artifact name
     */
    String name();

    /**
     * MIME type describing the artifact payload.
     *
     * @return artifact MIME type
     */
    String mimeType();

    /**
     * Ordered parts composing the artifact payload.
     *
     * @return artifact parts
     */
    @Option.Singular
    List<A2APart> parts();
}
