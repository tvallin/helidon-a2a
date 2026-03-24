package io.helidon.extensions.a2a.webserver;

import java.util.Objects;

import io.helidon.extensions.a2a.core.AgentCardProvider;
import io.helidon.webserver.http.HttpRules;
import io.helidon.webserver.http.HttpService;

final class AgentCardService implements HttpService {
    private final AgentCardProvider agentCardProvider;
    private final AgentCardJsonMapper mapper = new AgentCardJsonMapper();

    AgentCardService(AgentCardProvider agentCardProvider) {
        this.agentCardProvider = Objects.requireNonNull(agentCardProvider, "agentCardProvider must not be null");
    }

    @Override
    public void routing(HttpRules rules) {
        rules.get("/.well-known/agent-card.json",
                  (req, res) -> res.send(mapper.map(agentCardProvider.agentCard())));
    }
}
