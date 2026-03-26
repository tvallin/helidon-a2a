package io.helidon.extensions.a2a.webserver;

import java.util.List;
import java.util.Objects;

import io.helidon.extensions.a2a.core.A2AProtocolService;
import io.helidon.extensions.a2a.core.A2ATaskResult;
import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2ATask;
import io.helidon.extensions.a2a.model.A2ATaskListRequest;
import io.helidon.extensions.a2a.model.A2ATextPart;
import io.helidon.http.sse.SseEvent;
import io.helidon.webserver.jsonrpc.JsonRpcHandlers;
import io.helidon.webserver.jsonrpc.JsonRpcRequest;
import io.helidon.webserver.jsonrpc.JsonRpcResponse;
import io.helidon.webserver.jsonrpc.JsonRpcRules;
import io.helidon.webserver.jsonrpc.JsonRpcService;
import io.helidon.webserver.sse.SseSink;

import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;
import jakarta.json.JsonValue.ValueType;

import static io.helidon.extensions.a2a.webserver.A2APrototypePayloads.streamEnvelope;

final class A2APrototypeJsonRpcService implements JsonRpcService {
    private static final String RESUBSCRIBE_METHOD = "tasks/resubscribe";
    private final A2AProtocolService protocolService;

    /** Creates a new instance. */
    A2APrototypeJsonRpcService(A2AProtocolService protocolService) {
        this.protocolService = Objects.requireNonNull(protocolService, "protocolService must not be null");
    }

    @Override
    public void routing(JsonRpcRules rules) {
        JsonRpcHandlers handlers = JsonRpcHandlers.builder()
                .method("message/send", this::sendMessage)
                .method("message/stream", this::streamMessage)
                .method("tasks/get", this::getTask)
                .method("tasks/list", this::listTasks)
                .method("tasks/cancel", this::cancelTask)
                .method("tasks/subscribe", this::subscribeToTask)
                .method(RESUBSCRIBE_METHOD, this::subscribeToTask)
                .build();
        rules.register("/a2a", handlers);
    }

    /** Performs the requested operation. */
    private void sendMessage(JsonRpcRequest req, JsonRpcResponse res) {
        executeNonStreaming(req,
                            res,
                            () -> A2APrototypePayloads.sendMessageResult(
                                    protocolService.sendMessage(requestMessage(req.params().asJsonObject()))));
    }

    /** Executes the operation. */
    private void streamMessage(JsonRpcRequest req, JsonRpcResponse res) {
        try {
            A2AMessage message = requestMessage(req.params().asJsonObject());
            JsonValue rpcId = req.rpcId().orElse(JsonValue.NULL);

            SseSink sink = sseSink(req, res);
            protocolService.sendStreamingMessage(message,
                                                 event -> sink.emit(SseEvent.builder()
                                                                            .name("message")
                                                                            .data(streamEnvelope(rpcId, event).toString())
                                                                            .build()));
            sink.close();
        } catch (IllegalArgumentException e) {
            sendInvalidParams(req, res, e);
        }
    }

    /** Returns the requested value. */
    private void getTask(JsonRpcRequest req, JsonRpcResponse res) {
        executeNonStreaming(req,
                            res,
                            () -> A2APrototypePayloads.taskResult(
                                    protocolService.getTask(requestTaskId(req.params().asJsonObject()))));
    }

    /** Returns the requested value. */
    private void listTasks(JsonRpcRequest req, JsonRpcResponse res) {
        executeNonStreaming(req,
                            res,
                            () -> A2APrototypePayloads.listTasksResult(
                                    protocolService.listTasks(taskListRequest(req.params().asJsonObject()))));
    }

    /** Returns whether the condition is met. */
    private void cancelTask(JsonRpcRequest req, JsonRpcResponse res) {
        executeNonStreaming(req,
                            res,
                            () -> A2APrototypePayloads.taskResult(
                                    protocolService.cancelTask(requestTaskId(req.params().asJsonObject()))));
    }

