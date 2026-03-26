package io.helidon.extensions.a2a.examples.basic;

import java.net.URI;

import io.helidon.extensions.a2a.bootstrap.A2AServerFeature;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.webserver.WebServer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class BasicAgentMainTest {
    @Test
    void shouldCreateA2aFeatureForExampleServer() {
        A2AServerFeature feature = BasicAgentMain.serverFeature();

        assertNotNull(feature);
    }

    @Test
    void shouldCreateServerWithoutStartingIt() {
        WebServer server = BasicAgentMain.createServer(8080);

        assertNotNull(server);
    }

    @Test
    void shouldCreateBaseUriFromPort() {
        URI baseUri = BasicAgentMain.baseUri(8080);

        assertEquals("http://127.0.0.1:8080", baseUri.toString());
        assertEquals("http://127.0.0.1:8080/.well-known/agent-card.json",
                     baseUri.resolve("/.well-known/agent-card.json").toString());
    }

    @Test
    void shouldCreateJsonRpcAgentCard() {
        A2AAgentCard agentCard = BasicAgentMain.agentCard();

        assertEquals("basic-agent", agentCard.name());
        assertEquals("http://127.0.0.1:8080/a2a", agentCard.url().toString());
    }
}
