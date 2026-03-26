package io.helidon.extensions.a2a.bootstrap;

import java.util.LinkedHashSet;
import java.util.Set;

import io.helidon.extensions.a2a.core.A2AAgentCardSupplier;
import io.helidon.extensions.a2a.core.A2AExecutor;
import io.helidon.extensions.a2a.core.A2AProtocolService;
import io.helidon.webserver.WebServer;
import io.helidon.webserver.http.HttpRouting;
import io.helidon.webserver.spi.ServerFeature;

/**
 * Exposes the shared A2A runtime and Helidon server registration hooks to transport providers.
 */
public interface A2AServerContext {
    /**
     * Returns the shared bootstrap runtime.
     *
     * @return shared runtime
     */
    A2AServerRuntime runtime();

    /**
     * Returns the base agent-card supplier.
     *
     * @return agent-card supplier
     */
    default A2AAgentCardSupplier agentCardSupplier() {
        return runtime().agentCardSupplier();
    }

    /**
     * Returns the shared executor.
     *
     * @return shared executor
     */
    default A2AExecutor executor() {
        return runtime().executor();
    }

    /**
     * Returns the shared protocol service.
     *
     * @return shared protocol service
     */
    default A2AProtocolService protocolService() {
        return runtime().protocolService();
    }

    /**
     * Returns the underlying Helidon server feature context.
     *
     * @return server feature context
     */
    ServerFeature.ServerFeatureContext featureContext();

    /**
     * Returns the socket names known to the feature context.
     *
     * @return available socket names
     */
    default Set<String> sockets() {
        Set<String> sockets = new LinkedHashSet<>(featureContext().sockets());
        sockets.add(WebServer.DEFAULT_SOCKET_NAME);
        return Set.copyOf(sockets);
    }

    /**
     * Returns the Helidon socket builders for the named socket.
     *
     * @param socketName socket name
     * @return socket builders
     */
    default ServerFeature.SocketBuilders socket(String socketName) {
        return featureContext().socket(socketName);
    }

    /**
     * Returns the HTTP routing builder for the named socket.
     *
     * @param socketName socket name
     * @return HTTP routing builder
     */
    default HttpRouting.Builder httpRouting(String socketName) {
        return socket(socketName).httpRouting();
    }
}
