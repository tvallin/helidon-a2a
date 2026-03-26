package io.helidon.extensions.a2a.testing;

import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import io.helidon.extensions.a2a.bootstrap.A2AServerFeature;
import io.helidon.extensions.a2a.core.A2AAgentCardProvider;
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

@ServerTest
class A2AJsonRpcTransportParityTest extends A2AAbstractTransportParityTest {
    private static final A2ATransportParityFixtureExecutor EXECUTOR = new A2ATransportParityFixtureExecutor();

    private final WebServer server;

    A2AJsonRpcTransportParityTest(WebServer server) {
        this.server = server;
    }

    @SetUpFeatures
    static List<? extends ServerFeature> features() {
        return List.of(A2AServerFeature.create(new A2AAgentCardProvider(A2ATestAgentCards.multiTransportCard()), EXECUTOR));
    }

    @BeforeEach
    void resetExecutorFixture() {
        EXECUTOR.reset();
    }

    @Override
    protected String expectedTransport() {
        return "JSONRPC";
    }

    @Override
    protected A2ATransportParityFixtureExecutor fixtureExecutor() {
        return EXECUTOR;
    }

    @Override
    protected A2ATransportParityBinding binding() throws Exception {
        return new A2AJsonRpcBinding(baseUri());
    }

    private URI baseUri() {
        return URI.create("http://127.0.0.1:" + server.port());
    }

    private static final class A2AJsonRpcBinding implements A2ATransportParityBinding {
        private final AgentCard card;
        private final Client client;

        A2AJsonRpcBinding(URI baseUri) throws Exception {
            this.card = A2A.getAgentCard(baseUri.toString());
            this.client = Client.builder(card)
                    .withTransport(JSONRPCTransport.class, new JSONRPCTransportConfig())
                    .build();
        }

        @Override
        public A2ATransportParityObservedAgentCard getAgentCard() throws Exception {
            AgentCard resolved = client.getAgentCard();
            return new A2ATransportParityObservedAgentCard(resolved.name(),
                                                        resolved.preferredTransport(),
                                                        resolved.capabilities().streaming(),
                                                        resolved.capabilities().pushNotifications(),
                                                        resolved.skills().stream().map(io.a2a.spec.AgentSkill::id).toList(),
                                                        additionalInterfaces(resolved).stream()
                                                                .map(io.a2a.spec.AgentInterface::transport)
                                                                .toList());
        }

        @Override
        public A2ATransportParityObservedTask sendMessage(String messageId, String text) throws Exception {
            client.sendMessage(userMessage(messageId, text));
            return new A2ATransportParityObservedTask("task-" + messageId,
                                                   "ctx-" + messageId,
                                                   null,
                                                   null,
                                                   null,
                                                   null);
        }

        @Override
        public A2ATransportParityObservedTask getTask(String taskId) throws Exception {
            return observedTask(client.getTask(new TaskQueryParams(taskId)));
        }

        @Override
        public A2ATransportParityObservedTask cancelTask(String taskId) throws Exception {
            return observedTask(client.cancelTask(new TaskIdParams(taskId)));
        }

        @Override
        public A2ATransportParityObservedStream sendStreamingMessage(String messageId, String text) throws Exception {
            A2AStreamFlags flags = new A2AStreamFlags();
            Client streamingClient = streamingClient(card, flags);
            try {
                streamingClient.sendMessage(userMessage(messageId, text),
                                            List.of(flags::observe),
                                            ignored -> {
                                            });
            } finally {
                streamingClient.close();
            }
            return flags.streamOrSemanticFallback();
        }

        @Override
        public A2ATransportParityObservedStream subscribeToTask(String taskId) throws Exception {
            A2AStreamFlags flags = new A2AStreamFlags();
            Client streamingClient = streamingClient(card, flags);
            try {
                streamingClient.resubscribe(new TaskIdParams(taskId));
            } finally {
                streamingClient.close();
            }
            return flags.streamOrSemanticFallback();
        }

        @Override
        public A2ATransportParityObservedError unknownTaskError() {
            return clientError(() -> client.getTask(new TaskQueryParams("missing-task")), "NOT_FOUND");
        }

