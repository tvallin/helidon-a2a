package io.helidon.extensions.a2a.examples.grpc;

import java.net.URI;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import io.helidon.extensions.a2a.bootstrap.A2AServerFeature;
import io.helidon.extensions.a2a.core.A2AAgentCardProvider;
import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.extensions.a2a.model.A2ATransport;
import io.helidon.webserver.WebServer;

public final class GrpcAgentMain {
    private GrpcAgentMain() {
    }

    /**
     * Starts the gRPC example server.
     *
     * @param args command-line arguments
     * @throws InterruptedException when shutdown waiting is interrupted
     */
    public static void main(String[] args) throws InterruptedException {
        WebServer server = createServer(8080).start();

        System.out.println("gRPC A2A agent example started on localhost:" + server.port());
        System.out.println("A2A gRPC service: io.a2a.grpc.A2AService");
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        new CountDownLatch(1).await();
    }

    /**
     * Creates the example web server.
     *
     * @param port listener port
     * @return configured web server
     */
    public static WebServer createServer(int port) {
        return WebServer.builder()
                .port(port)
                .addFeature(serverFeature())
                .build();
    }

    /**
     * Creates the bootstrap feature registered by the example.
     *
     * @return configured bootstrap feature
     */
    public static A2AServerFeature serverFeature() {
        return A2AServerFeature.create(new A2AAgentCardProvider(agentCard()));
    }

    /**
     * Builds the example agent card.
     *
     * @return example agent card
     */
    static A2AAgentCard agentCard() {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("grpc-agent")
                .description("Dedicated gRPC example for the Helidon A2A extension.")
                .url(URI.create("grpc://127.0.0.1:8080"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("grpc-agent",
                                                        "gRPC Agent",
                                                        "Demonstrates the standalone gRPC transport binding.")))
                .preferredTransport(A2ATransport.GRPC)
                .build();
    }
}
