package io.helidon.extensions.a2a.bootstrap;

import java.util.Objects;

import io.helidon.extensions.a2a.core.A2AAgentCardSupplier;
import io.helidon.extensions.a2a.core.A2AExecutor;
import io.helidon.extensions.a2a.core.A2AProtocolService;
import io.helidon.webserver.spi.ServerFeature;

final class A2AServiceLoaderServerContext implements A2AServerContext {
    private final A2AServerRuntime runtime;
    private final ServerFeature.ServerFeatureContext featureContext;

    A2AServiceLoaderServerContext(A2AServerRuntime runtime,
                                  ServerFeature.ServerFeatureContext featureContext) {
        this.runtime = Objects.requireNonNull(runtime, "runtime must not be null");
        this.featureContext = Objects.requireNonNull(featureContext, "featureContext must not be null");
    }

    @Override
    public A2AServerRuntime runtime() {
        return runtime;
    }

    @Override
    public ServerFeature.ServerFeatureContext featureContext() {
        return featureContext;
    }
}
