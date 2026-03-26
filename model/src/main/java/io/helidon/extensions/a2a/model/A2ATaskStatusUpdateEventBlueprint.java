package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

/**
 * Streaming task-status-update event.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2ATaskStatusUpdateEventSupport.class)
interface A2ATaskStatusUpdateEventBlueprint extends A2AStreamingEvent {
    /**
     * Identifier of the task that emitted the event.
     *
     * @return task identifier
     */
    @Override
    String taskId();

    /**
     * Status snapshot delivered by the event.
     *
     * @return task status
     */
    A2ATaskStatus status();
}
