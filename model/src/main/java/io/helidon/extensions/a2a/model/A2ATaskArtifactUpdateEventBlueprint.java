package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

/**
 * Streaming artifact-update event.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2ATaskArtifactUpdateEventSupport.class)
interface A2ATaskArtifactUpdateEventBlueprint extends A2AStreamingEvent {
    /**
     * Identifier of the task that emitted the event.
     *
     * @return task identifier
     */
    @Override
    String taskId();

    /**
     * Artifact delivered by the event.
     *
     * @return emitted artifact
     */
    A2AArtifact artifact();
}
