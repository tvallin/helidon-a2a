package io.helidon.extensions.a2a.core;

import java.util.List;
import java.util.function.Consumer;

import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AStreamingEvent;
import io.helidon.extensions.a2a.model.A2ATask;

/**
 * Executes protocol operations against an agent implementation.
 */
public interface A2AExecutor {
    /**
     * Submits a message for non-streaming processing.
     *
     * @param message input message
     * @return resulting task snapshot
     */
    A2ATask submit(A2AMessage message);

    /**
     * Submits a message for streaming processing.
     *
     * @param message input message
     * @param consumer consumer of streaming events
     */
    void submitStreaming(A2AMessage message, Consumer<A2AStreamingEvent> consumer);

    /**
     * Looks up a task.
     *
     * @param taskId task identifier
     * @return task snapshot
     */
    A2ATask getTask(String taskId);

    /**
     * Lists known tasks.
     *
     * @return task snapshots
     */
    List<A2ATask> listTasks();

    /**
     * Cancels a task.
     *
     * @param taskId task identifier
     * @return canceled task snapshot
     */
    A2ATask cancelTask(String taskId);

    /**
     * Subscribes to task events.
     *
     * @param taskId task identifier
     * @param consumer consumer of streaming events
     */
    void subscribe(String taskId, Consumer<A2AStreamingEvent> consumer);
}
