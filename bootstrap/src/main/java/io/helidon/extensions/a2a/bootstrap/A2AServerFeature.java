package io.helidon.extensions.a2a.bootstrap;

import java.util.List;
import java.util.Objects;

import io.helidon.extensions.a2a.core.A2AAgent;
import io.helidon.extensions.a2a.core.A2AAgentCardSupplier;
import io.helidon.extensions.a2a.core.A2AExecutor;
import io.helidon.webserver.spi.ServerFeature;

/**
 * Bootstraps A2A transport registration from transport providers discovered on the classpath.
 */
public final class A2AServerFeature implements ServerFeature {
    private static final String FEATURE_NAME = "helidon-a2a-extension";
    private final A2AServerRuntime runtime;
    private final ClassLoader classLoader;

    private A2AServerFeature(A2AServerRuntime runtime, ClassLoader classLoader) {
        this.runtime = Objects.requireNonNull(runtime, "runtime must not be null");
        this.classLoader = Objects.requireNonNull(classLoader, "classLoader must not be null");
    }

    /**
     * Creates a bootstrap feature backed by the default echo agent.
     *
     * @param agentCardSupplier agent-card supplier
     * @return configured bootstrap feature
     */
    public static A2AServerFeature create(A2AAgentCardSupplier agentCardSupplier) {
        return create(A2AServerRuntime.create(agentCardSupplier));
    }

    /**
     * Creates a bootstrap feature backed by an agent.
     *
     * @param agentCardSupplier agent-card supplier
     * @param agent agent implementation
     * @return configured bootstrap feature
     */
    public static A2AServerFeature create(A2AAgentCardSupplier agentCardSupplier, A2AAgent agent) {
        return create(A2AServerRuntime.create(agentCardSupplier, agent));
    }

    /**
     * Creates a bootstrap feature backed by an executor.
     *
     * @param agentCardSupplier agent-card supplier
     * @param executor executor implementation
     * @return configured bootstrap feature
     */
    public static A2AServerFeature create(A2AAgentCardSupplier agentCardSupplier, A2AExecutor executor) {
        return create(A2AServerRuntime.create(agentCardSupplier, executor));
    }

    static A2AServerFeature create(A2AServerRuntime runtime) {
        return new A2AServerFeature(runtime, defaultClassLoader());
    }

    @Override
    public void setup(ServerFeatureContext featureContext) {
        List<A2ATransportProvider> providers = A2ATransportProviders.load(classLoader);
        if (providers.isEmpty()) {
            throw new IllegalStateException("No A2A transport providers found on the classpath");
        }

        A2AServerContext context = new A2AServiceLoaderServerContext(runtime, featureContext);
        context.sockets().forEach(socketName -> context.httpRouting(socketName)
                .register(new A2ADiscoveryService(runtime.agentCardSupplier(), providers)));
        providers.forEach(provider -> provider.register(context));
    }

    @Override
    public String name() {
        return FEATURE_NAME;
    }

    @Override
    public String type() {
        return FEATURE_NAME;
    }

    static A2AServerFeature create(A2AServerRuntime runtime,
                                   ClassLoader classLoader) {
        return new A2AServerFeature(runtime, classLoader);
    }

    private static ClassLoader defaultClassLoader() {
        ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
        return contextClassLoader == null ? A2AServerFeature.class.getClassLoader() : contextClassLoader;
    }
}
