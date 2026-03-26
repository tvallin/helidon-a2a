package io.helidon.extensions.a2a.examples.complex;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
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

final class WorkspaceAssistantExecutor implements A2AExecutor {
    private static final Instant FIXED_TIME = Instant.parse("2026-03-24T10:00:00Z");

    private final Map<String, A2ATask> tasks = new LinkedHashMap<>();
    private final Map<String, List<A2AStreamingEvent>> histories = new LinkedHashMap<>();
    /** Executes the operation. */
    private final AtomicInteger sequence = new AtomicInteger(1000);
    private CountDownLatch submitLatch;
    private CountDownLatch streamingSubmitLatch;
    private CountDownLatch subscribeLatch;
    private String lastStreamingTaskId;
    private String lastSubscribedTaskId;
    private int lastStreamingEventCount;
    private int lastSubscribedEventCount;

    WorkspaceAssistantExecutor() {
        reset();
    }

    @Override
    public synchronized A2ATask submit(A2AMessage message) {
        A2ATask task = createDynamicTask(message);
        tasks.put(task.taskId(), task);
        histories.put(task.taskId(), completedHistory(task, normalize(message, task.taskId(), task.contextId())));
        countDown(submitLatch);
        return task;
    }

    @Override
    public synchronized void submitStreaming(A2AMessage message, Consumer<A2AStreamingEvent> consumer) {
        A2ATask task = submit(message);
        lastStreamingTaskId = task.taskId();
        lastStreamingEventCount = 0;
        histories.get(task.taskId()).forEach(consumer);
        histories.get(task.taskId()).forEach(ignored -> lastStreamingEventCount++);
        countDown(streamingSubmitLatch);
    }

    @Override
    public synchronized A2ATask getTask(String taskId) {
        A2ATask task = tasks.get(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Unknown taskId: " + taskId);
        }
        return task;
    }

    @Override
    public synchronized List<A2ATask> listTasks() {
        return List.copyOf(tasks.values());
    }

    @Override
    public synchronized A2ATask cancelTask(String taskId) {
        A2ATask existing = getTask(taskId);
        if (existing.status().state() != A2ATaskState.SUBMITTED && existing.status().state() != A2ATaskState.WORKING) {
            throw new IllegalArgumentException("A2ATask is not cancelable: " + taskId);
        }

        A2ATask canceled = A2ATask.create(existing.taskId(),
                                 existing.contextId(),
                                 status(A2ATaskState.CANCELED, existing.status().message()),
                                 existing.artifacts(),
                                 existing.history());
        tasks.put(taskId, canceled);
        histories.computeIfAbsent(taskId, ignored -> new ArrayList<>())
                .add(A2ATaskStatusUpdateEvent.create(taskId, canceled.status()));
        return canceled;
    }

    @Override
    public synchronized void subscribe(String taskId, Consumer<A2AStreamingEvent> consumer) {
        List<A2AStreamingEvent> events = histories.get(taskId);
        if (events == null) {
            throw new IllegalArgumentException("Unknown taskId: " + taskId);
        }
        lastSubscribedTaskId = taskId;
        lastSubscribedEventCount = 0;
        events.forEach(consumer);
        events.forEach(ignored -> lastSubscribedEventCount++);
        countDown(subscribeLatch);
    }

    synchronized A2ATask latestTask() {
        return tasks.values().stream().reduce((first, second) -> second).orElse(null);
    }

    synchronized void reset() {
        tasks.clear();
        histories.clear();
        sequence.set(1000);
        submitLatch = null;
        streamingSubmitLatch = null;
        subscribeLatch = null;
        lastStreamingTaskId = null;
        lastSubscribedTaskId = null;
        lastStreamingEventCount = 0;
        lastSubscribedEventCount = 0;
        seedTasks();
    }

    synchronized CountDownLatch expectSubmit() {
        submitLatch = new CountDownLatch(1);
        return submitLatch;
    }

    synchronized CountDownLatch expectStreamingSubmit() {
        streamingSubmitLatch = new CountDownLatch(1);
        return streamingSubmitLatch;
    }

    synchronized CountDownLatch expectSubscribe() {
        subscribeLatch = new CountDownLatch(1);
        return subscribeLatch;
    }

    synchronized String lastStreamingTaskId() {
        return lastStreamingTaskId;
    }

    synchronized String lastSubscribedTaskId() {
        return lastSubscribedTaskId;
    }

    synchronized int lastStreamingEventCount() {
        return lastStreamingEventCount;
    }

    synchronized int lastSubscribedEventCount() {
        return lastSubscribedEventCount;
    }

