package io.helidon.extensions.a2a.core;

import java.util.List;
import java.util.function.Consumer;

import io.helidon.extensions.a2a.model.A2AStreamingEvent;

/**
 * Publishes and stores task streaming events.
 */
public interface A2ATaskEventPublisher {
    /**
     * Publishes a streaming event.
     *
     * @param event event to publish
     */
    void publish(A2AStreamingEvent event);

    /**
     * Subscribes to task events.
     *
     * @param taskId task identifier
     * @param consumer consumer receiving events
     */
    void subscribe(String taskId, Consumer<A2AStreamingEvent> consumer);

    /**
     * Returns event history for a task.
     *
     * @param taskId task identifier
     * @return task event history
     */
    List<A2AStreamingEvent> history(String taskId);
}
