package io.helidon.extensions.a2a.testing;

import java.net.URI;
import java.util.List;

import io.helidon.extensions.a2a.bootstrap.A2AServerFeature;
import io.helidon.extensions.a2a.core.A2AAgentCardProvider;
import io.helidon.extensions.a2a.model.A2ATransport;
import io.helidon.webserver.WebServer;
import io.helidon.webserver.spi.ServerFeature;
import io.helidon.webserver.testing.junit5.ServerTest;
import io.helidon.webserver.testing.junit5.SetUpFeatures;

import io.a2a.A2A;
import io.a2a.client.Client;
import io.a2a.client.transport.jsonrpc.JSONRPCTransport;
import io.a2a.client.transport.jsonrpc.JSONRPCTransportConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ServerTest
class A2AJavaClientInteropTest {
    private final WebServer server;

    A2AJavaClientInteropTest(WebServer server) {
        this.server = server;
    }

    @SetUpFeatures
    static List<? extends ServerFeature> features() {
        return List.of(A2AServerFeature.create(new A2AAgentCardProvider(A2ATestAgentCards.basicCard())));
    }

    @Test
    void shouldResolveAgentCardThroughOfficialJavaClient() throws Exception {
        URI baseUri = baseUri();
        var card = A2A.getAgentCard(baseUri.toString());

        assertEquals("basic-agent", card.name());
        assertEquals("Basic phase 2 agent card used by examples and tests.", card.description());
        assertEquals(baseUri.resolve("/a2a").toString(), card.url());
        assertEquals(A2ATransport.JSON_RPC.wireName(), card.preferredTransport());
        assertEquals("1.0", card.version());
        assertEquals("1.0", card.protocolVersion());
        assertNotNull(card.capabilities());
        assertTrue(card.capabilities().streaming());
        assertEquals(1, card.skills().size());
        assertEquals("basic-agent", card.skills().getFirst().id());
    }

    @Test
    void shouldCreateOfficialJavaClientAgainstHelidonServer() throws Exception {
        URI baseUri = baseUri();
        var card = A2A.getAgentCard(baseUri.toString());
        Client client = Client.builder(card)
                .withTransport(JSONRPCTransport.class, new JSONRPCTransportConfig())
                .build();
        try {
            var resolvedCard = client.getAgentCard();

            assertEquals("basic-agent", resolvedCard.name());
            assertEquals(baseUri.resolve("/a2a").toString(), resolvedCard.url());
            assertEquals(A2ATransport.JSON_RPC.wireName(), resolvedCard.preferredTransport());
            assertTrue(resolvedCard.capabilities().streaming());
            assertEquals(1, resolvedCard.skills().size());
        } finally {
            client.close();
        }
    }

    private URI baseUri() {
        return URI.create("http://127.0.0.1:" + server.port());
    }
}
