package io.helidon.extensions.a2a.testing;

import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import io.helidon.extensions.a2a.bootstrap.A2AServerFeature;
import io.helidon.extensions.a2a.core.A2AAgentCardProvider;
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
import io.helidon.webserver.WebServer;
import io.helidon.webserver.spi.ServerFeature;
import io.helidon.webserver.testing.junit5.ServerTest;
import io.helidon.webserver.testing.junit5.SetUpFeatures;

import io.a2a.A2A;
import io.a2a.client.Client;
import io.a2a.client.ClientEvent;
import io.a2a.client.config.ClientConfig;
import io.a2a.client.transport.jsonrpc.JSONRPCTransport;
import io.a2a.client.transport.jsonrpc.JSONRPCTransportConfig;
import io.a2a.spec.A2AClientException;
import io.a2a.spec.AgentCard;
import io.a2a.spec.DeleteTaskPushNotificationConfigParams;
import io.a2a.spec.GetTaskPushNotificationConfigParams;
import io.a2a.spec.ListTaskPushNotificationConfigParams;
import io.a2a.spec.PushNotificationConfig;
import io.a2a.spec.TaskIdParams;
import io.a2a.spec.TaskPushNotificationConfig;
import io.a2a.spec.TaskQueryParams;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
@ServerTest
class A2AProtocolBindingInteropTest {
    private static final A2AFixtureExecutor EXECUTOR = new A2AFixtureExecutor();

    private final WebServer server;

    A2AProtocolBindingInteropTest(WebServer server) {
        this.server = server;
    }

    @SetUpFeatures
    static List<? extends ServerFeature> features() {
        return List.of(A2AServerFeature.create(new A2AAgentCardProvider(A2ATestAgentCards.basicCard()), EXECUTOR));
    }

    @BeforeEach
    void resetExecutor() {
        EXECUTOR.reset();
    }

    @Test
    void shouldSendMessageAndFetchTaskThroughOfficialJavaClient() throws Exception {
        CountDownLatch submitLatch = EXECUTOR.expectSubmit();
        Client client = client();
        try {
            client.sendMessage(userMessage("msg-send", "hello"));

            await(submitLatch);
            A2ATask task = EXECUTOR.lastSubmittedTask();
            io.a2a.spec.Task resolvedTask = client.getTask(new TaskQueryParams(task.taskId()));

            assertNotNull(task);
            assertEquals(A2ATaskState.COMPLETED, task.status().state());
            assertEquals(task.taskId(), resolvedTask.getId());
            assertEquals(task.contextId(), resolvedTask.getContextId());
            assertEquals(2, resolvedTask.getHistory().size());
            assertEquals("msg-send", resolvedTask.getHistory().getFirst().getMessageId());
            assertEquals("hello", ((io.a2a.spec.TextPart) resolvedTask.getHistory().getFirst().getParts().getFirst()).getText());
            assertEquals("Echo: hello", ((io.a2a.spec.TextPart) resolvedTask.getArtifacts().getFirst().parts().getFirst()).getText());
        } finally {
            client.close();
        }
    }

    @Test
    void shouldSendMessageWithPushConfigurationThroughOfficialJavaClient() throws Exception {
        CountDownLatch submitLatch = EXECUTOR.expectSubmit();
        Client client = client();
        try {
            client.sendMessage(userMessage("msg-push", "push"),
                               new PushNotificationConfig("https://example.invalid/a2a", "token-123", null, "push-1"),
                               Map.of("origin", "interop-test"));

            await(submitLatch);
            A2ATask task = EXECUTOR.lastSubmittedTask();

            assertNotNull(task);
            assertEquals(A2ATaskState.COMPLETED, task.status().state());
        } finally {
            client.close();
        }
    }

    @Test
    void shouldStreamMessageThroughOfficialJavaClient() throws Exception {
        CountDownLatch streamingLatch = EXECUTOR.expectStreamingSubmit();
        Client client = streamingClient();
        try {
            client.sendMessage(userMessage("msg-stream", "stream"),
                               List.of((event, card) -> {
                               }),
                               ignored -> {
                               });

            await(streamingLatch);
            assertNotNull(EXECUTOR.lastStreamingTaskId());
            assertTrue(EXECUTOR.lastStreamingEventCount() >= 4);
        } finally {
            client.close();
        }
    }

