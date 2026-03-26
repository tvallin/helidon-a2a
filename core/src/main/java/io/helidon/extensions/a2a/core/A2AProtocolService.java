package io.helidon.extensions.a2a.core;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMethod;
import io.helidon.extensions.a2a.model.A2ATask;
import io.helidon.extensions.a2a.model.A2ATaskListRequest;

public final class A2AProtocolService {
    private final A2AAgentCardSupplier agentCardSupplier;
    private final A2AExecutor executor;

    /**
     * Creates a protocol facade.
     *
     * @param agentCardSupplier agent-card supplier
     * @param executor operation executor
     */
    public A2AProtocolService(A2AAgentCardSupplier agentCardSupplier, A2AExecutor executor) {
        this.agentCardSupplier = Objects.requireNonNull(agentCardSupplier, "agentCardSupplier must not be null");
        this.executor = Objects.requireNonNull(executor, "executor must not be null");
    }

    /**
     * Sends a non-streaming message.
     *
     * @param message input message
     * @return resulting task wrapper
     */
    public A2ATaskResult sendMessage(A2AMessage message) {
        return new A2ATaskResult(executor.submit(message));
    }

    /**
     * Sends a streaming message.
     *
     * @param message input message
     * @param consumer consumer of streaming results
     */
    public void sendStreamingMessage(A2AMessage message, Consumer<A2AStreamingResult> consumer) {
        requireSupported(A2AMethod.SEND_STREAMING_MESSAGE);
        Objects.requireNonNull(consumer, "consumer must not be null");
        executor.submitStreaming(message, event -> consumer.accept(new A2AStreamingResult(event)));
    }

    /**
     * Retrieves a task by identifier.
     *
     * @param taskId task identifier
     * @return resulting task wrapper
     */
    public A2ATaskResult getTask(String taskId) {
        return new A2ATaskResult(executor.getTask(taskId));
    }

    /**
     * Lists tasks with cursor pagination.
     *
     * @param request task-list request, or {@code null} for defaults
     * @return paged task-list result
     */
    public A2ATaskListResult listTasks(A2ATaskListRequest request) {
        A2ATaskListRequest taskListRequest = request == null ? A2ATaskListRequest.create(null, null) : request;
        List<A2ATask> tasks = executor.listTasks();
        int limit = taskListRequest.limit() == null ? tasks.size() : taskListRequest.limit();
        String cursor = taskListRequest.cursor();

        int start = 0;
        if (cursor != null && !cursor.isBlank()) {
            start = indexAfter(tasks, cursor);
        }

        int end = Math.min(start + limit, tasks.size());
        List<A2ATask> page = List.copyOf(tasks.subList(start, end));
        String nextCursor = end < tasks.size() && !page.isEmpty() ? page.getLast().taskId() : null;
        return new A2ATaskListResult(page, nextCursor);
    }

    /**
     * Cancels a task.
     *
     * @param taskId task identifier
     * @return resulting task wrapper
     */
    public A2ATaskResult cancelTask(String taskId) {
        return new A2ATaskResult(executor.cancelTask(taskId));
    }

    /**
     * Subscribes to task events.
     *
     * @param taskId task identifier
     * @param consumer consumer of streaming results
     * @return current task wrapper
     */
    public A2ATaskResult subscribeToTask(String taskId, Consumer<A2AStreamingResult> consumer) {
        requireSupported(A2AMethod.SUBSCRIBE_TO_TASK);
        Objects.requireNonNull(consumer, "consumer must not be null");
        A2ATask task = executor.getTask(taskId);
        executor.subscribe(taskId, event -> consumer.accept(new A2AStreamingResult(event)));
        return new A2ATaskResult(task);
    }

    /**
     * Resubscribes to task events.
     *
     * @param taskId task identifier
     * @param consumer consumer of streaming results
     * @return current task wrapper
     */
    public A2ATaskResult resubscribeToTask(String taskId, Consumer<A2AStreamingResult> consumer) {
        return subscribeToTask(taskId, consumer);
    }

    /** Validates the provided value. */
    private void requireSupported(A2AMethod method) {
        A2ACapabilityValidator.requireSupported(agentCardSupplier.agentCard(), method);
    }

    /** Executes the operation. */
    private static int indexAfter(List<A2ATask> tasks, String cursor) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).taskId().equals(cursor)) {
                return i + 1;
            }
        }
        throw new IllegalArgumentException("Unknown cursor: " + cursor);
    }
}
