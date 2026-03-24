package io.helidon.extensions.a2a.examples.basic;

import java.net.URI;
import java.util.concurrent.CountDownLatch;

import io.helidon.extensions.a2a.core.StaticAgentCardProvider;
import io.helidon.extensions.a2a.testing.TestAgentCards;
import io.helidon.extensions.a2a.webserver.A2aServerFeature;
import io.helidon.webserver.WebServer;

public final class BasicAgentMain {
    private BasicAgentMain() {
    }

    public static void main(String[] args) throws InterruptedException {
        WebServer server = createServer(8080).start();

        URI baseUri = baseUri(server.port());
        System.out.println("Basic A2A agent example started on " + baseUri);
        System.out.println("Discovery endpoint: " + baseUri.resolve("/.well-known/agent-card.json"));
        System.out.println("JSON-RPC endpoint: " + baseUri.resolve("/a2a"));
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        new CountDownLatch(1).await();
    }

    static WebServer createServer(int port) {
        return WebServer.builder()
                .port(port)
                .routing(routing -> routing.addFeature(serverFeature()))
                .build();
    }

    static A2aServerFeature serverFeature() {
        return A2aServerFeature.create(new StaticAgentCardProvider(TestAgentCards.basicCard()));
    }

    static URI baseUri(int port) {
        return URI.create("http://127.0.0.1:" + port);
    }
}
