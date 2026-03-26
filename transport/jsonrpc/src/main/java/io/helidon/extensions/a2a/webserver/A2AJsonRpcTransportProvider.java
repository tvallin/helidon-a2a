package io.helidon.extensions.a2a.webserver;

import java.net.URI;

import io.helidon.extensions.a2a.bootstrap.A2AServerContext;
import io.helidon.extensions.a2a.bootstrap.A2ATransportProvider;
import io.helidon.extensions.a2a.model.A2AAgentInterface;
import io.helidon.extensions.a2a.model.A2ATransport;
import io.helidon.webserver.http.ServerRequest;

/**
 * Registers the JSON-RPC A2A transport discovered through the bootstrap ServiceLoader.
 */
public final class A2AJsonRpcTransportProvider implements A2ATransportProvider {
    @Override
    public A2ATransport transport() {
        return A2ATransport.JSON_RPC;
    }

    @Override
    public A2AAgentInterface agentInterface(ServerRequest request) {
        String scheme = request.isSecure() ? "https" : "http";
        return A2AAgentInterface.create(URI.create(scheme + "://" + request.authority() + "/a2a"), transport());
    }

    @Override
    public void register(A2AServerContext context) {
        context.sockets().forEach(socketName ->
                                          A2AJsonRpcTransportSupport.register(context.httpRouting(socketName),
                                                                              context.protocolService()));
    }
}