    @Test
    void shouldGetPreloadedTaskThroughOfficialJavaClient() throws Exception {
        Client client = client();
        try {
            io.a2a.spec.Task task = client.getTask(new TaskQueryParams("task-replay"));

            assertEquals("task-replay", task.getId());
            assertEquals("ctx-replay", task.getContextId());
            assertEquals(io.a2a.spec.TaskState.COMPLETED, task.getStatus().state());
            assertEquals(1, task.getArtifacts().size());
            assertEquals(2, task.getHistory().size());
            assertEquals("task-replay", task.getHistory().getFirst().getTaskId());
            assertEquals("ctx-replay", task.getHistory().getFirst().getContextId());
            assertEquals("replay", ((io.a2a.spec.TextPart) task.getHistory().getFirst().getParts().getFirst()).getText());
            assertEquals("artifact-replay", task.getArtifacts().getFirst().artifactId());
            assertEquals("Echo: replay", ((io.a2a.spec.TextPart) task.getArtifacts().getFirst().parts().getFirst()).getText());
        } finally {
            client.close();
        }
    }

    @Test
    void shouldCancelTaskThroughOfficialJavaClient() throws Exception {
        Client client = client();
        try {
            io.a2a.spec.Task task = client.cancelTask(new TaskIdParams("task-cancelable"));

            assertEquals("task-cancelable", task.getId());
            assertEquals(io.a2a.spec.TaskState.CANCELED, task.getStatus().state());
        } finally {
            client.close();
        }
    }

    @Test
    void shouldResubscribeThroughOfficialJavaClientDefaultConsumers() throws Exception {
        CountDownLatch subscribeLatch = EXECUTOR.expectSubscribe();
        Client client = streamingClient((event, card) -> {
        }, ignored -> {
        });
        try {
            client.resubscribe(new TaskIdParams("task-replay"));

            await(subscribeLatch);
            assertEquals("task-replay", EXECUTOR.lastSubscribedTaskId());
            assertTrue(EXECUTOR.lastSubscribedEventCount() >= 4);
        } finally {
            client.close();
        }
    }

    @Test
    void shouldResubscribeThroughOfficialJavaClientExplicitConsumers() throws Exception {
        CountDownLatch subscribeLatch = EXECUTOR.expectSubscribe();
        Client client = streamingClient();
        try {
            client.resubscribe(new TaskIdParams("task-replay"),
                               List.of((event, card) -> {
                               }),
                               ignored -> {
                               });

            await(subscribeLatch);
            assertEquals("task-replay", EXECUTOR.lastSubscribedTaskId());
            assertTrue(EXECUTOR.lastSubscribedEventCount() >= 4);
        } finally {
            client.close();
        }
    }

    @Test
    void shouldExerciseUnsupportedPushNotificationConfigurationOperations() throws Exception {
        Client client = client();
        try {
            A2AClientException setError = assertThrows(A2AClientException.class,
                                                       () -> client.setTaskPushNotificationConfiguration(taskPushNotificationConfig("task-replay")));
            A2AClientException getError = assertThrows(A2AClientException.class,
                                                       () -> client.getTaskPushNotificationConfiguration(new GetTaskPushNotificationConfigParams("task-replay",
                                                                                                                                                      "push-1")));
            A2AClientException listError = assertThrows(A2AClientException.class,
                                                        () -> client.listTaskPushNotificationConfigurations(new ListTaskPushNotificationConfigParams("task-replay")));
            A2AClientException deleteError = assertThrows(A2AClientException.class,
                                                          () -> client.deleteTaskPushNotificationConfigurations(new DeleteTaskPushNotificationConfigParams("task-replay",
                                                                                                                                                                 "push-1")));

            assertFalse(client.getAgentCard().capabilities().pushNotifications());
            assertNotNull(setError.getMessage());
            assertNotNull(getError.getMessage());
            assertNotNull(listError.getMessage());
            assertNotNull(deleteError.getMessage());
        } finally {
            client.close();
        }
    }

    private Client client() throws Exception {
        var card = A2A.getAgentCard(baseUri().toString());
        return Client.builder(card)
                .withTransport(JSONRPCTransport.class, new JSONRPCTransportConfig())
                .build();
    }

    private Client streamingClient() throws Exception {
        return streamingClient(null, null);
    }

