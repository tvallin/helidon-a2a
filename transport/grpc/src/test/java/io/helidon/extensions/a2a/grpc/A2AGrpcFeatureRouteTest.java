package io.helidon.extensions.a2a.grpc;

import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import io.helidon.extensions.a2a.bootstrap.A2AServerFeature;
import io.helidon.extensions.a2a.core.A2AAgentCardProvider;
import io.helidon.extensions.a2a.core.A2AExecutor;
import io.helidon.extensions.a2a.model.A2AArtifact;
import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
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
import io.helidon.webserver.WebServer;
import io.helidon.webserver.spi.ServerFeature;
import io.helidon.webserver.testing.junit5.ServerTest;
import io.helidon.webserver.testing.junit5.SetUpFeatures;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ServerTest
class A2AGrpcFeatureRouteTest {
    private static final A2AFixtureExecutor EXECUTOR = new A2AFixtureExecutor();

    private final WebServer server;
    private ManagedChannel channel;
    private A2AServiceGrpc.A2AServiceBlockingStub stub;

    A2AGrpcFeatureRouteTest(WebServer server) {
        this.server = server;
    }

    @BeforeEach
    void openChannel() {
        this.channel = ManagedChannelBuilder.forAddress("localhost", server.port())
                .usePlaintext()
                .build();
        this.stub = A2AServiceGrpc.newBlockingStub(channel);
    }

    @SetUpFeatures
    static List<? extends ServerFeature> features() {
        return List.of(A2AServerFeature.create(new A2AAgentCardProvider(testAgentCard()), EXECUTOR));
    }

    @BeforeEach
    void reset() {
        EXECUTOR.reset();
    }

