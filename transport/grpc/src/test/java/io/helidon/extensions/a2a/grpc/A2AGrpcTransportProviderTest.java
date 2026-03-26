package io.helidon.extensions.a2a.grpc;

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
import io.helidon.webserver.WebServer;
import io.helidon.webserver.WebServerConfig;
import io.helidon.webserver.grpc.GrpcRouting;
import io.helidon.webserver.http.HttpRouting;
import io.helidon.webserver.spi.ServerFeature;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class A2AGrpcTransportProviderTest {
    @Test
    void shouldReportGrpcTransport() {
        A2AGrpcTransportProvider provider = new A2AGrpcTransportProvider();

        assertEquals(A2ATransport.GRPC, provider.transport());
    }

    @Test
    void shouldBeDiscoverableThroughServiceLoader() {
        List<A2ATransportProvider> providers = ServiceLoader.load(A2ATransportProvider.class,
                                                                  A2AGrpcTransportProviderTest.class.getClassLoader())
                .stream()
                .map(ServiceLoader.Provider::get)
                .toList();

        assertTrue(providers.stream().anyMatch(A2AGrpcTransportProvider.class::isInstance));
    }

    @Test
    void shouldRegisterGrpcServiceIntoEverySocketRoutingBuilder() {
        TestServerContext context = new TestServerContext();

        new A2AGrpcTransportProvider().register(context);

        assertTrue(context.recordedSockets().contains("admin"));
        assertTrue(context.recordedSockets().contains(WebServer.DEFAULT_SOCKET_NAME)
                           || context.recordedSockets().contains("@default"));
        assertEquals(context.recordedSockets().size(), context.grpcBuilders().size());
    }

    private static final class TestServerContext implements A2AServerContext {
        private final A2AServerRuntime runtime = A2AServerRuntime.create(
                new A2AAgentCardProvider(testAgentCard()),
                new A2ADefaultExecutor(new A2AEchoAgent()));
        private final TestServerFeatureContext featureContext = new TestServerFeatureContext();

        @Override
        public A2AServerRuntime runtime() {
            return runtime;
        }

        @Override
        public ServerFeature.ServerFeatureContext featureContext() {
            return featureContext;
        }

        Set<String> recordedSockets() {
            return featureContext.recordedSockets();
        }

        List<GrpcRouting.Builder> grpcBuilders() {
            return featureContext.grpcBuilders();
        }
    }

    private static final class TestServerFeatureContext implements ServerFeature.ServerFeatureContext {
        private final Map<String, RecordingSocketBuilders> socketBuilders = new LinkedHashMap<>();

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
            return sockets().contains(socketName) || WebServer.DEFAULT_SOCKET_NAME.equals(socketName);
        }

        @Override
        public ServerFeature.SocketBuilders socket(String socketName) {
            return socketBuilders.computeIfAbsent(socketName, ignored -> new RecordingSocketBuilders());
        }

        Set<String> recordedSockets() {
            return socketBuilders.keySet();
        }

        List<GrpcRouting.Builder> grpcBuilders() {
            return socketBuilders.values().stream()
                    .map(RecordingSocketBuilders::grpcBuilder)
                    .toList();
        }
    }

    private static final class RecordingSocketBuilders implements ServerFeature.SocketBuilders {
        private final GrpcRouting.Builder grpcBuilder = GrpcRouting.builder();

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
            return new RecordingRoutingBuilders(grpcBuilder);
        }

        GrpcRouting.Builder grpcBuilder() {
            return grpcBuilder;
        }
    }

    private static final class RecordingRoutingBuilders implements ServerFeature.RoutingBuilders {
        private final GrpcRouting.Builder grpcBuilder;

        private RecordingRoutingBuilders(GrpcRouting.Builder grpcBuilder) {
            this.grpcBuilder = grpcBuilder;
        }

        @Override
        public boolean hasRouting(Class<?> type) {
            return GrpcRouting.Builder.class.equals(type);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends Builder<T, ?>> T routingBuilder(Class<T> type) {
            if (GrpcRouting.Builder.class.equals(type)) {
                return (T) grpcBuilder;
            }
            throw new UnsupportedOperationException("unsupported routing builder: " + type.getName());
        }
    }

    private static A2AAgentCard testAgentCard() {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("grpc-agent")
                .description("gRPC phase 5 agent card used by tests.")
                .url(URI.create("http://127.0.0.1"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("grpc-agent",
                                                        "gRPC Agent",
                                                        "A simple agent card used for gRPC transport testing.")))
                .build();
    }
}
