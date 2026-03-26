package io.helidon.extensions.a2a.httpjson;

import java.io.InputStream;
import java.util.List;
import java.util.Objects;

import io.helidon.extensions.a2a.core.A2AProtocolService;
import io.helidon.extensions.a2a.core.A2ATaskResult;
import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2ATask;
import io.helidon.extensions.a2a.model.A2ATaskListRequest;
import io.helidon.extensions.a2a.model.A2ATextPart;
import io.helidon.http.Status;
import io.helidon.http.sse.SseEvent;
import io.helidon.webserver.http.HttpRules;
import io.helidon.webserver.http.HttpService;
import io.helidon.webserver.http.ServerRequest;
import io.helidon.webserver.http.ServerResponse;
import io.helidon.webserver.sse.SseSink;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;
import jakarta.json.JsonValue.ValueType;

import static io.helidon.extensions.a2a.httpjson.A2AHttpJsonPayloads.streamEvent;

final class A2AHttpJsonService implements HttpService {
    private final A2AProtocolService protocolService;

    /** Creates a new instance. */
    A2AHttpJsonService(A2AProtocolService protocolService) {
        this.protocolService = Objects.requireNonNull(protocolService, "protocolService must not be null");
    }

    @Override
    public void routing(HttpRules rules) {
        rules.post("/message:send", this::sendMessage)
                .post("/message:stream", this::streamMessage)
                .get("/tasks", this::listTasks)
                .get("/tasks/{taskId}", this::getTask)
                .post("/tasks/{taskId}:cancel", this::cancelTask)
                .post("/tasks/{taskId}:subscribe", this::subscribeToTask);
    }

    /** Performs the requested operation. */
    private void sendMessage(ServerRequest req, ServerResponse res) {
        execute(req,
                res,
                () -> A2AHttpJsonPayloads.sendMessageResponse(protocolService.sendMessage(requestMessage(req))));
    }

    /** Executes the operation. */
    private void streamMessage(ServerRequest req, ServerResponse res) {
        try {
            A2AMessage message = requestMessage(req);
            SseSink sink = sseSink(res);
            protocolService.sendStreamingMessage(message,
                                                 event -> sink.emit(SseEvent.builder()
                                                                            .data(streamEvent(event).toString())
                                                                            .build()));
            sink.close();
        } catch (IllegalArgumentException e) {
            sendError(res, status(e), e.getMessage());
        }
    }

    /** Returns the requested value. */
    private void getTask(ServerRequest req, ServerResponse res) {
        execute(req, res, () -> A2AHttpJsonPayloads.taskResponse(protocolService.getTask(taskId(req))));
    }

    /** Returns the requested value. */
    private void listTasks(ServerRequest req, ServerResponse res) {
        execute(req, res, () -> {
            Integer pageSize = req.query().first("pageSize").asInt().orElse(null);
            A2ATaskListRequest taskListRequest =
                    A2ATaskListRequest.create(pageSize, req.query().first("pageToken").orElse(null));
            return A2AHttpJsonPayloads.listTasksResponse(protocolService.listTasks(taskListRequest), pageSize);
        });
    }

    /** Returns whether the condition is met. */
    private void cancelTask(ServerRequest req, ServerResponse res) {
        execute(req, res, () -> A2AHttpJsonPayloads.taskResponse(protocolService.cancelTask(taskId(req))));
    }

    /** Performs the requested operation. */
    private void subscribeToTask(ServerRequest req, ServerResponse res) {
        try {
            String taskId = taskId(req);
            A2ATaskResult initialTask = protocolService.getTask(taskId);
            if (isTerminal(initialTask.task())) {
                throw new IllegalStateException("Cannot subscribe to a terminal task: " + taskId);
            }

            SseSink sink = sseSink(res);
            sink.emit(SseEvent.builder()
                              .data(A2AHttpJsonPayloads.streamTask(initialTask).toString())
                              .build());
            protocolService.subscribeToTask(taskId,
                                            event -> sink.emit(SseEvent.builder()
                                                                       .data(streamEvent(event).toString())
                                                                       .build()));
            if (isTerminal(protocolService.getTask(taskId).task())) {
                sink.close();
            }
        } catch (IllegalArgumentException e) {
            sendError(res, status(e), e.getMessage());
        } catch (IllegalStateException e) {
            sendError(res, 409, e.getMessage());
        }
    }

    /** Executes the operation. */
    private static void execute(ServerRequest req, ServerResponse res, A2AJsonSupplier supplier) {
        try {
            res.send(supplier.get());
        } catch (IllegalArgumentException e) {
            sendError(res, status(e), e.getMessage());
        }
    }

    /** Executes the operation. */
    private static A2AMessage requestMessage(ServerRequest req) {
        try (InputStream inputStream = req.content().inputStream()) {
            JsonObject params = Json.createReader(inputStream).readObject();
            return requestMessage(params);
        } catch (jakarta.json.JsonException e) {
            throw new IllegalArgumentException("Request body must be valid JSON");
        } catch (java.io.IOException e) {
            throw new IllegalArgumentException("Unable to read request body");
        }
    }

    /** Executes the operation. */
    private static A2AMessage requestMessage(JsonObject params) {
        JsonValue message = params.get("message");
        if (message instanceof JsonString jsonString) {
            return A2AMessage.create("msg-inline",
                                     A2AMessageRole.USER,
                                     List.of(A2ATextPart.create(jsonString.getString())),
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

        throw new IllegalArgumentException("message must be a string or object with text parts");
    }

    /** Returns the requested value. */
    private static String taskId(ServerRequest req) {
        return req.path()
                .pathParameters()
                .first("taskId")
                .orElseThrow(() -> new IllegalArgumentException("taskId is required"));
    }

    /** Executes the operation. */
    private static SseSink sseSink(ServerResponse res) {
        SseSink sink = res.sink(SseSink.TYPE);
        if (sink == null) {
            throw new IllegalArgumentException("SSE sink is not available for this request");
        }
        return sink;
    }

    /** Returns whether the condition is met. */
    private static boolean isTerminal(A2ATask task) {
        return switch (task.status().state()) {
        case COMPLETED, CANCELED, FAILED, REJECTED -> true;
        case SUBMITTED, WORKING, INPUT_REQUIRED, AUTH_REQUIRED -> false;
        default -> throw new IllegalArgumentException("Unsupported task state: " + task.status().state());
        };
    }

    /** Executes the operation. */
    private static int status(IllegalArgumentException exception) {
        return exception.getMessage() != null && exception.getMessage().startsWith("Unknown taskId:") ? 404 : 400;
    }

    /** Performs the requested operation. */
    private static void sendError(ServerResponse res, int status, String message) {
        res.status(Status.create(status))
                .send(Json.createObjectBuilder()
                              .add("error", Json.createObjectBuilder()
                                      .add("status", status)
                                      .add("message", message))
                              .build());
    }

    @FunctionalInterface
    private interface A2AJsonSupplier {
        JsonObject get();
    }
}