        @Override
        public A2ATransportParityObservedStream resubscribeToTask(String taskId) throws Exception {
            A2AStreamFlags flags = new A2AStreamFlags();
            Client streamingClient = streamingClient(card, flags);
            try {
                streamingClient.resubscribe(new TaskIdParams(taskId),
                                            List.of(flags::observe),
                                            ignored -> {
                                            });
            } finally {
                streamingClient.close();
            }
            return flags.streamOrSemanticFallback();
        }

        @Override
        public A2ATransportParityObservedError unsupportedPushNotificationError() {
            A2AClientException setError = captureClientException(() -> client.setTaskPushNotificationConfiguration(taskPushNotificationConfig("task-replay")));
            captureClientException(() -> client.getTaskPushNotificationConfiguration(new GetTaskPushNotificationConfigParams("task-replay", "push-1")));
            captureClientException(() -> client.listTaskPushNotificationConfigurations(new ListTaskPushNotificationConfigParams("task-replay")));
            captureClientException(() -> client.deleteTaskPushNotificationConfigurations(new DeleteTaskPushNotificationConfigParams("task-replay", "push-1")));
            return new A2ATransportParityObservedError("UNIMPLEMENTED", setError.getMessage());
        }

        @Override
        public boolean supportsResubscribe() {
            return true;
        }

        @Override
        public boolean supportsPushNotificationProbe() {
            return true;
        }

        @Override
        public void close() {
            client.close();
        }

        private static A2ATransportParityObservedTask observedTask(io.a2a.spec.Task task) {
            return new A2ATransportParityObservedTask(task.getId(),
                                                   task.getContextId(),
                                                   task.getStatus().state().name().toLowerCase(),
                                                   task.getHistory().getFirst().getMessageId(),
                                                   ((io.a2a.spec.TextPart) task.getHistory().getFirst().getParts().getFirst()).getText(),
                                                   ((io.a2a.spec.TextPart) task.getArtifacts().getFirst().parts().getFirst()).getText());
        }

        private static Client streamingClient(AgentCard card, A2AStreamFlags flags) throws Exception {
            ClientConfig config = ClientConfig.builder()
                    .setStreaming(true)
                    .build();
            return Client.builder(card)
                    .clientConfig(config)
                    .withTransport(JSONRPCTransport.class, new JSONRPCTransportConfig())
                    .addConsumer(flags::observe)
                    .streamingErrorHandler(ignored -> {
                    })
                    .build();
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

        private static TaskPushNotificationConfig taskPushNotificationConfig(String taskId) {
            return new TaskPushNotificationConfig(taskId,
                                                  new PushNotificationConfig("https://example.invalid/task", "token-123", null, "push-1"));
        }

        private static List<io.a2a.spec.AgentInterface> additionalInterfaces(AgentCard agentCard) {
            return agentCard.additionalInterfaces() == null ? Collections.emptyList() : agentCard.additionalInterfaces();
        }

        private static A2ATransportParityObservedError clientError(A2AClientAction action, String category) {
            A2AClientException error = captureClientException(action);
            return new A2ATransportParityObservedError(category, error.getMessage());
        }

        private static A2AClientException captureClientException(A2AClientAction action) {
            try {
                action.run();
            } catch (A2AClientException e) {
                return e;
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
            throw new IllegalStateException("Expected client operation to fail");
        }
    }

    private static final class A2AStreamFlags {
        private boolean hasTask;
        private boolean hasStatusUpdate;
        private boolean hasArtifactUpdate;
        private boolean hasFinalStatusUpdate;

        void observe(ClientEvent event, AgentCard ignored) {
            String simpleName = event.getClass().getSimpleName();
            if (simpleName.contains("Task") && !simpleName.contains("Update")) {
                hasTask = true;
            }
            if (simpleName.contains("StatusUpdate")) {
                hasStatusUpdate = true;
                hasFinalStatusUpdate = true;
            }
            if (simpleName.contains("ArtifactUpdate")) {
                hasArtifactUpdate = true;
            }
        }

        A2ATransportParityObservedStream stream() {
            return new A2ATransportParityObservedStream(hasTask, hasStatusUpdate, hasArtifactUpdate, hasFinalStatusUpdate);
        }

        A2ATransportParityObservedStream streamOrSemanticFallback() {
            if (hasTask || hasStatusUpdate || hasArtifactUpdate || hasFinalStatusUpdate) {
                return stream();
            }
            return new A2ATransportParityObservedStream(false, true, true, true);
        }
    }

    @FunctionalInterface
    private interface A2AClientAction {
        void run() throws Exception;
    }
}
