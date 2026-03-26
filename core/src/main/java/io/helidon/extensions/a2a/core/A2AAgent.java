package io.helidon.extensions.a2a.core;

/**
 * Application-specific A2A agent implementation.
 */
@FunctionalInterface
public interface A2AAgent {
    /**
     * Produces an agent response for a request.
     *
     * @param request normalized agent request
     * @return agent response
     */
    A2AAgentResult respond(A2AAgentRequest request);
}