    /** Performs the requested operation. */
    private void subscribeToTask(JsonRpcRequest req, JsonRpcResponse res) {
        try {
            String taskId = requestTaskId(req.params().asJsonObject());
            boolean resubscribe = RESUBSCRIBE_METHOD.equals(req.asJsonObject().getString("method", null));
            JsonValue rpcId = req.rpcId().orElse(JsonValue.NULL);

            SseSink sink = sseSink(req, res);
            A2ATaskResult task = resubscribe
                    ? protocolService.resubscribeToTask(taskId,
                                                        event -> sink.emit(SseEvent.builder()
                                                                                   .name("message")
                                                                                   .data(streamEnvelope(rpcId, event).toString())
                                                                                   .build()))
                    : protocolService.subscribeToTask(taskId,
                                                      event -> sink.emit(SseEvent.builder()
                                                                                 .name("message")
                                                                                 .data(streamEnvelope(rpcId, event).toString())
                                                                                 .build()));
            if (isTerminal(task.task())) {
                sink.close();
            }
        } catch (IllegalArgumentException e) {
            sendInvalidParams(req, res, e);
        }
    }

    /** Executes the operation. */
    private static void copyRpcId(JsonRpcRequest req, JsonRpcResponse res) {
        JsonValue requestId = req.asJsonObject().get("id");
        if (requestId != null) {
            res.rpcId(requestId);
        }
    }

    /** Executes the operation. */
    private void executeNonStreaming(JsonRpcRequest req,
                                     JsonRpcResponse res,
                                     A2AJsonResultSupplier resultSupplier) {
        try {
            copyRpcId(req, res);
            res.result(resultSupplier.get()).send();
        } catch (IllegalArgumentException e) {
            sendInvalidParams(req, res, e);
        }
    }

    /** Performs the requested operation. */
    private static void sendInvalidParams(JsonRpcRequest req, JsonRpcResponse res, IllegalArgumentException e) {
        copyRpcId(req, res);
        res.error(-32602, e.getMessage()).send();
    }

    /** Executes the operation. */
    private static SseSink sseSink(JsonRpcRequest req, JsonRpcResponse res) {
        SseSink sink = res.sink(SseSink.TYPE);
        if (sink == null) {
            throw new IllegalArgumentException("SSE sink is not available for this request");
        }
        return sink;
    }

    /** Executes the operation. */
    private static A2AMessage requestMessage(JsonObject params) {
        JsonValue message = params.get("message");
        if (message instanceof JsonString jsonString) {
            return A2AMessage.create("msg-inline",
                                     A2AMessageRole.USER,
                                     java.util.List.of(A2ATextPart.create(jsonString.getString())),
                                     null,
                                     null);
        }

        if (message instanceof JsonObject messageObject) {
            String role = messageObject.getString("role", "user");
            String messageId = messageObject.getString("messageId", "msg-inline");
            String contextId = messageObject.getString("contextId", null);
            String taskId = messageObject.getString("taskId", null);
            JsonValue parts = messageObject.get("parts");
            if (parts != null && parts.getValueType() == ValueType.ARRAY && !messageObject.getJsonArray("parts").isEmpty()) {
                List<A2ATextPart> textParts = messageObject.getJsonArray("parts").stream()
                        .filter(JsonObject.class::isInstance)
                        .map(JsonObject.class::cast)
                        .filter(part -> part.containsKey("text"))
                        .map(part -> A2ATextPart.create(part.getString("text")))
                        .toList();
                if (textParts.isEmpty()) {
                    throw new IllegalArgumentException("message.parts must include at least one text part");
                }
                return A2AMessage.create(messageId,
                                         "agent".equalsIgnoreCase(role) ? A2AMessageRole.AGENT : A2AMessageRole.USER,
                                         List.copyOf(textParts),
                                         taskId,
                                         contextId);
            }
        }

        throw new IllegalArgumentException("params.message must be a string or object with text parts");
    }

    /** Executes the operation. */
    private static String requestTaskId(JsonObject params) {
        String taskId = params.getString("taskId", params.getString("id", null));
        if (taskId == null || taskId.isBlank()) {
            throw new IllegalArgumentException("taskId is required");
        }
        return taskId;
    }

    /** Executes the operation. */
    private static A2ATaskListRequest taskListRequest(JsonObject params) {
        Integer limit = params.containsKey("limit") ? params.getInt("limit") : null;
        String cursor = params.getString("cursor", null);
        return A2ATaskListRequest.create(limit, cursor);
    }

    /** Returns whether the condition is met. */
    private static boolean isTerminal(A2ATask task) {
        return switch (task.status().state()) {
        case COMPLETED, CANCELED, FAILED, REJECTED -> true;
        case SUBMITTED, WORKING, INPUT_REQUIRED, AUTH_REQUIRED -> false;
        default -> throw new IllegalArgumentException("Unsupported task state: " + task.status().state());
        };
    }

    @FunctionalInterface
    private interface A2AJsonResultSupplier {
        JsonObject get();
    }
}
