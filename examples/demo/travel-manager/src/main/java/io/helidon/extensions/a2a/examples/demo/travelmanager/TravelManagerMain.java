package io.helidon.extensions.a2a.examples.demo.travelmanager;

import java.net.URI;

import io.helidon.service.registry.Services;
import io.helidon.webserver.WebServer;

/**
 * Bootstrap entrypoint for the travel-manager demo server.
 */
public final class TravelManagerMain {
    private static final int DEFAULT_PORT = 8090;

    private TravelManagerMain() {
    }

    /**
     * Starts the travel-manager demo server.
     *
     * @param args command-line arguments
     * @throws InterruptedException when shutdown waiting is interrupted
     */
    public static void main(String[] args) throws InterruptedException {
        WebServer server = WebServer.builder()
                .port(DEFAULT_PORT)
                .routing(routing -> routing.register("/", Services.get(TravelManagerService.class)))
                .build()
                .start();

        System.out.println("Travel manager demo started on http://127.0.0.1:" + server.port());
    }

    /**
     * Returns the base URI for the demo server.
     *
     * @param port listener port
     * @return base URI
     */
    public static URI baseUri(int port) {
        return URI.create("http://127.0.0.1:" + port);
    }
}
