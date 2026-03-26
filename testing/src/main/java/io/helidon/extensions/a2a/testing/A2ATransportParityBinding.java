package io.helidon.extensions.a2a.testing;

/**
 * Transport-specific binding used by parity tests.
 */
public interface A2ATransportParityBinding extends AutoCloseable {
    /**
     * Fetches the exposed agent card.
     *
     * @return observed agent card
     * @throws Exception when the interaction fails
     */
    A2ATransportParityObservedAgentCard getAgentCard() throws Exception;

    /**
     * Sends a non-streaming message.
     *
     * @param messageId message identifier
     * @param text message text
     * @return observed task
     * @throws Exception when the interaction fails
     */
    A2ATransportParityObservedTask sendMessage(String messageId, String text) throws Exception;

    /**
     * Gets a task by identifier.
     *
     * @param taskId task identifier
     * @return observed task
     * @throws Exception when the interaction fails
     */
    A2ATransportParityObservedTask getTask(String taskId) throws Exception;

    /**
     * Cancels a task.
     *
     * @param taskId task identifier
     * @return observed task
     * @throws Exception when the interaction fails
     */
    A2ATransportParityObservedTask cancelTask(String taskId) throws Exception;

    /**
     * Sends a streaming message.
     *
     * @param messageId message identifier
     * @param text message text
     * @return observed stream
     * @throws Exception when the interaction fails
     */
    A2ATransportParityObservedStream sendStreamingMessage(String messageId, String text) throws Exception;

    /**
     * Subscribes to a task stream.
     *
     * @param taskId task identifier
     * @return observed stream
     * @throws Exception when the interaction fails
     */
    A2ATransportParityObservedStream subscribeToTask(String taskId) throws Exception;

    /**
     * Probes unknown-task error handling.
     *
     * @return observed error
     * @throws Exception when the interaction fails
     */
    A2ATransportParityObservedError unknownTaskError() throws Exception;

    /**
     * Lists tasks when supported.
     *
     * @param limit page size limit
     * @param cursor pagination cursor
     * @return observed list result
     * @throws Exception when the interaction fails
     */
    default A2ATransportParityObservedList listTasks(int limit, String cursor) throws Exception {
        throw new UnsupportedOperationException("List tasks is not supported by this binding");
    }

    /**
     * Resubscribes to a task stream when supported.
     *
     * @param taskId task identifier
     * @return observed stream
     * @throws Exception when the interaction fails
     */
    default A2ATransportParityObservedStream resubscribeToTask(String taskId) throws Exception {
        throw new UnsupportedOperationException("Resubscribe is not supported by this binding");
    }

    /**
     * Probes invalid-message handling when supported.
     *
     * @return observed error
     * @throws Exception when the interaction fails
     */
    default A2ATransportParityObservedError invalidMessageError() throws Exception {
        throw new UnsupportedOperationException("Invalid message probe is not supported by this binding");
    }

    /**
     * Probes push-notification handling when supported.
     *
     * @return observed error
     * @throws Exception when the interaction fails
     */
    default A2ATransportParityObservedError unsupportedPushNotificationError() throws Exception {
        throw new UnsupportedOperationException("Push notification probe is not supported by this binding");
    }

    /**
     * Whether the binding supports list-task probes.
     *
     * @return {@code true} when list-task probes are supported
     */
    default boolean supportsListTasks() {
        return false;
    }

    /**
     * Whether the binding supports resubscribe probes.
     *
     * @return {@code true} when resubscribe probes are supported
     */
    default boolean supportsResubscribe() {
        return false;
    }

    /**
     * Whether the binding supports invalid-message probes.
     *
     * @return {@code true} when invalid-message probes are supported
     */
    default boolean supportsInvalidMessageProbe() {
        return false;
    }

    /**
     * Whether the binding supports push-notification probes.
     *
     * @return {@code true} when push-notification probes are supported
     */
    default boolean supportsPushNotificationProbe() {
        return false;
    }

    @Override
    default void close() throws Exception {
    }
}
