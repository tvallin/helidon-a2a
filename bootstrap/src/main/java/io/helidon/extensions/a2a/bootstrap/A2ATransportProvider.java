package io.helidon.extensions.a2a.bootstrap;

import io.helidon.extensions.a2a.model.A2AAgentInterface;
import io.helidon.extensions.a2a.model.A2ATransport;
import io.helidon.webserver.http.ServerRequest;

/**
 * Contributes one A2A transport implementation to the bootstrap feature.
 */
public interface A2ATransportProvider {
    /**
     * Returns the transport identity handled by this provider.
     *
     * @return supported transport
     */
    A2ATransport transport();

    /**
     * Resolves the transport interface published for discovery.
     *
     * @param request discovery request
     * @return resolved transport interface
     */
    A2AAgentInterface agentInterface(ServerRequest request);

    /**
     * Registers transport-specific routes or services using the shared server context.
     *
     * @param context shared server context
     */
    void register(A2AServerContext context);
}
