package io.helidon.extensions.a2a.core;

import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.extensions.a2a.model.A2AArtifact;
import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2AStreamingEvent;
import io.helidon.extensions.a2a.model.A2ATask;
import io.helidon.extensions.a2a.model.A2ATaskListRequest;
import io.helidon.extensions.a2a.model.A2ATaskState;
import io.helidon.extensions.a2a.model.A2ATaskStatus;
import io.helidon.extensions.a2a.model.A2ATextPart;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class A2AProtocolServiceTest {
    @Test
    void shouldPaginateTaskLists() {
        A2AFixtureExecutor executor = new A2AFixtureExecutor();
        A2AProtocolService service = new A2AProtocolService(() -> agentCard(true), executor);

        A2ATaskListResult firstPage = service.listTasks(A2ATaskListRequest.create(1, null));
        A2ATaskListResult secondPage = service.listTasks(A2ATaskListRequest.create(1, "task-1"));
        A2ATaskListResult allTasks = service.listTasks(null);

        assertEquals(List.of("task-1"), firstPage.tasks().stream().map(A2ATask::taskId).toList());
        assertEquals("task-1", firstPage.nextCursor());
        assertEquals(List.of("task-2"), secondPage.tasks().stream().map(A2ATask::taskId).toList());
        assertNull(secondPage.nextCursor());
        assertEquals(List.of("task-1", "task-2"), allTasks.tasks().stream().map(A2ATask::taskId).toList());
    }

    @Test
    void shouldRejectUnknownCursor() {
        A2AFixtureExecutor executor = new A2AFixtureExecutor();
        A2AProtocolService service = new A2AProtocolService(() -> agentCard(true), executor);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                         () -> service.listTasks(A2ATaskListRequest.create(1, "missing-task")));

        assertEquals("Unknown cursor: missing-task", exception.getMessage());
    }

    @Test
    void shouldRequireStreamingCapabilityForStreamingOperations() {
        A2AFixtureExecutor executor = new A2AFixtureExecutor();
        A2AProtocolService service = new A2AProtocolService(() -> agentCard(false), executor);

        IllegalArgumentException streamException = assertThrows(IllegalArgumentException.class,
                                                               () -> service.sendStreamingMessage(userMessage("msg-1"),
                                                                                                 ignored -> {
                                                                                                 }));
        IllegalArgumentException subscribeException = assertThrows(IllegalArgumentException.class,
                                                                  () -> service.subscribeToTask("task-1",
                                                                                               ignored -> {
                                                                                               }));

        assertEquals("Method message/stream requires streaming capability", streamException.getMessage());
        assertEquals("Method tasks/subscribe requires streaming capability", subscribeException.getMessage());
    }

    @Test
    void shouldDelegateStreamingAndSubscriptionThroughExecutor() {
        A2AFixtureExecutor executor = new A2AFixtureExecutor();
        A2AProtocolService service = new A2AProtocolService(() -> agentCard(true), executor);
        List<A2AStreamingResult> received = new ArrayList<>();

        service.sendStreamingMessage(userMessage("msg-1"), received::add);
        A2ATaskResult task = service.subscribeToTask("task-1", received::add);
        A2ATaskResult replayedTask = service.resubscribeToTask("task-1", received::add);

        assertEquals(1, executor.streamingSubmitCalls);
        assertEquals(2, executor.subscribeCalls);
        assertSame(executor.getTask("task-1"), task.task());
        assertSame(task.task(), replayedTask.task());
    }

    @Test
    void shouldReturnTaskResultsForUnaryOperations() {
        A2AFixtureExecutor executor = new A2AFixtureExecutor();
        A2AProtocolService service = new A2AProtocolService(() -> agentCard(true), executor);

        A2ATaskResult getResult = service.getTask("task-1");
        A2ATaskResult sendResult = service.sendMessage(userMessage("msg-send"));
        A2ATaskResult cancelResult = service.cancelTask("task-1");

        assertEquals("task-1", getResult.task().taskId());
        assertEquals("task-send", sendResult.task().taskId());
        assertEquals("task-1", cancelResult.task().taskId());
    }

    private static A2AAgentCard agentCard(boolean streaming) {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("agent")
                .description("desc")
                .url(URI.create("http://127.0.0.1"))
                .capabilities(A2AAgentCapabilities.create(streaming, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("skill-1", "Skill", "Description")))
                .build();
    }

    private static A2AMessage userMessage(String messageId) {
        return A2AMessage.create(messageId, A2AMessageRole.USER, List.of(A2ATextPart.create("hello")), null, null);
    }

    private static A2ATask task(String taskId) {
        A2AMessage message = A2AMessage.create("msg-" + taskId,
                                      A2AMessageRole.USER,
                                      List.of(A2ATextPart.create("hello")),
                                      taskId,
                                      "ctx-" + taskId);
        return A2ATask.create(taskId,
                        "ctx-" + taskId,
                        A2ATaskStatus.create(A2ATaskState.COMPLETED, message, Instant.parse("2026-03-24T10:00:00Z")),
                        List.of(A2AArtifact.create("artifact-" + taskId,
                                             "response.txt",
                                             "text/plain",
                                             List.of(A2ATextPart.create("Echo: hello")))),
                        List.of(message));
    }

    private static final class A2AFixtureExecutor implements A2AExecutor {
        private final List<A2ATask> tasks = List.of(task("task-1"), task("task-2"));
        private int streamingSubmitCalls;
        private int subscribeCalls;

        @Override
        public A2ATask submit(A2AMessage message) {
            return task("task-" + message.messageId().substring(4));
        }

        @Override
        public void submitStreaming(A2AMessage message, Consumer<A2AStreamingEvent> consumer) {
            streamingSubmitCalls++;
        }

        @Override
        public A2ATask getTask(String taskId) {
            return tasks.stream()
                    .filter(task -> task.taskId().equals(taskId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Unknown taskId: " + taskId));
        }

        @Override
        public List<A2ATask> listTasks() {
            return tasks;
        }

        @Override
        public A2ATask cancelTask(String taskId) {
            return getTask(taskId);
        }

        @Override
        public void subscribe(String taskId, Consumer<A2AStreamingEvent> consumer) {
            subscribeCalls++;
        }
    }
}
