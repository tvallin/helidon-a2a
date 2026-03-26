package io.helidon.extensions.a2a.webserver;

import java.net.URI;
import java.util.Objects;

import io.helidon.extensions.a2a.core.A2AAgentCardSupplier;
import io.helidon.webserver.http.HttpRules;
import io.helidon.webserver.http.HttpService;

final class A2AAgentCardService implements HttpService {
    private final A2AAgentCardSupplier agentCardProvider;
    /** Executes the operation. */
    private final A2AAgentCardJsonMapper mapper = new A2AAgentCardJsonMapper();

    /** Creates a new instance. */
    A2AAgentCardService(A2AAgentCardSupplier agentCardProvider) {
        this.agentCardProvider = Objects.requireNonNull(agentCardProvider, "agentCardProvider must not be null");
    }

    @Override
    public void routing(HttpRules rules) {
        rules.get("/.well-known/agent-card.json",
                  (req, res) -> res.send(mapper.map(agentCardProvider.agentCard(), serviceUri(req))));
    }

    /** Executes the operation. */
    private static URI serviceUri(io.helidon.webserver.http.ServerRequest request) {
        String scheme = request.isSecure() ? "https" : "http";
        return URI.create(scheme + "://" + request.authority() + "/a2a");
    }
}
