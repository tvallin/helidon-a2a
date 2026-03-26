package io.helidon.extensions.a2a.bootstrap;

import java.net.URI;
import java.util.List;
import java.util.Set;

import io.helidon.extensions.a2a.core.A2AAgent;
import io.helidon.extensions.a2a.core.A2AAgentCardSupplier;
import io.helidon.extensions.a2a.core.A2AAgentCardProvider;
import io.helidon.extensions.a2a.core.A2ADefaultExecutor;
import io.helidon.extensions.a2a.core.A2AEchoAgent;
import io.helidon.extensions.a2a.core.A2AExecutor;
import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.webserver.ListenerConfig;
import io.helidon.webserver.WebServerConfig;
import io.helidon.webserver.http.HttpRouting;
import io.helidon.webserver.spi.ServerFeature;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class A2AServerFeatureTest {
    @BeforeEach
    void resetRegistrations() {
        A2ATestTransportRegistrations.reset();
    }

    @Test
    void shouldRejectNullAgentCardSupplier() {
        assertThrows(NullPointerException.class,
                     () -> A2AServerFeature.create((A2AAgentCardSupplier) null));
    }

    @Test
    void shouldRejectNullAgent() {
        A2AAgentCardProvider provider = new A2AAgentCardProvider(testCard());
        assertThrows(NullPointerException.class, () -> A2AServerFeature.create(provider, (A2AAgent) null));
    }

    @Test
    void shouldRejectNullExecutor() {
        A2AAgentCardProvider provider = new A2AAgentCardProvider(testCard());
        assertThrows(NullPointerException.class, () -> A2AServerFeature.create(provider, (A2AExecutor) null));
    }

    @Test
    void shouldFailFastWhenNoProvidersArePresent() {
        A2AServerRuntime runtime = A2AServerRuntime.create(new A2AAgentCardProvider(testCard()),
                                                           new A2ADefaultExecutor(new A2AEchoAgent()));
        A2AServerFeature feature = A2AServerFeature.create(runtime, new EmptyClassLoader());

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                                                       () -> feature.setup(new TestServerFeatureContext()));

        assertEquals("No A2A transport providers found on the classpath", exception.getMessage());
    }

    @Test
    void shouldRegisterProvidersLoadedFromServiceLoader() {
        A2AAgentCardProvider provider = new A2AAgentCardProvider(testCard());
        A2AServerRuntime runtime = A2AServerRuntime.create(provider, new A2ADefaultExecutor(new A2AEchoAgent()));
        A2AServerFeature feature = A2AServerFeature.create(runtime, A2AServerFeatureTest.class.getClassLoader());

        TestServerFeatureContext featureContext = new TestServerFeatureContext();
        feature.setup(featureContext);

        assertEquals(List.of("JSONRPC", "HTTP+JSON"), A2ATestTransportRegistrations.registeredTransports());
        assertSame(runtime, A2ATestTransportRegistrations.runtimes().getFirst());
        assertSame(runtime, A2ATestTransportRegistrations.runtimes().get(1));
        assertSame(provider, A2ATestTransportRegistrations.contexts().getFirst().agentCardSupplier());
        assertSame(runtime.agentCardSupplier(), A2ATestTransportRegistrations.contexts().getFirst().agentCardSupplier());
        assertSame(runtime.executor(), A2ATestTransportRegistrations.contexts().getFirst().executor());
        assertSame(runtime.protocolService(), A2ATestTransportRegistrations.contexts().getFirst().protocolService());
        assertNotNull(A2ATestTransportRegistrations.contexts().getFirst().executor());
        assertNotNull(A2ATestTransportRegistrations.contexts().getFirst().protocolService());
        assertSame(featureContext, A2ATestTransportRegistrations.contexts().getFirst().featureContext());
        assertEquals("helidon-a2a-extension", feature.name());
        assertEquals("helidon-a2a-extension", feature.type());
    }

    private static A2AAgentCard testCard() {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("bootstrap-test-agent")
                .description("Bootstrap SPI test agent card.")
                .url(URI.create("http://127.0.0.1"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("bootstrap-test-skill",
                                                        "Bootstrap Test Skill",
                                                        "Validates bootstrap transport discovery.")))
                .build();
    }

    static final class TestServerFeatureContext implements ServerFeature.ServerFeatureContext {
        @Override
        public WebServerConfig serverConfig() {
            return WebServerConfig.create();
        }

        @Override
        public Set<String> sockets() {
            return Set.of("@default");
        }

        @Override
        public boolean socketExists(String socketName) {
            return "@default".equals(socketName);
        }

        @Override
        public ServerFeature.SocketBuilders socket(String socketName) {
            return new TestSocketBuilders();
        }
    }

    static final class TestSocketBuilders implements ServerFeature.SocketBuilders {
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

    static final class TestRoutingBuilders implements ServerFeature.RoutingBuilders {
        @Override
        public boolean hasRouting(Class<?> type) {
            return false;
        }

        @Override
        public <T extends io.helidon.common.Builder<T, ?>> T routingBuilder(Class<T> type) {
            throw new UnsupportedOperationException("not needed for bootstrap tests");
        }
    }

    static final class EmptyClassLoader extends ClassLoader {
        EmptyClassLoader() {
            super(null);
        }

        @Override
        public java.util.Enumeration<java.net.URL> getResources(String name) {
            return java.util.Collections.emptyEnumeration();
        }
    }
}
