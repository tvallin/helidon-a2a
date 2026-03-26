package io.helidon.extensions.a2a.webserver;

import io.helidon.extensions.a2a.core.A2AProtocolService;
import io.helidon.webserver.http.HttpRouting;
import io.helidon.webserver.jsonrpc.JsonRpcRouting;

final class A2AJsonRpcTransportSupport {
    private A2AJsonRpcTransportSupport() {
    }

    static void register(HttpRouting.Builder routing,
                         A2AProtocolService protocolService) {
        JsonRpcRouting jsonRpcRouting = JsonRpcRouting.builder()
                .service(new A2APrototypeJsonRpcService(protocolService))
                .build();

        routing.register(jsonRpcRouting);
    }
}
