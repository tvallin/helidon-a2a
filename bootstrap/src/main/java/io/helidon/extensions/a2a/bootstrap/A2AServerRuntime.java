package io.helidon.extensions.a2a.bootstrap;

import java.util.Objects;

import io.helidon.extensions.a2a.core.A2AAgent;
import io.helidon.extensions.a2a.core.A2AAgentCardSupplier;
import io.helidon.extensions.a2a.core.A2ADefaultExecutor;
import io.helidon.extensions.a2a.core.A2AEchoAgent;
import io.helidon.extensions.a2a.core.A2AExecutor;
import io.helidon.extensions.a2a.core.A2AProtocolService;

/**
 * Shared transport-neutral A2A runtime used by bootstrap and transport providers.
 */
public final class A2AServerRuntime {
    private final A2AExecutor executor;
    private final A2AProtocolService protocolService;
    private final A2AAgentCardSupplier agentCardSupplier;

    private A2AServerRuntime(A2AAgentCardSupplier agentCardSupplier,
                             A2AExecutor executor,
                             A2AProtocolService protocolService) {
        this.agentCardSupplier = Objects.requireNonNull(agentCardSupplier, "agentCardSupplier must not be null");
        this.executor = Objects.requireNonNull(executor, "executor must not be null");
        this.protocolService = Objects.requireNonNull(protocolService, "protocolService must not be null");
    }

    /**
     * Creates a shared runtime backed by the default echo agent.
     *
     * @param agentCardSupplier agent-card supplier
     * @return shared runtime
     */
    public static A2AServerRuntime create(A2AAgentCardSupplier agentCardSupplier) {
        return create(agentCardSupplier, new A2AEchoAgent());
    }

    /**
     * Creates a shared runtime backed by an agent.
     *
     * @param agentCardSupplier agent-card supplier
     * @param agent agent implementation
     * @return shared runtime
     */
    public static A2AServerRuntime create(A2AAgentCardSupplier agentCardSupplier, A2AAgent agent) {
        Objects.requireNonNull(agent, "agent must not be null");
        return create(agentCardSupplier, new A2ADefaultExecutor(agent));
    }

    /**
     * Creates a shared runtime backed by an executor.
     *
     * @param agentCardSupplier agent-card supplier
     * @param executor executor implementation
     * @return shared runtime
     */
    public static A2AServerRuntime create(A2AAgentCardSupplier agentCardSupplier, A2AExecutor executor) {
        Objects.requireNonNull(agentCardSupplier, "agentCardSupplier must not be null");
        Objects.requireNonNull(executor, "executor must not be null");
        return new A2AServerRuntime(agentCardSupplier, executor, new A2AProtocolService(agentCardSupplier, executor));
    }

    /**
     * Returns the base agent-card supplier.
     *
     * @return agent-card supplier
     */
    public A2AAgentCardSupplier agentCardSupplier() {
        return agentCardSupplier;
    }

    /**
     * Returns the shared executor.
     *
     * @return shared executor
     */
    public A2AExecutor executor() {
        return executor;
    }

    /**
     * Returns the shared protocol service.
     *
     * @return shared protocol service
     */
    public A2AProtocolService protocolService() {
        return protocolService;
    }
}
