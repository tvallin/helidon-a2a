package io.helidon.extensions.a2a.bootstrap;

import java.lang.reflect.Proxy;
import java.net.URI;
import java.util.List;

import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.extensions.a2a.model.A2ATransport;
import io.helidon.webserver.http.ServerRequest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class A2ADiscoveryAgentCardFactoryTest {
    @Test
    void shouldPreservePreferredTransportWhenProviderIsAvailable() {
        A2AAgentCard composed = A2ADiscoveryAgentCardFactory.compose(card(A2ATransport.HTTP_JSON,
                                                                          URI.create("grpc://127.0.0.1:7443")),
                                                                     List.of(new TestJsonRpcTransportProvider(),
                                                                             new TestHttpJsonTransportProvider()),
                                                                     request("127.0.0.1:8080", false));

        assertEquals(A2ATransport.HTTP_JSON, composed.preferredTransport());
        assertEquals("http://127.0.0.1:8080/a2a", composed.url().toString());
        assertEquals(1, composed.additionalInterfaces().size());
        assertEquals(A2ATransport.JSON_RPC, composed.additionalInterfaces().getFirst().transport());
    }

    @Test
    void shouldFallBackToFirstDiscoveredTransportWhenPreferredTransportIsMissing() {
        A2AAgentCard composed = A2ADiscoveryAgentCardFactory.compose(card(A2ATransport.GRPC,
                                                                          URI.create("grpc://127.0.0.1:7443")),
                                                                     List.of(new TestJsonRpcTransportProvider(),
                                                                             new TestHttpJsonTransportProvider()),
                                                                     request("127.0.0.1:8080", false));

        assertEquals(A2ATransport.JSON_RPC, composed.preferredTransport());
        assertEquals("http://127.0.0.1:8080/a2a", composed.url().toString());
        assertEquals(1, composed.additionalInterfaces().size());
        assertEquals(A2ATransport.HTTP_JSON, composed.additionalInterfaces().getFirst().transport());
    }

    private static A2AAgentCard card(A2ATransport preferredTransport, URI url) {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("bootstrap-discovery-agent")
                .description("Bootstrap discovery agent card.")
                .url(url)
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("bootstrap-discovery",
                                                        "Bootstrap Discovery",
                                                        "Verifies bootstrap discovery composition.")))
                .preferredTransport(preferredTransport)
                .build();
    }

    private static ServerRequest request(String authority, boolean secure) {
        return (ServerRequest) Proxy.newProxyInstance(ServerRequest.class.getClassLoader(),
                                                      new Class<?>[] {ServerRequest.class},
                                                      (proxy, method, args) -> switch (method.getName()) {
                                                          case "authority" -> authority;
                                                          case "isSecure" -> secure;
                                                          case "toString" -> "ServerRequest[" + authority + "]";
                                                          default -> throw new UnsupportedOperationException(method.getName());
                                                      });
    }
}
