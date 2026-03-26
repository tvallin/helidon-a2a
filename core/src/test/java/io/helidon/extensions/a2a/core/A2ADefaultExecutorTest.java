package io.helidon.extensions.a2a.core;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import io.helidon.extensions.a2a.model.A2AArtifact;
import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2AMethod;
import io.helidon.extensions.a2a.model.A2AStreamingEvent;
import io.helidon.extensions.a2a.model.A2ATask;
import io.helidon.extensions.a2a.model.A2ATaskArtifactUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATaskCompletedEvent;
import io.helidon.extensions.a2a.model.A2ATaskState;
import io.helidon.extensions.a2a.model.A2ATaskStatus;
import io.helidon.extensions.a2a.model.A2ATaskStatusUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATextPart;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class A2ADefaultExecutorTest {
    @Test
    void shouldCompleteTaskAndPersistRuntimeState() {
        A2ATaskRepository taskRepository = new A2AInMemoryTaskRepository();
        A2AMessageIdRepository messageIdRepository = new A2AInMemoryMessageIdRepository();
        A2AInMemoryTaskEventPublisher eventPublisher = new A2AInMemoryTaskEventPublisher();
        AtomicInteger invocations = new AtomicInteger();
        A2ADefaultExecutor executor = new A2ADefaultExecutor(request -> {
            invocations.incrementAndGet();
            return new A2AAgentResult(agentReply(request.taskId(), request.contextId(), "Echo: hello"),
                                      List.of(artifact("artifact-1", "Echo: hello")));
        },
                                                              taskRepository,
                                                              messageIdRepository,
                                                              eventPublisher,
                                                              method -> {
                                                              },
                                                              fixedClock());

        A2ATask task = executor.submit(userMessage("msg-1", "hello"));

        assertEquals(1, invocations.get());
        assertEquals(A2ATaskState.COMPLETED, task.status().state());
        assertEquals(task, executor.getTask(task.taskId()));
        assertEquals(task, taskRepository.findById(task.taskId()).orElseThrow());
        assertEquals(task.taskId(), messageIdRepository.taskId("msg-1").orElseThrow());
        assertEquals(List.of(task), executor.listTasks());
        assertEquals(2, task.history().size());
        assertEquals("Echo: hello", ((A2ATextPart) task.history().get(1).parts().get(0)).text());
        assertEquals(1, task.artifacts().size());
        assertEquals(4, eventPublisher.history(task.taskId()).size());
    }

    @Test
    void shouldReplayStreamingEventsForIdempotentMessage() {
        A2ADefaultExecutor executor = new A2ADefaultExecutor(request -> new A2AAgentResult(agentReply(request.taskId(),
                                                                                                       request.contextId(),
                                                                                                       "Echo: hello"),
                                                                                           List.of(artifact("artifact-1",
                                                                                                            "Echo: hello"))),
                                                             new A2AInMemoryTaskRepository(),
                                                             new A2AInMemoryMessageIdRepository(),
                                                             new A2AInMemoryTaskEventPublisher(),
                                                             method -> {
                                                             },
                                                             fixedClock());
        A2AMessage message = userMessage("msg-1", "hello");
        List<A2AStreamingEvent> firstAttempt = new ArrayList<>();
        List<A2AStreamingEvent> replay = new ArrayList<>();

        executor.submitStreaming(message, firstAttempt::add);
        executor.submitStreaming(message, replay::add);

        assertEquals(4, firstAttempt.size());
        assertEquals(4, replay.size());
        assertInstanceOf(A2ATaskStatusUpdateEvent.class, replay.get(0));
        assertInstanceOf(A2ATaskStatusUpdateEvent.class, replay.get(1));
        assertInstanceOf(A2ATaskArtifactUpdateEvent.class, replay.get(2));
        assertInstanceOf(A2ATaskCompletedEvent.class, replay.get(3));
    }

    @Test
    void shouldSubscribeWithHistoryAndFutureEvents() {
        A2AInMemoryTaskEventPublisher eventPublisher = new A2AInMemoryTaskEventPublisher();
        A2ATaskRepository taskRepository = new A2AInMemoryTaskRepository();
        A2AMessageIdRepository messageIdRepository = new A2AInMemoryMessageIdRepository();
        A2ADefaultExecutor executor = new A2ADefaultExecutor(request -> new A2AAgentResult(agentReply(request.taskId(),
                                                                                                       request.contextId(),
                                                                                                       "Echo: hello"),
                                                                                           List.of(artifact("artifact-1",
                                                                                                            "Echo: hello"))),
                                                             taskRepository,
                                                             messageIdRepository,
                                                             eventPublisher,
                                                             method -> {
                                                             },
                                                             fixedClock());
        A2ATask firstTask = executor.submit(userMessage("msg-1", "hello"));
        List<A2AStreamingEvent> received = new ArrayList<>();

        executor.subscribe(firstTask.taskId(), received::add);
        executor.submit(userMessage("msg-2", "world"));

        assertEquals(4, received.size());
        assertEquals(firstTask.taskId(), received.getFirst().taskId());
    }

    @Test
    void shouldCancelStoredTask() {
        A2AInMemoryTaskRepository taskRepository = new A2AInMemoryTaskRepository();
        A2AInMemoryTaskEventPublisher eventPublisher = new A2AInMemoryTaskEventPublisher();
        A2ADefaultExecutor executor = new A2ADefaultExecutor(request -> {
            throw new AssertionError("agent should not be invoked");
        },
                                                             taskRepository,
                                                             new A2AInMemoryMessageIdRepository(),
                                                             eventPublisher,
                                                             method -> {
                                                             },
                                                             fixedClock());
        A2ATask submittedTask = A2ATask.create("task-1",
                                      "ctx-1",
                                      A2ATaskStatus.create(A2ATaskState.SUBMITTED, userMessage("msg-1", "hello"), fixedClock().instant()),
                                      List.of(),
                                      List.of(userMessage("msg-1", "hello")));
        taskRepository.save(submittedTask);

        A2ATask canceledTask = executor.cancelTask("task-1");

        assertEquals(A2ATaskState.CANCELED, canceledTask.status().state());
        assertEquals(canceledTask, taskRepository.findById("task-1").orElseThrow());
        assertEquals(1, eventPublisher.history("task-1").size());
        assertInstanceOf(A2ATaskStatusUpdateEvent.class, eventPublisher.history("task-1").getFirst());
    }

    @Test
    void shouldRejectInvalidCancellationTransition() {
        A2AInMemoryTaskRepository taskRepository = new A2AInMemoryTaskRepository();
        taskRepository.save(A2ATask.create("task-1",
                                     "ctx-1",
                                     A2ATaskStatus.create(A2ATaskState.COMPLETED, userMessage("msg-1", "hello"), fixedClock().instant()),
                                     List.of(),
                                     List.of(userMessage("msg-1", "hello"))));
        A2ADefaultExecutor executor = new A2ADefaultExecutor(request -> {
            throw new AssertionError("agent should not be invoked");
        },
                                                             taskRepository,
                                                             new A2AInMemoryMessageIdRepository(),
                                                             new A2AInMemoryTaskEventPublisher(),
                                                             method -> {
                                                             },
                                                             fixedClock());

        assertThrows(IllegalArgumentException.class, () -> executor.cancelTask("task-1"));
    }

    @Test
    void shouldAuthorizeEveryOperation() {
        List<A2AMethod> authorizedMethods = new ArrayList<>();
        A2ADefaultExecutor executor = new A2ADefaultExecutor(request -> new A2AAgentResult(agentReply(request.taskId(),
                                                                                                       request.contextId(),
                                                                                                       "Echo: hello"),
                                                                                           List.of()),
                                                             new A2AInMemoryTaskRepository(),
                                                             new A2AInMemoryMessageIdRepository(),
                                                             new A2AInMemoryTaskEventPublisher(),
                                                             authorizedMethods::add,
                                                             fixedClock());
        A2ATask task = executor.submit(userMessage("msg-1", "hello"));
        List<A2AStreamingEvent> streamingEvents = new ArrayList<>();

        executor.submitStreaming(userMessage("msg-2", "world"), streamingEvents::add);
        assertTrue(streamingEvents.size() >= 3);
        assertSame(task, executor.getTask(task.taskId()));
        executor.listTasks();
        executor.subscribe(task.taskId(), ignored -> {
        });

        A2AInMemoryTaskRepository taskRepository = new A2AInMemoryTaskRepository();
        taskRepository.save(A2ATask.create("task-3",
                                     "ctx-3",
                                     A2ATaskStatus.create(A2ATaskState.SUBMITTED, userMessage("msg-3", "cancel"), fixedClock().instant()),
                                     List.of(),
                                     List.of(userMessage("msg-3", "cancel"))));
        A2ADefaultExecutor cancelingExecutor = new A2ADefaultExecutor(request -> {
            throw new AssertionError("agent should not be invoked");
        },
                                                                      taskRepository,
                                                                      new A2AInMemoryMessageIdRepository(),
                                                                      new A2AInMemoryTaskEventPublisher(),
                                                                      authorizedMethods::add,
                                                                      fixedClock());
        cancelingExecutor.cancelTask("task-3");

        assertEquals(List.of(A2AMethod.SEND_MESSAGE,
                             A2AMethod.SEND_STREAMING_MESSAGE,
                             A2AMethod.GET_TASK,
                             A2AMethod.LIST_TASKS,
                             A2AMethod.SUBSCRIBE_TO_TASK,
                             A2AMethod.CANCEL_TASK,
                             A2AMethod.GET_TASK),
                     authorizedMethods);
    }

    private static Clock fixedClock() {
        return Clock.fixed(Instant.parse("2026-03-24T10:00:00Z"), ZoneOffset.UTC);
    }

    private static A2AMessage userMessage(String messageId, String text) {
        return A2AMessage.create(messageId, A2AMessageRole.USER, List.of(A2ATextPart.create(text)), null, null);
    }

    private static A2AMessage agentReply(String taskId, String contextId, String text) {
        return A2AMessage.create("reply-" + taskId,
                           A2AMessageRole.AGENT,
                           List.of(A2ATextPart.create(text)),
                           taskId,
                           contextId);
    }

    private static A2AArtifact artifact(String artifactId, String text) {
        return A2AArtifact.create(artifactId, "response.txt", "text/plain", List.of(A2ATextPart.create(text)));
    }
}
