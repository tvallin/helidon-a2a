package io.helidon.extensions.a2a.grpc;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import io.helidon.extensions.a2a.bootstrap.A2AServerFeature;
import io.helidon.extensions.a2a.core.A2AAgentCardProvider;
import io.helidon.extensions.a2a.testing.A2AAbstractTransportParityTest;
import io.helidon.extensions.a2a.testing.A2ATestAgentCards;
import io.helidon.extensions.a2a.testing.A2ATransportParityBinding;
import io.helidon.extensions.a2a.testing.A2ATransportParityFixtureExecutor;
import io.helidon.extensions.a2a.testing.A2ATransportParityObservedAgentCard;
import io.helidon.extensions.a2a.testing.A2ATransportParityObservedError;
import io.helidon.extensions.a2a.testing.A2ATransportParityObservedStream;
import io.helidon.extensions.a2a.testing.A2ATransportParityObservedTask;
import io.helidon.webserver.WebServer;
import io.helidon.webserver.spi.ServerFeature;
import io.helidon.webserver.testing.junit5.ServerTest;
import io.helidon.webserver.testing.junit5.SetUpFeatures;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.BeforeEach;

@ServerTest
class A2AGrpcTransportParityTest extends A2AAbstractTransportParityTest {
    private static final A2ATransportParityFixtureExecutor EXECUTOR = new A2ATransportParityFixtureExecutor();

    private final WebServer server;

    A2AGrpcTransportParityTest(WebServer server) {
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
        return "GRPC";
    }

    @Override
    protected A2ATransportParityFixtureExecutor fixtureExecutor() {
        return EXECUTOR;
    }

    @Override
    protected A2ATransportParityBinding binding() {
        return new A2AGrpcBinding(server.port());
    }

    private static final class A2AGrpcBinding implements A2ATransportParityBinding {
        private final ManagedChannel channel;
        private final A2AServiceGrpc.A2AServiceBlockingStub stub;

        A2AGrpcBinding(int port) {
            this.channel = ManagedChannelBuilder.forAddress("localhost", port)
                    .usePlaintext()
                    .build();
            this.stub = A2AServiceGrpc.newBlockingStub(channel);
        }

        @Override
        public A2ATransportParityObservedAgentCard getAgentCard() {
            AgentCard agentCard = stub.getAgentCard(GetAgentCardRequest.getDefaultInstance());
            return new A2ATransportParityObservedAgentCard(agentCard.getName(),
                                                           agentCard.getPreferredTransport(),
                                                           agentCard.getCapabilities().getStreaming(),
                                                           agentCard.getCapabilities().getPushNotifications(),
                                                           agentCard.getSkillsList().stream().map(AgentSkill::getId).toList(),
                                                           agentCard.getAdditionalInterfacesList().stream()
                                                                   .map(AgentInterface::getTransport)
                                                                   .toList());
        }

        @Override
        public A2ATransportParityObservedTask sendMessage(String messageId, String text) {
            return observedTask(stub.sendMessage(sendMessageRequest(messageId, text)).getTask());
        }

        @Override
        public A2ATransportParityObservedTask getTask(String taskId) {
            return observedTask(stub.getTask(GetTaskRequest.newBuilder().setName(taskId).build()));
        }

        @Override
        public A2ATransportParityObservedTask cancelTask(String taskId) {
            return observedTask(stub.cancelTask(CancelTaskRequest.newBuilder().setName(taskId).build()));
        }

        @Override
        public A2ATransportParityObservedStream sendStreamingMessage(String messageId, String text) {
            List<StreamResponse> responses = new ArrayList<>();
            stub.sendStreamingMessage(sendMessageRequest(messageId, text)).forEachRemaining(responses::add);
            return observedStream(responses);
        }

        @Override
        public A2ATransportParityObservedStream subscribeToTask(String taskId) {
            List<StreamResponse> responses = new ArrayList<>();
            stub.taskSubscription(TaskSubscriptionRequest.newBuilder().setName(taskId).build()).forEachRemaining(responses::add);
            return observedStream(responses);
        }

        @Override
        public A2ATransportParityObservedError unknownTaskError() {
            try {
                stub.getTask(GetTaskRequest.newBuilder().setName("missing-task").build());
            } catch (StatusRuntimeException e) {
                return new A2ATransportParityObservedError("NOT_FOUND", e.getStatus().getDescription());
            }
            throw new IllegalStateException("Expected getTask to fail");
        }

        @Override
        public A2ATransportParityObservedError invalidMessageError() {
            try {
                stub.sendMessage(SendMessageRequest.getDefaultInstance());
            } catch (StatusRuntimeException e) {
                return new A2ATransportParityObservedError("INVALID_ARGUMENT", e.getStatus().getDescription());
            }
            throw new IllegalStateException("Expected sendMessage to fail");
        }

        @Override
        public A2ATransportParityObservedError unsupportedPushNotificationError() {
            try {
                stub.createTaskPushNotificationConfig(CreateTaskPushNotificationConfigRequest.newBuilder()
                                                              .setParent("task-live")
                                                              .setConfigId("push-1")
                                                              .setConfig(TaskPushNotificationConfig.getDefaultInstance())
                                                              .build());
            } catch (StatusRuntimeException e) {
                return new A2ATransportParityObservedError("UNIMPLEMENTED", e.getStatus().getDescription());
            }
            throw new IllegalStateException("Expected createTaskPushNotificationConfig to fail");
        }

        @Override
        public boolean supportsInvalidMessageProbe() {
            return true;
        }

        @Override
        public boolean supportsPushNotificationProbe() {
            return true;
        }

        @Override
        public void close() throws InterruptedException {
            channel.shutdownNow();
            channel.awaitTermination(5, TimeUnit.SECONDS);
        }

        private static A2ATransportParityObservedTask observedTask(Task task) {
            return new A2ATransportParityObservedTask(task.getId(),
                                                      task.getContextId(),
                                                      normalizedState(task.getStatus().getState()),
                                                      task.getHistory(0).getMessageId(),
                                                      task.getHistory(0).getContent(0).getText(),
                                                      task.getArtifacts(0).getParts(0).getText());
        }

        private static A2ATransportParityObservedStream observedStream(List<StreamResponse> responses) {
            return new A2ATransportParityObservedStream(responses.stream().anyMatch(StreamResponse::hasTask),
                                                        responses.stream().anyMatch(StreamResponse::hasStatusUpdate),
                                                        responses.stream().anyMatch(StreamResponse::hasArtifactUpdate),
                                                        responses.stream()
                                                                .filter(StreamResponse::hasStatusUpdate)
                                                                .anyMatch(response -> response.getStatusUpdate().getFinal()));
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

        private static String normalizedState(TaskState state) {
            return switch (state) {
            case TASK_STATE_SUBMITTED -> "submitted";
            case TASK_STATE_WORKING -> "working";
            case TASK_STATE_INPUT_REQUIRED -> "input_required";
            case TASK_STATE_AUTH_REQUIRED -> "auth_required";
            case TASK_STATE_COMPLETED -> "completed";
            case TASK_STATE_CANCELLED -> "canceled";
            case TASK_STATE_FAILED -> "failed";
            case TASK_STATE_REJECTED -> "rejected";
            case UNRECOGNIZED, TASK_STATE_UNSPECIFIED -> throw new IllegalStateException("Unsupported task state: " + state);
            };
        }
    }
}
