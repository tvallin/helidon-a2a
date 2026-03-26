package io.helidon.extensions.a2a.testing;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;

import io.helidon.extensions.a2a.core.A2AExecutor;
import io.helidon.extensions.a2a.model.A2AArtifact;
import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2AStreamingEvent;
import io.helidon.extensions.a2a.model.A2ATask;
import io.helidon.extensions.a2a.model.A2ATaskArtifactUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATaskCompletedEvent;
import io.helidon.extensions.a2a.model.A2ATaskState;
import io.helidon.extensions.a2a.model.A2ATaskStatus;
import io.helidon.extensions.a2a.model.A2ATaskStatusUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATextPart;

public final class A2ATransportParityFixtureExecutor implements A2AExecutor {
    private final Map<String, A2ATask> tasks = new LinkedHashMap<>();
    private final Map<String, List<A2AStreamingEvent>> histories = new LinkedHashMap<>();
    private CountDownLatch submitLatch;
    private CountDownLatch streamingSubmitLatch;
    private CountDownLatch subscribeLatch;
    private String lastSubmittedTaskId;
    private String lastStreamingTaskId;
    private String lastSubscribedTaskId;
    private int lastStreamingEventCount;
    private int lastSubscribedEventCount;

    /**
     * Resets the in-memory fixture state.
     */
    public void reset() {
        tasks.clear();
        histories.clear();
        submitLatch = null;
        streamingSubmitLatch = null;
        subscribeLatch = null;
        lastSubmittedTaskId = null;
        lastStreamingTaskId = null;
        lastSubscribedTaskId = null;
        lastStreamingEventCount = 0;
        lastSubscribedEventCount = 0;

        A2ATask listTaskOne = task("task-1", "ctx-1", A2ATaskState.COMPLETED, "hello");
        A2ATask listTaskTwo = task("task-2", "ctx-2", A2ATaskState.COMPLETED, "world");
        A2ATask openTask = task("task-open", "ctx-open", A2ATaskState.WORKING, "working");
        A2ATask liveTask = task("task-live", "ctx-live", A2ATaskState.WORKING, "live");
        A2ATask replayTask = task("task-replay", "ctx-replay", A2ATaskState.COMPLETED, "replay");

        putTask(listTaskOne, completedHistory(listTaskOne));
        putTask(listTaskTwo, completedHistory(listTaskTwo));
        putTask(openTask, List.of(A2ATaskStatusUpdateEvent.create(openTask.taskId(), openTask.status())));
        putTask(liveTask, liveHistory(liveTask));
        putTask(replayTask, completedHistory(replayTask));
    }

    /**
     * Prepares a latch for submit assertions.
     *
     * @return latch completed when submit is called
     */
    public CountDownLatch expectSubmit() {
        submitLatch = new CountDownLatch(1);
        return submitLatch;
    }

    /**
     * Prepares a latch for streaming submit assertions.
     *
     * @return latch completed when streaming submit is called
     */
    public CountDownLatch expectStreamingSubmit() {
        streamingSubmitLatch = new CountDownLatch(1);
        return streamingSubmitLatch;
    }

    /**
     * Prepares a latch for subscribe assertions.
     *
     * @return latch completed when subscribe is called
     */
    public CountDownLatch expectSubscribe() {
        subscribeLatch = new CountDownLatch(1);
        return subscribeLatch;
    }

    /**
     * Returns the last submitted task.
     *
     * @return last submitted task, or {@code null}
     */
    public A2ATask lastSubmittedTask() {
        return lastSubmittedTaskId == null ? null : tasks.get(lastSubmittedTaskId);
    }

    /**
     * Returns the last streamed task identifier.
     *
     * @return last streamed task identifier
     */
    public String lastStreamingTaskId() {
        return lastStreamingTaskId;
    }

    /**
     * Returns the last subscribed task identifier.
     *
     * @return last subscribed task identifier
     */
    public String lastSubscribedTaskId() {
        return lastSubscribedTaskId;
    }

    /**
     * Returns the number of streamed events observed during the last submit.
     *
     * @return streamed event count
     */
    public int lastStreamingEventCount() {
        return lastStreamingEventCount;
    }

    /**
     * Returns the number of subscribed events observed during the last subscription.
     *
     * @return subscribed event count
     */
    public int lastSubscribedEventCount() {
        return lastSubscribedEventCount;
    }

    @Override
    public A2ATask submit(A2AMessage message) {
        A2ATask task = completedTask(message);
        putTask(task, completedHistory(task));
        lastSubmittedTaskId = task.taskId();
        countDown(submitLatch);
        return task;
    }

    @Override
    public void submitStreaming(A2AMessage message, Consumer<A2AStreamingEvent> consumer) {
        A2ATask task = submit(message);
        lastStreamingTaskId = task.taskId();
        lastStreamingEventCount = 0;
        histories.get(task.taskId()).forEach(event -> {
            lastStreamingEventCount++;
            consumer.accept(event);
        });
        countDown(streamingSubmitLatch);
    }

    @Override
    public A2ATask getTask(String taskId) {
        A2ATask task = tasks.get(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Unknown taskId: " + taskId);
        }
        return task;
    }

    @Override
    public List<A2ATask> listTasks() {
        return List.copyOf(tasks.values());
    }

    @Override
    public A2ATask cancelTask(String taskId) {
        A2ATask existing = getTask(taskId);
        A2ATask canceled = A2ATask.create(existing.taskId(),
                                          existing.contextId(),
                                          status(A2ATaskState.CANCELED, existing.status().message()),
                                          existing.artifacts(),
                                          existing.history());
        putTask(canceled, appendHistory(taskId, A2ATaskStatusUpdateEvent.create(taskId, canceled.status())));
        return canceled;
    }

