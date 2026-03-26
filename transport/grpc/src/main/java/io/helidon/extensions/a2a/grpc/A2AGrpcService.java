package io.helidon.extensions.a2a.grpc;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import io.helidon.extensions.a2a.core.A2AAgentCardSupplier;
import io.helidon.extensions.a2a.core.A2AProtocolService;
import io.helidon.extensions.a2a.model.A2AAgentInterface;
import io.helidon.extensions.a2a.model.A2ATaskState;
import io.helidon.extensions.a2a.model.A2ATransport;

import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

final class A2AGrpcService extends A2AServiceGrpc.A2AServiceImplBase {
    private final A2AAgentCardSupplier agentCardSupplier;
    private final A2AProtocolService protocolService;

    /** Creates a new instance. */
    A2AGrpcService(A2AAgentCardSupplier agentCardSupplier, A2AProtocolService protocolService) {
        this.agentCardSupplier = agentCardSupplier;
        this.protocolService = protocolService;
    }

    @Override
    public void getAgentCard(GetAgentCardRequest request, StreamObserver<AgentCard> responseObserver) {
        executeUnary(responseObserver, () -> {
            var agentCard = agentCardSupplier.agentCard();
            A2AAgentInterface grpcInterface = agentCard.interfaceFor(A2ATransport.GRPC)
                    .orElseGet(() -> A2AAgentInterface.create(agentCard.url(), A2ATransport.GRPC));
            return A2AGrpcPayloads.agentCard(agentCard.withPrimaryInterface(grpcInterface));
        });
    }

    @Override
    public void sendMessage(SendMessageRequest request, StreamObserver<SendMessageResponse> responseObserver) {
        executeUnary(responseObserver,
                     () -> A2AGrpcPayloads.sendMessageResponse(protocolService.sendMessage(A2AGrpcPayloads.message(request))));
    }

    @Override
    public void sendStreamingMessage(SendMessageRequest request, StreamObserver<StreamResponse> responseObserver) {
        try {
            AtomicBoolean taskSent = new AtomicBoolean();
            protocolService.sendStreamingMessage(A2AGrpcPayloads.message(request), result -> {
                if (taskSent.compareAndSet(false, true)) {
                    responseObserver.onNext(A2AGrpcPayloads.streamTask(protocolService.getTask(result.event().taskId()).task()));
                }
                responseObserver.onNext(A2AGrpcPayloads.streamEvent(result.event()));
            });
            responseObserver.onCompleted();
        } catch (RuntimeException e) {
            responseObserver.onError(mapError(e));
        }
    }

    @Override
    public void getTask(GetTaskRequest request, StreamObserver<Task> responseObserver) {
        executeUnary(responseObserver, () -> A2AGrpcPayloads.task(protocolService.getTask(request.getName()).task()));
    }

    @Override
    public void cancelTask(CancelTaskRequest request, StreamObserver<Task> responseObserver) {
        executeUnary(responseObserver, () -> A2AGrpcPayloads.task(protocolService.cancelTask(request.getName()).task()));
    }

    @Override
    public void taskSubscription(TaskSubscriptionRequest request, StreamObserver<StreamResponse> responseObserver) {
        try {
            var initialTask = protocolService.getTask(request.getName()).task();
            responseObserver.onNext(A2AGrpcPayloads.streamTask(initialTask));
            protocolService.subscribeToTask(request.getName(),
                                            result -> responseObserver.onNext(
                                                    A2AGrpcPayloads.streamEvent(result.event())));
            if (isTerminal(protocolService.getTask(request.getName()).task().status().state())) {
                responseObserver.onCompleted();
            }
        } catch (RuntimeException e) {
            responseObserver.onError(mapError(e));
        }
    }

    @Override
    public void createTaskPushNotificationConfig(CreateTaskPushNotificationConfigRequest request,
                                                 StreamObserver<TaskPushNotificationConfig> responseObserver) {
        responseObserver.onError(Status.UNIMPLEMENTED
                                         .withDescription("Task push-notification configuration is not supported")
                                         .asRuntimeException());
    }

    @Override
    public void getTaskPushNotificationConfig(GetTaskPushNotificationConfigRequest request,
                                              StreamObserver<TaskPushNotificationConfig> responseObserver) {
        responseObserver.onError(Status.UNIMPLEMENTED
                                         .withDescription("Task push-notification configuration is not supported")
                                         .asRuntimeException());
    }

    @Override
    public void listTaskPushNotificationConfig(ListTaskPushNotificationConfigRequest request,
                                               StreamObserver<ListTaskPushNotificationConfigResponse> responseObserver) {
        responseObserver.onError(Status.UNIMPLEMENTED
                                         .withDescription("Task push-notification configuration is not supported")
                                         .asRuntimeException());
    }

    @Override
    public void deleteTaskPushNotificationConfig(DeleteTaskPushNotificationConfigRequest request,
                                                 StreamObserver<Empty> responseObserver) {
        responseObserver.onError(Status.UNIMPLEMENTED
                                         .withDescription("Task push-notification configuration is not supported")
                                         .asRuntimeException());
    }

    /** Executes the operation. */
    private static <T> void executeUnary(StreamObserver<T> responseObserver, Supplier<T> supplier) {
        try {
            responseObserver.onNext(supplier.get());
            responseObserver.onCompleted();
        } catch (RuntimeException e) {
            responseObserver.onError(mapError(e));
        }
    }

    /** Executes the operation. */
    private static RuntimeException mapError(RuntimeException exception) {
        if (exception instanceof IllegalStateException) {
            return Status.FAILED_PRECONDITION.withDescription(exception.getMessage()).asRuntimeException();
        }

        if (exception instanceof IllegalArgumentException) {
            String message = exception.getMessage();
            if (message != null && message.startsWith("Unknown taskId:")) {
                return Status.NOT_FOUND.withDescription(message).asRuntimeException();
            }
            if (message != null && message.startsWith("Method ")) {
                return Status.FAILED_PRECONDITION.withDescription(message).asRuntimeException();
            }
            return Status.INVALID_ARGUMENT.withDescription(message).asRuntimeException();
        }

        return exception;
    }

    /** Returns whether the condition is met. */
    private static boolean isTerminal(A2ATaskState state) {
        return switch (state) {
        case COMPLETED, CANCELED, FAILED, REJECTED -> true;
        case SUBMITTED, WORKING, INPUT_REQUIRED, AUTH_REQUIRED -> false;
        default -> throw new IllegalArgumentException("Unsupported task state: " + state);
        };
    }
}
