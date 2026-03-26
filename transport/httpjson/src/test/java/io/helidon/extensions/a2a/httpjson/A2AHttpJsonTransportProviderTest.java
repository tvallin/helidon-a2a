package io.helidon.extensions.a2a.httpjson;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;

import io.helidon.common.Builder;
import io.helidon.extensions.a2a.bootstrap.A2AServerContext;
import io.helidon.extensions.a2a.bootstrap.A2AServerRuntime;
import io.helidon.extensions.a2a.bootstrap.A2ATransportProvider;
import io.helidon.extensions.a2a.core.A2AAgentCardProvider;
import io.helidon.extensions.a2a.core.A2ADefaultExecutor;
import io.helidon.extensions.a2a.core.A2AEchoAgent;
import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.extensions.a2a.model.A2ATransport;
import io.helidon.webserver.ListenerConfig;
import io.helidon.webserver.WebServerConfig;
import io.helidon.webserver.http.HttpRouting;
import io.helidon.webserver.spi.ServerFeature;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class A2AHttpJsonTransportProviderTest {
    @Test
    void shouldReportHttpJsonTransport() {
        A2AHttpJsonTransportProvider provider = new A2AHttpJsonTransportProvider();

        assertEquals(A2ATransport.HTTP_JSON, provider.transport());
    }

    @Test
    void shouldBeDiscoverableThroughServiceLoader() {
        List<A2ATransportProvider> providers = ServiceLoader.load(A2ATransportProvider.class,
                                                                  A2AHttpJsonTransportProviderTest.class.getClassLoader())
                .stream()
                .map(ServiceLoader.Provider::get)
                .toList();

        assertTrue(providers.stream().anyMatch(A2AHttpJsonTransportProvider.class::isInstance));
    }

    @Test
    void shouldRegisterIntoEverySocketRoutingBuilder() {
        TestServerContext context = new TestServerContext();

        new A2AHttpJsonTransportProvider().register(context);

        assertEquals(Set.of("@default", "admin"), context.requestedSockets());
        assertEquals(2, context.routingBuilders().size());
    }

    private static final class TestServerContext implements A2AServerContext {
        private final Map<String, HttpRouting.Builder> routingBuilders = new LinkedHashMap<>();
        private final A2AServerRuntime runtime = A2AServerRuntime.create(
                new A2AAgentCardProvider(testAgentCard()),
                new A2ADefaultExecutor(new A2AEchoAgent()));

        @Override
        public A2AServerRuntime runtime() {
            return runtime;
        }

        @Override
        public ServerFeature.ServerFeatureContext featureContext() {
            return new TestServerFeatureContext();
        }

        @Override
        public HttpRouting.Builder httpRouting(String socketName) {
            return routingBuilders.computeIfAbsent(socketName, ignored -> HttpRouting.builder());
        }

        Set<String> requestedSockets() {
            return routingBuilders.keySet();
        }

        List<HttpRouting.Builder> routingBuilders() {
            return List.copyOf(routingBuilders.values());
        }
    }

    private static final class TestServerFeatureContext implements ServerFeature.ServerFeatureContext {
        @Override
        public WebServerConfig serverConfig() {
            return WebServerConfig.create();
        }

        @Override
        public Set<String> sockets() {
            return Set.of("@default", "admin");
        }

        @Override
        public boolean socketExists(String socketName) {
            return sockets().contains(socketName);
        }

        @Override
        public ServerFeature.SocketBuilders socket(String socketName) {
            return new TestSocketBuilders();
        }
    }

    private static final class TestSocketBuilders implements ServerFeature.SocketBuilders {
        @Override
        public ListenerConfig listener() {
            return ListenerConfig.builder().build();
        }

        @Override
        public HttpRouting.Builder httpRouting() {
            return HttpRouting.builder();
        }

        @Override
        public ServerFeature.RoutingBuilders routingBuilders() {
            return new TestRoutingBuilders();
        }
    }

    private static final class TestRoutingBuilders implements ServerFeature.RoutingBuilders {
        @Override
        public boolean hasRouting(Class<?> type) {
            return false;
        }

        @Override
        public <T extends Builder<T, ?>> T routingBuilder(Class<T> type) {
            throw new UnsupportedOperationException("not needed by HTTP+JSON provider tests");
        }
    }

    private static A2AAgentCard testAgentCard() {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("httpjson-agent")
                .description("HTTP JSON phase 4 agent card used by tests.")
                .url(URI.create("http://127.0.0.1"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("httpjson-agent",
                                                        "HTTP JSON Agent",
                                                        "A simple agent card used for HTTP+JSON transport testing.")))
                .build();
    }
}
