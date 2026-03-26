package io.helidon.extensions.a2a.bootstrap;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.ServiceLoader;

import io.helidon.extensions.a2a.model.A2ATransport;

final class A2ATransportProviders {
    private A2ATransportProviders() {
    }

    static List<A2ATransportProvider> load(ClassLoader classLoader) {
        ServiceLoader<A2ATransportProvider> loader = ServiceLoader.load(A2ATransportProvider.class, classLoader);
        List<A2ATransportProvider> providers = new ArrayList<>();
        loader.forEach(providers::add);
        return ordered(providers);
    }

    static List<A2ATransportProvider> ordered(List<? extends A2ATransportProvider> providers) {
        Objects.requireNonNull(providers, "providers must not be null");

        List<A2ATransportProvider> orderedProviders = new ArrayList<>(providers.size());
        for (A2ATransportProvider provider : providers) {
            A2ATransportProvider validatedProvider = Objects.requireNonNull(provider, "provider must not be null");
            A2ATransport.requireSupported(validatedProvider.transport());
            orderedProviders.add(validatedProvider);
        }

        orderedProviders.sort((left, right) -> {
            int transportComparison = left.transport().compareTo(right.transport());
            if (transportComparison != 0) {
                return transportComparison;
            }
            return left.getClass().getName().compareTo(right.getClass().getName());
        });

        EnumSet<A2ATransport> seen = EnumSet.noneOf(A2ATransport.class);
        for (A2ATransportProvider provider : orderedProviders) {
            if (!seen.add(provider.transport())) {
                throw new IllegalStateException("Multiple A2A transport providers found for " + provider.transport());
            }
        }

        return List.copyOf(orderedProviders);
    }
}
