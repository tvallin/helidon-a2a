package io.helidon.extensions.a2a.webserver;

import java.util.UUID;

import jakarta.json.JsonObject;
import jakarta.json.JsonValue;

import io.helidon.common.media.type.MediaTypes;
import io.helidon.http.sse.SseEvent;
import io.helidon.webserver.jsonrpc.JsonRpcRequest;
import io.helidon.webserver.jsonrpc.JsonRpcResponse;
import io.helidon.webserver.jsonrpc.JsonRpcRules;
import io.helidon.webserver.jsonrpc.JsonRpcService;
import io.helidon.webserver.sse.SseSink;

final class PrototypeJsonRpcService implements JsonRpcService {
    @Override
    public void routing(JsonRpcRules rules) {
        rules.register("/a2a", "message/send", this::sendMessage);
        rules.register("/a2a", "message/stream", this::streamMessage);
    }

    private void sendMessage(JsonRpcRequest req, JsonRpcResponse res) {
        JsonObject params = req.params().asJsonObject();
        String taskId = "task-" + UUID.randomUUID();
        String message = params.getString("message", "hello");

        req.rpcId().ifPresent(res::rpcId);
        res.result(PrototypePayloads.sendMessageResult(taskId, "msg-" + UUID.randomUUID(), message)).send();
    }

    private void streamMessage(JsonRpcRequest req, JsonRpcResponse res) throws InterruptedException {
        JsonObject params = req.params().asJsonObject();
        String taskId = "task-" + UUID.randomUUID();
        String message = params.getString("message", "hello");
        JsonValue rpcId = req.rpcId().orElse(JsonValue.NULL);

        SseSink sink = res.sink(SseSink.TYPE);
        if (sink == null) {
            req.rpcId().ifPresent(res::rpcId);
            res.error(-32603, "SSE sink is not available for this request").send();
            return;
        }

        sink.emit(SseEvent.create(PrototypePayloads.streamEnvelope(rpcId, "status-update", taskId, "working", message),
                                  MediaTypes.APPLICATION_JSON));
        Thread.sleep(10L);
        sink.emit(SseEvent.create(PrototypePayloads.streamEnvelope(rpcId, "artifact-update", taskId, "working", message),
                                  MediaTypes.APPLICATION_JSON));
        Thread.sleep(10L);
        sink.emit(SseEvent.create(PrototypePayloads.streamEnvelope(rpcId, "task-complete", taskId, "completed", message),
                                  MediaTypes.APPLICATION_JSON));
        sink.close();
    }
}
