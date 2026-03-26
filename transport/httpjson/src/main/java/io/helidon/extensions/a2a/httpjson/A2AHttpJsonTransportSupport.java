package io.helidon.extensions.a2a.httpjson;

import io.helidon.extensions.a2a.core.A2AProtocolService;
import io.helidon.webserver.http.HttpRouting;

final class A2AHttpJsonTransportSupport {
    private A2AHttpJsonTransportSupport() {
    }

    static void register(HttpRouting.Builder routing,
                         A2AProtocolService protocolService) {
        routing.register("/a2a", new A2AHttpJsonService(protocolService));
    }
}
