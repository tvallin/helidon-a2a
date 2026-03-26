package io.helidon.extensions.a2a.bootstrap;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentInterface;
import io.helidon.extensions.a2a.model.A2ATransport;
import io.helidon.webserver.http.ServerRequest;

final class A2ADiscoveryAgentCardFactory {
    private A2ADiscoveryAgentCardFactory() {
    }

    static A2AAgentCard compose(A2AAgentCard baseCard,
                                List<? extends A2ATransportProvider> providers,
                                ServerRequest request) {
        Objects.requireNonNull(baseCard, "baseCard must not be null");
        Objects.requireNonNull(providers, "providers must not be null");
        Objects.requireNonNull(request, "request must not be null");

        if (providers.isEmpty()) {
            throw new IllegalArgumentException("providers must not be empty");
        }

        Map<A2ATransport, A2AAgentInterface> interfaces = new LinkedHashMap<>();
        for (A2ATransportProvider provider : providers) {
            A2AAgentInterface agentInterface = Objects.requireNonNull(provider.agentInterface(request),
                                                                     "agentInterface must not be null");
            if (!provider.transport().equals(agentInterface.transport())) {
                throw new IllegalStateException("Transport provider " + provider.getClass().getName()
                                                        + " returned mismatched interface transport "
                                                        + agentInterface.transport());
            }
            interfaces.put(provider.transport(), agentInterface);
        }

        A2ATransport preferredTransport = interfaces.containsKey(baseCard.preferredTransport())
                ? baseCard.preferredTransport()
                : providers.getFirst().transport();
        A2AAgentInterface primaryInterface = interfaces.get(preferredTransport);
        List<A2AAgentInterface> additionalInterfaces = interfaces.entrySet().stream()
                .filter(entry -> !entry.getKey().equals(preferredTransport))
                .map(Map.Entry::getValue)
                .toList();

        return A2AAgentCard.builder(baseCard)
                .url(primaryInterface.url())
                .preferredTransport(primaryInterface.transport())
                .additionalInterfaces(additionalInterfaces)
                .build();
    }
}
