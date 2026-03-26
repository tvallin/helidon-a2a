package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

/**
 * Streaming task-completed event.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2ATaskCompletedEventSupport.class)
interface A2ATaskCompletedEventBlueprint extends A2AStreamingEvent {
    /**
     * Identifier of the completed task.
     *
     * @return task identifier
     */
    @Override
    String taskId();

    /**
     * Final status for the completed task.
     *
     * @return final task status
     */
    A2ATaskStatus status();
}
