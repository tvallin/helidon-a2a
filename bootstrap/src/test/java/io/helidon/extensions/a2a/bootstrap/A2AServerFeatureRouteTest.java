package io.helidon.extensions.a2a.bootstrap;

import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import io.helidon.extensions.a2a.core.A2AAgentCardProvider;
import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.extensions.a2a.model.A2ATransport;
import io.helidon.webserver.WebServer;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class A2AServerFeatureRouteTest {
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Test
    void shouldPublishSingleComposedDiscoveryDocument() throws Exception {
        WebServer server = WebServer.builder()
                .port(0)
                .addFeature(A2AServerFeature.create(new A2AAgentCardProvider(testCard())))
                .build()
                .start();
        try {
            URI baseUri = URI.create("http://127.0.0.1:" + server.port());
            HttpResponse<String> response = httpClient.send(HttpRequest.newBuilder(baseUri.resolve("/.well-known/agent-card.json"))
                                                                    .header("Accept", "application/json")
                                                                    .GET()
                                                                    .build(),
                                                            HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode());
            try (var reader = Json.createReader(new StringReader(response.body()))) {
                JsonObject body = reader.readObject();
                assertEquals("JSONRPC", body.getString("preferredTransport"));
                assertEquals(baseUri.resolve("/a2a").toString(), body.getString("url"));
                assertEquals(1, body.getJsonArray("additionalInterfaces").size());
                assertEquals("HTTP+JSON",
                             body.getJsonArray("additionalInterfaces").getJsonObject(0).getString("transport"));
                assertEquals(baseUri.resolve("/a2a").toString(),
                             body.getJsonArray("additionalInterfaces").getJsonObject(0).getString("url"));
            }
        } finally {
            server.stop();
        }
    }

    private static A2AAgentCard testCard() {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("bootstrap-route-agent")
                .description("Bootstrap route discovery test agent card.")
                .url(URI.create("grpc://127.0.0.1:7443"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("bootstrap-route",
                                                        "Bootstrap Route",
                                                        "Verifies bootstrap discovery routing.")))
                .preferredTransport(A2ATransport.GRPC)
                .build();
    }
}
