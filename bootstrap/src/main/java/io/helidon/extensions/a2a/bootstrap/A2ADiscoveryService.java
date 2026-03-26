package io.helidon.extensions.a2a.bootstrap;

import java.util.List;
import java.util.Objects;

import io.helidon.extensions.a2a.core.A2AAgentCardSupplier;
import io.helidon.webserver.http.HttpRules;
import io.helidon.webserver.http.HttpService;

final class A2ADiscoveryService implements HttpService {
    private final A2AAgentCardSupplier agentCardSupplier;
    private final List<? extends A2ATransportProvider> providers;
    private final A2ADiscoveryAgentCardJsonMapper mapper = new A2ADiscoveryAgentCardJsonMapper();

    A2ADiscoveryService(A2AAgentCardSupplier agentCardSupplier,
                        List<? extends A2ATransportProvider> providers) {
        this.agentCardSupplier = Objects.requireNonNull(agentCardSupplier, "agentCardSupplier must not be null");
        this.providers = List.copyOf(Objects.requireNonNull(providers, "providers must not be null"));
    }

    @Override
    public void routing(HttpRules rules) {
        rules.get("/.well-known/agent-card.json",
                  (req, res) -> res.send(mapper.map(A2ADiscoveryAgentCardFactory.compose(agentCardSupplier.agentCard(),
                                                                                         providers,
                                                                                         req))));
    }
}