    @AfterEach
    void closeChannel() throws InterruptedException {
        if (channel != null) {
            channel.shutdownNow();
            channel.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    @Test
    void shouldGetAgentCardOverGrpc() {
        AgentCard agentCard = stub.getAgentCard(GetAgentCardRequest.getDefaultInstance());

        assertEquals("grpc-agent", agentCard.getName());
        assertEquals("GRPC", agentCard.getPreferredTransport());
        assertTrue(agentCard.getCapabilities().getStreaming());
        assertEquals(1, agentCard.getSkillsCount());
    }

    @Test
    void shouldSendAndGetTaskOverGrpc() {
        Task sendTask = stub.sendMessage(sendMessageRequest("msg-send", "hello")).getTask();
        Task resolvedTask = stub.getTask(GetTaskRequest.newBuilder().setName(sendTask.getId()).build());

        assertEquals("task-send", sendTask.getId());
        assertEquals("ctx-send", sendTask.getContextId());
        assertEquals(TaskState.TASK_STATE_COMPLETED, resolvedTask.getStatus().getState());
        assertEquals("msg-task-send", resolvedTask.getHistory(0).getMessageId());
        assertEquals("hello", resolvedTask.getHistory(0).getContent(0).getText());
        assertEquals("Echo: hello", resolvedTask.getArtifacts(0).getParts(0).getText());
    }

    @Test
    void shouldCancelTaskOverGrpc() {
        Task canceledTask = stub.cancelTask(CancelTaskRequest.newBuilder().setName("task-open").build());

        assertEquals("task-open", canceledTask.getId());
        assertEquals(TaskState.TASK_STATE_CANCELLED, canceledTask.getStatus().getState());
    }

    @Test
    void shouldStreamMessageOverGrpc() throws InterruptedException {
        CountDownLatch streamingLatch = EXECUTOR.expectStreamingSubmit();
        List<StreamResponse> responses = new ArrayList<>();
        stub.sendStreamingMessage(sendMessageRequest("msg-stream", "stream")).forEachRemaining(responses::add);

        await(streamingLatch);
        assertTrue(responses.getFirst().hasTask());
        assertTrue(responses.stream().anyMatch(StreamResponse::hasStatusUpdate));
        assertTrue(responses.stream().anyMatch(StreamResponse::hasArtifactUpdate));
        assertTrue(responses.stream()
                           .filter(StreamResponse::hasStatusUpdate)
                           .anyMatch(response -> response.getStatusUpdate().getFinal()));
    }

    @Test
    void shouldSubscribeOverGrpc() throws InterruptedException {
        CountDownLatch subscribeLatch = EXECUTOR.expectSubscribe();
        List<StreamResponse> responses = new ArrayList<>();
        stub.taskSubscription(TaskSubscriptionRequest.newBuilder().setName("task-live").build())
                .forEachRemaining(responses::add);

        await(subscribeLatch);
        assertTrue(responses.getFirst().hasTask());
        assertTrue(responses.stream().anyMatch(StreamResponse::hasStatusUpdate));
        assertTrue(responses.stream().anyMatch(StreamResponse::hasArtifactUpdate));
    }

    @Test
    void shouldRejectUnsupportedPushNotificationConfigurationOperations() {
        StatusRuntimeException exception = org.junit.jupiter.api.Assertions.assertThrows(StatusRuntimeException.class,
                                                                                         () -> stub.createTaskPushNotificationConfig(
                                                                                                 CreateTaskPushNotificationConfigRequest.newBuilder()
                                                                                                         .setParent("task-live")
                                                                                                         .setConfigId("push-1")
                                                                                                         .setConfig(TaskPushNotificationConfig.getDefaultInstance())
                                                                                                         .build()));

        assertEquals(Status.Code.UNIMPLEMENTED, exception.getStatus().getCode());
    }

    private static SendMessageRequest sendMessageRequest(String messageId, String text) {
        return SendMessageRequest.newBuilder()
                .setRequest(Message.newBuilder()
                                    .setMessageId(messageId)
                                    .setRole(Role.ROLE_USER)
                                    .addContent(Part.newBuilder().setText(text).build())
                                    .build())
                .setConfiguration(SendMessageConfiguration.getDefaultInstance())
                .build();
    }

    private static void await(CountDownLatch latch) throws InterruptedException {
        assertTrue(latch.await(5, TimeUnit.SECONDS), "timed out waiting for server-side interaction");
    }

    private static A2AAgentCard testAgentCard() {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("grpc-agent")
                .description("gRPC phase 5 agent card used by tests.")
                .url(URI.create("http://127.0.0.1"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("grpc-agent",
                                                        "gRPC Agent",
                                                        "A simple agent card used for gRPC transport testing.")))
                .build();
    }

    private static final class A2AFixtureExecutor implements A2AExecutor {
        private final Map<String, A2ATask> tasks = new LinkedHashMap<>();
        private final Map<String, List<A2AStreamingEvent>> histories = new LinkedHashMap<>();
        private CountDownLatch streamingSubmitLatch;
        private CountDownLatch subscribeLatch;

        void reset() {
            tasks.clear();
            histories.clear();
            streamingSubmitLatch = null;
            subscribeLatch = null;

            A2ATask openTask = task("task-open", "ctx-open", A2ATaskState.WORKING, "working");
            A2ATask liveTask = task("task-live", "ctx-live", A2ATaskState.COMPLETED, "live");
            tasks.put(openTask.taskId(), openTask);
            tasks.put(liveTask.taskId(), liveTask);
            histories.put(openTask.taskId(), new ArrayList<>(List.of(A2ATaskStatusUpdateEvent.create(openTask.taskId(), openTask.status()))));
            histories.put(liveTask.taskId(), completedHistory(liveTask));
        }

        CountDownLatch expectStreamingSubmit() {
            streamingSubmitLatch = new CountDownLatch(1);
            return streamingSubmitLatch;
        }

        CountDownLatch expectSubscribe() {
            subscribeLatch = new CountDownLatch(1);
            return subscribeLatch;
        }

        @Override
        public A2ATask submit(A2AMessage message) {
            A2ATask task = completedTask(message);
            tasks.put(task.taskId(), task);
            histories.put(task.taskId(), completedHistory(task));
            return task;
        }

        @Override
        public void submitStreaming(A2AMessage message, Consumer<A2AStreamingEvent> consumer) {
            A2ATask task = submit(message);
            histories.get(task.taskId()).forEach(consumer);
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
                                           A2ATaskStatus.create(A2ATaskState.CANCELED,
                                                             existing.status().message(),
                                                             Instant.parse("2026-03-24T10:00:00Z")),
                                           existing.artifacts(),
                                           existing.history());
            tasks.put(taskId, canceled);
            histories.computeIfAbsent(taskId, ignored -> new ArrayList<>())
                    .add(A2ATaskStatusUpdateEvent.create(taskId, canceled.status()));
            return canceled;
        }

        @Override
        public void subscribe(String taskId, Consumer<A2AStreamingEvent> consumer) {
            histories.computeIfAbsent(taskId, ignored -> new ArrayList<>()).forEach(consumer);
            countDown(subscribeLatch);
        }

        private static void countDown(CountDownLatch latch) {
            if (latch != null) {
                latch.countDown();
            }
        }

        private static A2ATask completedTask(A2AMessage message) {
            String suffix = message.messageId().substring(4);
            return task("task-" + suffix, "ctx-" + suffix, A2ATaskState.COMPLETED, ((A2ATextPart) message.parts().getFirst()).text());
        }

        private static A2ATask task(String taskId, String contextId, A2ATaskState state, String text) {
            A2AMessage request = A2AMessage.create("msg-" + taskId,
                                                A2AMessageRole.USER,
                                                List.of(A2ATextPart.create(text)),
                                                taskId,
                                                contextId);
            A2AMessage response = A2AMessage.create("resp-" + taskId,
                                                 A2AMessageRole.AGENT,
                                                 List.of(A2ATextPart.create("Echo: " + text)),
                                                 taskId,
                                                 contextId);
            A2AArtifact artifact = A2AArtifact.create("artifact-" + taskId,
                                                   "response.txt",
                                                   "text/plain",
                                                   List.of(A2ATextPart.create("Echo: " + text)));
            A2ATaskStatus status = A2ATaskStatus.create(state, response, Instant.parse("2026-03-24T10:00:00Z"));
            return A2ATask.create(taskId, contextId, status, List.of(artifact), List.of(request, response));
        }

        private static List<A2AStreamingEvent> completedHistory(A2ATask task) {
            List<A2AStreamingEvent> events = new ArrayList<>();
            events.add(A2ATaskStatusUpdateEvent.create(task.taskId(),
                                                    A2ATaskStatus.create(A2ATaskState.SUBMITTED,
                                                                      task.history().getFirst(),
                                                                      Instant.parse("2026-03-24T10:00:00Z"))));
            events.add(A2ATaskStatusUpdateEvent.create(task.taskId(),
                                                    A2ATaskStatus.create(A2ATaskState.WORKING,
                                                                      task.history().getFirst(),
                                                                      Instant.parse("2026-03-24T10:00:01Z"))));
            task.artifacts().forEach(artifact -> events.add(A2ATaskArtifactUpdateEvent.create(task.taskId(), artifact)));
            events.add(A2ATaskCompletedEvent.create(task.taskId(), task.status()));
            return events;
        }
    }
}