    private Client streamingClient(BiConsumer<ClientEvent, AgentCard> consumer,
                                   Consumer<Throwable> errorHandler) throws Exception {
        var card = A2A.getAgentCard(baseUri().toString());
        ClientConfig config = ClientConfig.builder()
                .setStreaming(true)
                .build();
        var builder = Client.builder(card)
                .clientConfig(config)
                .withTransport(JSONRPCTransport.class, new JSONRPCTransportConfig());
        if (consumer != null) {
            builder.addConsumer(consumer);
        }
        if (errorHandler != null) {
            builder.streamingErrorHandler(errorHandler);
        }
        return builder.build();
    }

    private URI baseUri() {
        return URI.create("http://127.0.0.1:" + server.port());
    }

    private static TaskPushNotificationConfig taskPushNotificationConfig(String taskId) {
        return new TaskPushNotificationConfig(taskId,
                                              new PushNotificationConfig("https://example.invalid/task", "token-123", null, "push-1"));
    }

    private static void await(CountDownLatch latch) throws InterruptedException {
        assertTrue(latch.await(5, TimeUnit.SECONDS), "timed out waiting for server-side interaction");
    }

    private static io.a2a.spec.Message userMessage(String messageId, String text) {
        return new io.a2a.spec.Message(io.a2a.spec.Message.Role.USER,
                                       List.of(new io.a2a.spec.TextPart(text)),
                                       messageId,
                                       null,
                                       null,
                                       List.of(),
                                       Map.of(),
                                       List.of());
    }

    private static final class A2AFixtureExecutor implements A2AExecutor {
        private final Map<String, A2ATask> tasks = new LinkedHashMap<>();
        private final Map<String, List<A2AStreamingEvent>> histories = new LinkedHashMap<>();
        private int submitCount;
        private int streamingSubmitCount;
        private int subscribeCount;
        private String lastSubmittedTaskId;
        private String lastStreamingTaskId;
        private String lastSubscribedTaskId;
        private int lastStreamingEventCount;
        private int lastSubscribedEventCount;
        private CountDownLatch submitLatch;
        private CountDownLatch streamingSubmitLatch;
        private CountDownLatch subscribeLatch;

        void reset() {
            tasks.clear();
            histories.clear();
            submitCount = 0;
            streamingSubmitCount = 0;
            subscribeCount = 0;
            lastSubmittedTaskId = null;
            lastStreamingTaskId = null;
            lastSubscribedTaskId = null;
            lastStreamingEventCount = 0;
            lastSubscribedEventCount = 0;
            submitLatch = null;
            streamingSubmitLatch = null;
            subscribeLatch = null;

            A2AMessage replayMessage = message("msg-replay",
                                                                            A2AMessageRole.USER,
                                                                            "replay",
                                                                            "task-replay",
                                                                            "ctx-replay");
            A2AMessage replayReply = message("reply-replay",
                                                                          A2AMessageRole.AGENT,
                                                                          "Echo: replay",
                                                                          "task-replay",
                                                                          "ctx-replay");
            A2ATask replayTask = A2ATask.create("task-replay",
                                                                                                        "ctx-replay",
                                                                                                        status(A2ATaskState.COMPLETED,
                                                                                                               replayReply),
                                                                                                        List.of(artifact("artifact-replay",
                                                                                                                         "Echo: replay")),
                                                                                                        List.of(replayMessage,
                                                                                                                replayReply));
            tasks.put(replayTask.taskId(), replayTask);
            histories.put(replayTask.taskId(), completedHistory(replayTask, replayMessage));

            A2AMessage cancelMessage = message("msg-cancel",
                                                                            A2AMessageRole.USER,
                                                                            "cancel",
                                                                            "task-cancelable",
                                                                            "ctx-cancelable");
            A2ATask cancelableTask = A2ATask.create("task-cancelable",
                                                                                                            "ctx-cancelable",
                                                                                                            status(A2ATaskState.SUBMITTED,
                                                                                                                   cancelMessage),
                                                                                                            List.of(),
                                                                                                            List.of(cancelMessage));
            tasks.put(cancelableTask.taskId(), cancelableTask);
            histories.put(cancelableTask.taskId(),
                          new ArrayList<>(List.of(A2ATaskStatusUpdateEvent.create(cancelableTask.taskId(),
                                                                                                              cancelableTask.status()))));
        }