    /** Executes the operation. */
    private void seedTasks() {
        A2AMessage reviewPrompt = message("msg-review-template",
                                       A2AMessageRole.USER,
                                       "review: Evaluate the release readiness checklist",
                                       "task-review-template",
                                       "ctx-review-template");
        A2AMessage reviewReply = message("reply-review-template",
                                      A2AMessageRole.AGENT,
                                      "Release review prepared with findings, approvals, and rollout notes.",
                                      "task-review-template",
                                      "ctx-review-template");
        A2ATask reviewTask = A2ATask.create("task-review-template",
                                   "ctx-review-template",
                                   status(A2ATaskState.COMPLETED, reviewReply),
                                   List.of(artifact("artifact-review-report", "review-report.md", "text/markdown",
                                                    "# Release review\n- Two blocking items\n- One rollout note")),
                                   List.of(reviewPrompt, reviewReply));
        tasks.put(reviewTask.taskId(), reviewTask);
        histories.put(reviewTask.taskId(), completedHistory(reviewTask, reviewPrompt));

        A2AMessage planningPrompt = message("msg-plan-backlog",
                                         A2AMessageRole.USER,
                                         "plan: Prepare the backlog for the next sprint",
                                         "task-plan-backlog",
                                         "ctx-plan-backlog");
        A2ATask planningTask = A2ATask.create("task-plan-backlog",
                                     "ctx-plan-backlog",
                                     status(A2ATaskState.SUBMITTED, planningPrompt),
                                     List.of(),
                                     List.of(planningPrompt));
        tasks.put(planningTask.taskId(), planningTask);
        histories.put(planningTask.taskId(),
                      new ArrayList<>(List.of(A2ATaskStatusUpdateEvent.create(planningTask.taskId(), planningTask.status()))));
    }

    /** Executes the operation. */
    private A2ATask createDynamicTask(A2AMessage message) {
        String taskId = "task-demo-" + sequence.incrementAndGet();
        String contextId = "ctx-demo-" + sequence.get();
        A2AMessage normalized = normalize(message, taskId, contextId);
        ResponsePayload payload = route(normalized, taskId, contextId);
        A2AMessage reply = message("reply-" + taskId, A2AMessageRole.AGENT, payload.replyText(), taskId, contextId);
        return A2ATask.create(taskId,
                        contextId,
                        status(A2ATaskState.COMPLETED, reply),
                        payload.artifacts(),
                        List.of(normalized, reply));
    }

    /** Executes the operation. */
    private ResponsePayload route(A2AMessage message, String taskId, String contextId) {
        String text = firstText(message);
        if (text.startsWith("plan:")) {
            String topic = text.substring("plan:".length()).trim();
            return new ResponsePayload("Roadmap prepared for " + topic + " with milestones, owners, and risk controls.",
                                       List.of(artifact("artifact-roadmap-" + sequence.get(),
                                                        "roadmap.md",
                                                        "text/markdown",
                                                        "# Roadmap\n1. Discover\n2. Build\n3. Validate"),
                                               artifact("artifact-checklist-" + sequence.get(),
                                                        "handoff.json",
                                                        "application/json",
                                                        "{\"owner\":\"platform\",\"risk\":\"medium\"}")));
        }
        if (text.startsWith("review:")) {
            String topic = text.substring("review:".length()).trim();
            return new ResponsePayload("Review completed for " + topic + " with prioritized findings and mitigations.",
                                       List.of(artifact("artifact-review-" + sequence.get(),
                                                        "review.md",
                                                        "text/markdown",
                                                        "# Findings\n- Missing regression test\n- Add rollback notes")));
        }
        if (text.startsWith("summarize:")) {
            String topic = text.substring("summarize:".length()).trim();
            return new ResponsePayload("Summary ready for " + topic + " with executive highlights and release notes.",
                                       List.of(artifact("artifact-summary-" + sequence.get(),
                                                        "summary.txt",
                                                        "text/plain",
                                                        "Executive summary for " + topic)));
        }
        return new ResponsePayload("General response prepared for " + text + '.',
                                   List.of(artifact("artifact-response-" + sequence.get(),
                                                    "response.txt",
                                                    "text/plain",
                                                    "General response for " + text)));
    }

    /** Executes the operation. */
    private static List<A2AStreamingEvent> completedHistory(A2ATask task, A2AMessage requestMessage) {
        List<A2AStreamingEvent> events = new ArrayList<>();
        events.add(A2ATaskStatusUpdateEvent.create(task.taskId(), status(A2ATaskState.SUBMITTED, requestMessage)));
        events.add(A2ATaskStatusUpdateEvent.create(task.taskId(), status(A2ATaskState.WORKING, requestMessage)));
        task.artifacts().forEach(artifact -> events.add(A2ATaskArtifactUpdateEvent.create(task.taskId(), artifact)));
        events.add(A2ATaskCompletedEvent.create(task.taskId(), task.status()));
        return events;
    }

    /** Executes the operation. */
    private static A2AMessage normalize(A2AMessage message, String taskId, String contextId) {
        return A2AMessage.create(message.messageId(), message.role(), message.parts(), taskId, contextId);
    }

    /** Executes the operation. */
    private static A2ATaskStatus status(A2ATaskState state, A2AMessage message) {
        return A2ATaskStatus.create(state, message, FIXED_TIME);
    }

    /** Executes the operation. */
    private static A2AMessage message(String messageId, A2AMessageRole role, String text, String taskId, String contextId) {
        return A2AMessage.create(messageId, role, List.of(A2ATextPart.create(text)), taskId, contextId);
    }

    /** Executes the operation. */
    private static A2AArtifact artifact(String artifactId, String name, String mimeType, String text) {
        return A2AArtifact.create(artifactId, name, mimeType, List.of(A2ATextPart.create(text)));
    }

    /** Executes the operation. */
    private static String firstText(A2AMessage message) {
        return ((A2ATextPart) message.parts().getFirst()).text();
    }

    /** Executes the operation. */
    private static void countDown(CountDownLatch latch) {
        if (latch != null) {
            latch.countDown();
        }
    }

    /** Executes the operation. */
    private record ResponsePayload(String replyText, List<A2AArtifact> artifacts) {
    }
}
