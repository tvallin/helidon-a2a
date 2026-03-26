package io.helidon.extensions.a2a.model;

/**
 * Marker for streaming events emitted for a task.
 */
public interface A2AStreamingEvent {
    /**
     * Task identifier associated with the event.
     *
     * @return task identifier
     */
    String taskId();
}
