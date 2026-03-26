package io.helidon.extensions.a2a.examples.complex;

import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import io.helidon.extensions.a2a.bootstrap.A2AServerFeature;
import io.helidon.extensions.a2a.grpc.A2AServiceGrpc;
import io.helidon.extensions.a2a.grpc.GetAgentCardRequest;
import io.helidon.extensions.a2a.grpc.GetTaskRequest;
import io.helidon.extensions.a2a.grpc.Message;
import io.helidon.extensions.a2a.grpc.Part;
import io.helidon.extensions.a2a.grpc.Role;
import io.helidon.extensions.a2a.grpc.SendMessageConfiguration;
import io.helidon.extensions.a2a.grpc.SendMessageRequest;
import io.helidon.extensions.a2a.model.A2ATaskState;
import io.helidon.webserver.WebServer;
import io.helidon.webserver.spi.ServerFeature;
import io.helidon.webserver.testing.junit5.ServerTest;
import io.helidon.webserver.testing.junit5.SetUpFeatures;

import io.a2a.A2A;
import io.a2a.client.Client;
import io.a2a.client.ClientEvent;
import io.a2a.client.config.ClientConfig;
import io.a2a.client.transport.jsonrpc.JSONRPCTransport;
import io.a2a.client.transport.jsonrpc.JSONRPCTransportConfig;
import io.a2a.spec.AgentCard;
import io.a2a.spec.AgentInterface;
import io.a2a.spec.Task;
import io.a2a.spec.TaskIdParams;
import io.a2a.spec.TaskQueryParams;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ServerTest
class ComplexAgentMainTest {
    private static final WorkspaceAssistantExecutor EXECUTOR = ComplexAgentMain.createExecutor();

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final WebServer server;

    ComplexAgentMainTest(WebServer server) {
        this.server = server;
    }

    @SetUpFeatures
    static List<? extends ServerFeature> features() {
        return List.of(ComplexAgentMain.serverFeature(EXECUTOR));
    }

    @BeforeEach
    void resetExecutor() {
        EXECUTOR.reset();
    }

    @Test
    void shouldCreateA2aFeatureForComplexServer() {
        A2AServerFeature feature = ComplexAgentMain.serverFeature();

        assertNotNull(feature);
    }

    @Test
    void shouldExposeComplexAgentCardCapabilities() throws Exception {
        URI baseUri = baseUri();
        var card = A2A.getAgentCard(baseUri.toString());

        assertEquals("workspace-assistant", card.name());
        assertTrue(card.capabilities().streaming());
        assertTrue(card.capabilities().stateTransitionHistory());
        assertFalse(card.capabilities().pushNotifications());
        assertEquals(3, card.skills().size());
        assertEquals(baseUri.resolve("/a2a").toString(), card.url());
    }

    @Test
    void shouldExposeHttpJsonBinding() throws Exception {
        JsonObject agentCard = getJson("/.well-known/agent-card.json");
        JsonObject sendResponse = postJson("/a2a/message:send", """
                {
                  "message": {
                    "messageId": "msg-http",
                    "role": "user",
                    "parts": [{"text": "plan: Build a delivery roadmap"}]
                  }
                }
                """);

        assertEquals("workspace-assistant", agentCard.getString("name"));
        assertTrue(sendResponse.getJsonObject("task").getString("id").startsWith("task-"));
    }

