package io.helidon.extensions.a2a.examples.demo.travelplanner;

import java.net.URI;
import java.util.List;

import io.helidon.config.Config;
import io.helidon.extensions.a2a.bootstrap.A2AServerFeature;
import io.helidon.extensions.a2a.core.A2AAgentCardProvider;
import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.webserver.WebServer;

/**
 * Bootstrap entrypoint for the travel-planner demo server.
 */
public final class TravelPlannerMain {

    private TravelPlannerMain() {
    }

    /**
     * Starts the travel-planner demo server.
     *
     * @param args command-line arguments
     * @throws InterruptedException when shutdown waiting is interrupted
     */
    public static void main(String[] args) throws InterruptedException {
        Config config = Config.create();

        WebServer server = WebServer.builder()
                .config(config)
                .addFeature(A2AServerFeature.create(new A2AAgentCardProvider(agentCard()), new TravelPlannerAgent()))
                .build()
                .start();

        URI baseUri = URI.create("http://127.0.0.1:" + server.port());
        System.out.println("Travel planner demo started on " + baseUri);
        System.out.println("Discovery endpoint: " + baseUri.resolve("/.well-known/agent-card.json"));
        System.out.println("JSON-RPC endpoint: " + baseUri.resolve("/a2a"));
        System.out.println("Next step: start travel-manager with planner base URI " + baseUri);
    }

    /**
     * Builds the agent card for the travel-planner demo.
     *
     * @return demo agent card
     */
    static A2AAgentCard agentCard() {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("travel-planner")
                .description("Travel demo reservation service that manages deterministic flight and hotel bookings.")
                .url(URI.create("http://127.0.0.1:8091/a2a"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkill(A2AAgentSkill.create("reservation-management",
                                               "Reservation Management",
                                               "Provides deterministic flight and hotel reservation handling for travel requests."))
                .build();
    }
}
