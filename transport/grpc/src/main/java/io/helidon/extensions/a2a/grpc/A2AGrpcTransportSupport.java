package io.helidon.extensions.a2a.grpc;

import java.util.LinkedHashSet;
import java.util.Set;

import io.helidon.extensions.a2a.core.A2AAgentCardSupplier;
import io.helidon.extensions.a2a.core.A2AProtocolService;
import io.helidon.webserver.WebServer;
import io.helidon.webserver.grpc.GrpcRouting;
import io.helidon.webserver.spi.ServerFeature;

final class A2AGrpcTransportSupport {
    private A2AGrpcTransportSupport() {
    }

    static void register(ServerFeature.ServerFeatureContext featureContext,
                         A2AAgentCardSupplier agentCardSupplier,
                         A2AProtocolService protocolService) {
        A2AGrpcService grpcService = new A2AGrpcService(agentCardSupplier, protocolService);
        Set<String> sockets = new LinkedHashSet<>(featureContext.sockets());
        sockets.add(WebServer.DEFAULT_SOCKET_NAME);

        sockets.forEach(socketName -> featureContext.socket(socketName)
                .routingBuilders()
                .routingBuilder(GrpcRouting.Builder.class, GrpcRouting::builder)
                .service(grpcService));
    }
}
