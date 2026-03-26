package io.helidon.extensions.a2a.grpc;

import java.net.URI;

import io.helidon.extensions.a2a.bootstrap.A2AServerContext;
import io.helidon.extensions.a2a.bootstrap.A2ATransportProvider;
import io.helidon.extensions.a2a.model.A2AAgentInterface;
import io.helidon.extensions.a2a.model.A2ATransport;
import io.helidon.webserver.http.ServerRequest;

/**
 * Registers the gRPC A2A transport discovered through the bootstrap ServiceLoader.
 */
public final class A2AGrpcTransportProvider implements A2ATransportProvider {
    @Override
    public A2ATransport transport() {
        return A2ATransport.GRPC;
    }

    @Override
    public A2AAgentInterface agentInterface(ServerRequest request) {
        String scheme = request.isSecure() ? "grpcs" : "grpc";
        return A2AAgentInterface.create(URI.create(scheme + "://" + request.authority()), transport());
    }

    @Override
    public void register(A2AServerContext context) {
        A2AGrpcTransportSupport.register(context.featureContext(), context.agentCardSupplier(), context.protocolService());
    }
}