    @Override
    public void subscribe(String taskId, Consumer<A2AStreamingEvent> consumer) {
        List<A2AStreamingEvent> events = histories.get(taskId);
        if (events == null) {
            throw new IllegalArgumentException("Unknown taskId: " + taskId);
        }
        lastSubscribedTaskId = taskId;
        lastSubscribedEventCount = 0;
        events.forEach(event -> {
            lastSubscribedEventCount++;
            consumer.accept(event);
        });
        A2ATask existing = tasks.get(taskId);
        if (existing != null && existing.status().state() == A2ATaskState.WORKING) {
            putTask(completedVersion(existing), completedHistory(completedVersion(existing)));
        }
        countDown(subscribeLatch);
    }

    /** Executes the operation. */
    private void putTask(A2ATask task, List<A2AStreamingEvent> history) {
        tasks.put(task.taskId(), task);
        histories.put(task.taskId(), new ArrayList<>(history));
    }

    /** Executes the operation. */
    private List<A2AStreamingEvent> appendHistory(String taskId, A2AStreamingEvent event) {
        List<A2AStreamingEvent> updated = new ArrayList<>(histories.getOrDefault(taskId, List.of()));
        updated.add(event);
        return updated;
    }

    /** Executes the operation. */
    private static void countDown(CountDownLatch latch) {
        if (latch != null) {
            latch.countDown();
        }
    }

    /** Executes the operation. */
    private static A2ATask completedTask(A2AMessage message) {
        String taskId = "task-" + message.messageId();
        String contextId = "ctx-" + message.messageId();
        A2AMessage normalized = normalizedMessage(message, taskId, contextId);
        A2AMessage reply = message("reply-" + message.messageId(),
                                A2AMessageRole.AGENT,
                                "Echo: " + firstText(message),
                                taskId,
                                contextId);
        return A2ATask.create(taskId,
                              contextId,
                              status(A2ATaskState.COMPLETED, reply),
                              List.of(artifact("artifact-" + message.messageId(), "Echo: " + firstText(message))),
                              List.of(normalized, reply));
    }

    /** Executes the operation. */
    private static A2ATask task(String taskId, String contextId, A2ATaskState state, String text) {
        A2AMessage request = message("msg-" + taskId, A2AMessageRole.USER, text, taskId, contextId);
        A2AMessage reply = message("reply-" + taskId, A2AMessageRole.AGENT, "Echo: " + text, taskId, contextId);
        return A2ATask.create(taskId,
                              contextId,
                              status(state, state == A2ATaskState.COMPLETED ? reply : request),
                              List.of(artifact("artifact-" + taskId, "Echo: " + text)),
                              state == A2ATaskState.COMPLETED ? List.of(request, reply) : List.of(request));
    }

    /** Executes the operation. */
    private static List<A2AStreamingEvent> completedHistory(A2ATask task) {
        A2AMessage request = task.history().getFirst();
        List<A2AStreamingEvent> events = new ArrayList<>();
        events.add(A2ATaskStatusUpdateEvent.create(task.taskId(), status(A2ATaskState.SUBMITTED, request)));
        events.add(A2ATaskStatusUpdateEvent.create(task.taskId(), status(A2ATaskState.WORKING, request)));
        task.artifacts().forEach(artifact -> events.add(A2ATaskArtifactUpdateEvent.create(task.taskId(), artifact)));
        events.add(A2ATaskCompletedEvent.create(task.taskId(), task.status()));
        return events;
    }

    /** Executes the operation. */
    private static List<A2AStreamingEvent> liveHistory(A2ATask task) {
        A2AMessage request = task.history().getFirst();
        A2ATask completedTask = completedVersion(task);
        List<A2AStreamingEvent> events = new ArrayList<>();
        events.add(A2ATaskStatusUpdateEvent.create(task.taskId(), status(A2ATaskState.SUBMITTED, request)));
        events.add(A2ATaskStatusUpdateEvent.create(task.taskId(), task.status()));
        task.artifacts().forEach(artifact -> events.add(A2ATaskArtifactUpdateEvent.create(task.taskId(), artifact)));
        events.add(A2ATaskCompletedEvent.create(task.taskId(), completedTask.status()));
        return events;
    }

    /** Executes the operation. */
    private static A2ATask completedVersion(A2ATask task) {
        A2AMessage request = task.history().getFirst();
        String text = firstText(request);
        A2AMessage reply =
                message("reply-" + task.taskId(), A2AMessageRole.AGENT, "Echo: " + text, task.taskId(), task.contextId());
        return A2ATask.create(task.taskId(),
                              task.contextId(),
                              status(A2ATaskState.COMPLETED, reply),
                              task.artifacts(),
                              List.of(request, reply));
    }

    /** Executes the operation. */
    private static A2AMessage normalizedMessage(A2AMessage message, String taskId, String contextId) {
        return A2AMessage.create(message.messageId(), message.role(), message.parts(), taskId, contextId);
    }

    /** Executes the operation. */
    private static A2ATaskStatus status(A2ATaskState state, A2AMessage message) {
        return A2ATaskStatus.create(state, message, Instant.parse("2026-03-24T10:00:00Z"));
    }

    /** Executes the operation. */
    private static A2AMessage message(String messageId, A2AMessageRole role, String text, String taskId, String contextId) {
        return A2AMessage.create(messageId, role, List.of(A2ATextPart.create(text)), taskId, contextId);
    }

    /** Executes the operation. */
    private static A2AArtifact artifact(String artifactId, String text) {
        return A2AArtifact.create(artifactId, "response.txt", "text/plain", List.of(A2ATextPart.create(text)));
    }

    /** Executes the operation. */
    private static String firstText(A2AMessage message) {
        return ((A2ATextPart) message.parts().getFirst()).text();
    }
}