    @Test
    void shouldExposeGrpcBinding() throws Exception {
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", baseUri().getPort())
                .usePlaintext()
                .build();
        try {
            A2AServiceGrpc.A2AServiceBlockingStub stub = A2AServiceGrpc.newBlockingStub(channel);
            io.helidon.extensions.a2a.grpc.AgentCard agentCard = stub.getAgentCard(GetAgentCardRequest.getDefaultInstance());
            io.helidon.extensions.a2a.grpc.Task task = stub.sendMessage(SendMessageRequest.newBuilder()
                                                             .setRequest(Message.newBuilder()
                                                                                 .setMessageId("msg-grpc")
                                                                                 .setRole(Role.ROLE_USER)
                                                                                 .addContent(Part.newBuilder()
                                                                                                     .setText("review: Verify the release checklist")
                                                                                                     .build())
                                                                                 .build())
                                                             .setConfiguration(SendMessageConfiguration.getDefaultInstance())
                                                             .build())
                    .getTask();
            io.helidon.extensions.a2a.grpc.Task resolvedTask = stub.getTask(GetTaskRequest.newBuilder().setName(task.getId()).build());

            assertEquals("workspace-assistant", agentCard.getName());
            assertEquals("GRPC", agentCard.getPreferredTransport());
            assertEquals(io.helidon.extensions.a2a.grpc.TaskState.TASK_STATE_COMPLETED, resolvedTask.getStatus().getState());
        } finally {
            channel.shutdownNow();
            channel.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    @Test
    void shouldSendAndGetTaskThroughOfficialJavaClient() throws Exception {
        CountDownLatch submitLatch = EXECUTOR.expectSubmit();
        URI baseUri = baseUri();
        Client client = client(baseUri);
        try {
            client.sendMessage(userMessage("msg-plan", "plan: Build a delivery roadmap"));

            await(submitLatch);
            assertEquals(3, EXECUTOR.listTasks().size());
            assertNotNull(EXECUTOR.latestTask());
            assertEquals(A2ATaskState.COMPLETED, EXECUTOR.latestTask().status().state());
            assertTrue(EXECUTOR.latestTask().artifacts().size() >= 1);

            Task reviewTask = client.getTask(new TaskQueryParams("task-review-template"));
            assertEquals("task-review-template", reviewTask.getId());
            assertEquals(2, reviewTask.getHistory().size());
        } finally {
            client.close();
        }
    }

    @Test
    void shouldCancelSeededTaskThroughOfficialJavaClient() throws Exception {
        URI baseUri = baseUri();
        Client client = client(baseUri);
        try {
            Task canceledTask = client.cancelTask(new TaskIdParams("task-plan-backlog"));

            assertEquals(io.a2a.spec.TaskState.CANCELED, canceledTask.getStatus().state());
        } finally {
            client.close();
        }
    }

    @Test
    void shouldStreamAndResubscribeThroughOfficialJavaClient() throws Exception {
        CountDownLatch streamingLatch = EXECUTOR.expectStreamingSubmit();
        CountDownLatch subscribeLatch = EXECUTOR.expectSubscribe();
        URI baseUri = baseUri();
        Client client = streamingClient(baseUri, (event, card) -> {
        }, ignored -> {
        });
        try {
            client.sendMessage(userMessage("msg-review", "review: Verify the release checklist"),
                               List.of((event, card) -> {
                               }),
                               ignored -> {
                               });
            await(streamingLatch);
            assertNotNull(EXECUTOR.lastStreamingTaskId());
            assertTrue(EXECUTOR.lastStreamingEventCount() >= 4);

            client.resubscribe(new TaskIdParams("task-review-template"));
            await(subscribeLatch);
            assertEquals("task-review-template", EXECUTOR.lastSubscribedTaskId());
            assertTrue(EXECUTOR.lastSubscribedEventCount() >= 4);
        } finally {
            client.close();
        }
    }

    private static Client client(URI baseUri) throws Exception {
        return Client.builder(jsonRpcCard(baseUri))
                .withTransport(JSONRPCTransport.class, new JSONRPCTransportConfig())
                .build();
    }

    private static Client streamingClient(URI baseUri,
                                          java.util.function.BiConsumer<ClientEvent, AgentCard> consumer,
                                          java.util.function.Consumer<Throwable> errorHandler) throws Exception {
        var card = jsonRpcCard(baseUri);
        ClientConfig config = ClientConfig.builder()
                .setStreaming(true)
                .build();
        var builder = Client.builder(card)
                .clientConfig(config)
                .withTransport(JSONRPCTransport.class, new JSONRPCTransportConfig());
        if (consumer != null) {
            builder.addConsumer(consumer);
        }
        if (errorHandler != null) {
            builder.streamingErrorHandler(errorHandler);
        }
        return builder.build();
    }

    private static io.a2a.spec.Message userMessage(String messageId, String text) {
        return new io.a2a.spec.Message(io.a2a.spec.Message.Role.USER,
                                       List.of(new io.a2a.spec.TextPart(text)),
                                       messageId,
                                       null,
                                       null,
                                       List.of(),
                                       Map.of(),
                                       List.of());
    }

    private static AgentCard jsonRpcCard(URI baseUri) throws Exception {
        AgentCard discovered = A2A.getAgentCard(baseUri.toString());
        return new AgentCard(discovered.name(),
                             discovered.description(),
                             baseUri.resolve("/a2a").toString(),
                             discovered.provider(),
                             discovered.version(),
                             discovered.documentationUrl(),
                             discovered.capabilities(),
                             discovered.defaultInputModes(),
                             discovered.defaultOutputModes(),
                             discovered.skills(),
                             discovered.supportsAuthenticatedExtendedCard(),
                             discovered.securitySchemes(),
                             discovered.security(),
                             discovered.iconUrl(),
                             List.of(new AgentInterface(baseUri.resolve("/a2a").toString(), "JSONRPC")),
                             "JSONRPC",
                             discovered.protocolVersion(),
                             discovered.signatures());
    }

    private static void await(CountDownLatch latch) throws InterruptedException {
        assertTrue(latch.await(5, TimeUnit.SECONDS), "timed out waiting for server-side interaction");
    }

    private JsonObject getJson(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(baseUri().resolve(path))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        try (var reader = Json.createReader(new StringReader(response.body()))) {
            return reader.readObject();
        }
    }

    private JsonObject postJson(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(baseUri().resolve(path))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        try (var reader = Json.createReader(new StringReader(response.body()))) {
            return reader.readObject();
        }
    }

    private URI baseUri() {
        return ComplexAgentMain.baseUri(server.port());
    }
}
