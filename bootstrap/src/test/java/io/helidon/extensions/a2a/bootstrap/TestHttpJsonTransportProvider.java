package io.helidon.extensions.a2a.bootstrap;

import java.net.URI;

import io.helidon.extensions.a2a.model.A2AAgentInterface;
import io.helidon.extensions.a2a.model.A2ATransport;
import io.helidon.webserver.http.ServerRequest;

public final class TestHttpJsonTransportProvider implements A2ATransportProvider {
    @Override
    public A2ATransport transport() {
        return A2ATransport.HTTP_JSON;
    }

    @Override
    public A2AAgentInterface agentInterface(ServerRequest request) {
        String scheme = request.isSecure() ? "https" : "http";
        return A2AAgentInterface.create(URI.create(scheme + "://" + request.authority() + "/a2a"), transport());
    }

    @Override
    public void register(A2AServerContext context) {
        A2ATestTransportRegistrations.record(transport().wireName(), context);
    }
}