        CountDownLatch expectSubmit() {
            submitLatch = new CountDownLatch(1);
            return submitLatch;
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
            histories.put(task.taskId(), completedHistory(task, normalizedMessage(message, task.taskId(), task.contextId())));
            submitCount++;
            lastSubmittedTaskId = task.taskId();
            countDown(submitLatch);
            return task;
        }

        @Override
        public void submitStreaming(A2AMessage message,
                                    Consumer<A2AStreamingEvent> consumer) {
            streamingSubmitCount++;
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
                                                                                                      status(A2ATaskState.CANCELED,
                                                                                                             existing.status().message()),
                                                                                                      existing.artifacts(),
                                                                                                      existing.history());
            tasks.put(taskId, canceled);
            histories.computeIfAbsent(taskId, ignored -> new ArrayList<>())
                    .add(A2ATaskStatusUpdateEvent.create(taskId, canceled.status()));
            return canceled;
        }

        @Override
        public void subscribe(String taskId, Consumer<A2AStreamingEvent> consumer) {
            List<A2AStreamingEvent> events = histories.get(taskId);
            if (events == null) {
                throw new IllegalArgumentException("Unknown taskId: " + taskId);
            }
            subscribeCount++;
            lastSubscribedTaskId = taskId;
            lastSubscribedEventCount = 0;
            events.forEach(event -> {
                lastSubscribedEventCount++;
                consumer.accept(event);
            });
            countDown(subscribeLatch);
        }

        String lastStreamingTaskId() {
            return lastStreamingTaskId;
        }

        String lastSubscribedTaskId() {
            return lastSubscribedTaskId;
        }

        int lastStreamingEventCount() {
            return lastStreamingEventCount;
        }

        int lastSubscribedEventCount() {
            return lastSubscribedEventCount;
        }

        A2ATask lastSubmittedTask() {
            return lastSubmittedTaskId == null ? null : tasks.get(lastSubmittedTaskId);
        }

        private static void countDown(CountDownLatch latch) {
            if (latch != null) {
                latch.countDown();
            }
        }

        private A2ATask completedTask(A2AMessage message) {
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
                                                            List.of(artifact("artifact-" + message.messageId(),
                                                                             "Echo: " + firstText(message))),
                                                            List.of(normalized, reply));
        }

        private List<A2AStreamingEvent> completedHistory(A2ATask task,
                                                                                       A2AMessage requestMessage) {
            List<A2AStreamingEvent> events = new ArrayList<>();
            events.add(A2ATaskStatusUpdateEvent.create(task.taskId(),
                                                                                 status(A2ATaskState.SUBMITTED,
                                                                                        requestMessage)));
            events.add(A2ATaskStatusUpdateEvent.create(task.taskId(),
                                                                                 status(A2ATaskState.WORKING,
                                                                                        requestMessage)));
            task.artifacts().forEach(artifact -> events.add(A2ATaskArtifactUpdateEvent.create(task.taskId(),
                                                                                                                         artifact)));
            events.add(A2ATaskCompletedEvent.create(task.taskId(), task.status()));
            return events;
        }

        private A2AMessage normalizedMessage(A2AMessage message,
                                                                           String taskId,
                                                                           String contextId) {
            return A2AMessage.create(message.messageId(),
                                                               message.role(),
                                                               message.parts(),
                                                               taskId,
                                                               contextId);
        }

        private static A2ATaskStatus status(A2ATaskState state,
                                                                          A2AMessage message) {
            return A2ATaskStatus.create(state, message, Instant.parse("2026-03-24T10:00:00Z"));
        }

        private static A2AMessage message(String messageId,
                                                                       A2AMessageRole role,
                                                                       String text,
                                                                       String taskId,
                                                                       String contextId) {
            return A2AMessage.create(messageId,
                                                               role,
                                                               List.of(A2ATextPart.create(text)),
                                                               taskId,
                                                               contextId);
        }

        private static A2AArtifact artifact(String artifactId, String text) {
            return A2AArtifact.create(artifactId,
                                                                "response.txt",
                                                                "text/plain",
                                                                List.of(A2ATextPart.create(text)));
        }

        private static String firstText(A2AMessage message) {
            return ((A2ATextPart) message.parts().getFirst()).text();
        }
    }
}
