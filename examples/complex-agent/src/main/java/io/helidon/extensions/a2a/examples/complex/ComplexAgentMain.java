package io.helidon.extensions.a2a.examples.complex;

import java.net.URI;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import io.helidon.extensions.a2a.bootstrap.A2AServerFeature;
import io.helidon.extensions.a2a.core.A2AAgentCardProvider;
import io.helidon.extensions.a2a.model.A2AAgentCapabilities;
import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentInterface;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.extensions.a2a.model.A2ATransport;
import io.helidon.webserver.WebServer;

public final class ComplexAgentMain {
    private ComplexAgentMain() {
    }

    /**
     * Starts the multi-transport example server.
     *
     * @param args command-line arguments
     * @throws InterruptedException when shutdown waiting is interrupted
     */
    public static void main(String[] args) throws InterruptedException {
        WebServer server = createServer(8080).start();

        URI baseUri = baseUri(server.port());
        System.out.println("Complex multi-transport A2A workspace assistant started on " + baseUri);
        System.out.println("Discovery endpoint: " + baseUri.resolve("/.well-known/agent-card.json"));
        System.out.println("JSON-RPC endpoint: " + baseUri.resolve("/a2a"));
        System.out.println("HTTP+JSON endpoint: " + baseUri.resolve("/a2a"));
        System.out.println("gRPC service: localhost:" + server.port() + " (io.a2a.grpc.A2AService)");
        System.out.println(
                "Supported methods: message/send, message/stream, tasks/get, tasks/list, tasks/cancel, "
                        + "tasks/subscribe, tasks/resubscribe");
        System.out.println("Try prompts prefixed with plan:, review:, or summarize: to route into different example skills.");
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        new CountDownLatch(1).await();
    }

    /**
     * Creates the example server with a default executor.
     *
     * @param port listener port
     * @return configured web server
     */
    public static WebServer createServer(int port) {
        return createServer(port, createExecutor());
    }

    /**
     * Creates the example server with a supplied executor.
     *
     * @param port listener port
     * @param executor workspace assistant executor
     * @return configured web server
     */
    static WebServer createServer(int port, WorkspaceAssistantExecutor executor) {
        return WebServer.builder()
                .port(port)
                .addFeature(serverFeature(executor))
                .build();
    }

    /**
     * Returns the bootstrap feature with the default executor.
     *
     * @return bootstrap feature
     */
    public static A2AServerFeature serverFeature() {
        return serverFeature(createExecutor());
    }

    /**
     * Returns the bootstrap feature for a supplied executor.
     *
     * @param executor workspace assistant executor
     * @return bootstrap feature
     */
    static A2AServerFeature serverFeature(WorkspaceAssistantExecutor executor) {
        return A2AServerFeature.create(new A2AAgentCardProvider(agentCard()), executor);
    }

    /**
     * Creates the workspace assistant executor.
     *
     * @return executor instance
     */
    static WorkspaceAssistantExecutor createExecutor() {
        return new WorkspaceAssistantExecutor();
    }

    /**
     * Builds the example agent card.
     *
     * @return example agent card
     */
    static A2AAgentCard agentCard() {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("workspace-assistant")
                .description("Complex example agent that demonstrates discovery, task history, streaming, "
                                     + "listing, cancellation, task replay, and multi-transport deployment.")
                .url(URI.create("http://127.0.0.1:8080/a2a"))
                .capabilities(A2AAgentCapabilities.create(true, false, true))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain", "application/json"))
                .addSkills(List.of(A2AAgentSkill.create("roadmap-planner",
                                                        "Roadmap Planner",
                                                        "Builds phased delivery plans and milestone checklists for "
                                                                + "requests prefixed with plan:."),
                                   A2AAgentSkill.create("review-analyst",
                                                        "Review Analyst",
                                                        "Produces findings and remediation notes for requests "
                                                                + "prefixed with review:."),
                                   A2AAgentSkill.create("release-summarizer",
                                                        "Release Summarizer",
                                                        "Creates executive summaries and handoff notes for requests "
                                                                + "prefixed with summarize:.")))
                .preferredTransport(A2ATransport.JSON_RPC)
                .addAdditionalInterfaces(List.of(A2AAgentInterface.create(URI.create("http://127.0.0.1:8080/a2a"),
                                                                          A2ATransport.HTTP_JSON),
                                                A2AAgentInterface.create(URI.create("grpc://127.0.0.1:8080"),
                                                                          A2ATransport.GRPC)))
                .build();
    }

    /**
     * Returns the base HTTP URI for the example server.
     *
     * @param port listener port
     * @return base URI
     */
    public static URI baseUri(int port) {
        return URI.create("http://127.0.0.1:" + port);
    }
}
