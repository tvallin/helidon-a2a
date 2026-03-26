package io.helidon.extensions.a2a.examples.grpc;

import java.util.List;
import java.util.concurrent.TimeUnit;

import io.helidon.extensions.a2a.grpc.A2AServiceGrpc;
import io.helidon.extensions.a2a.grpc.AgentCard;
import io.helidon.extensions.a2a.grpc.GetAgentCardRequest;
import io.helidon.extensions.a2a.grpc.Message;
import io.helidon.extensions.a2a.grpc.Part;
import io.helidon.extensions.a2a.grpc.Role;
import io.helidon.extensions.a2a.grpc.SendMessageConfiguration;
import io.helidon.extensions.a2a.grpc.SendMessageRequest;
import io.helidon.extensions.a2a.grpc.Task;
import io.helidon.extensions.a2a.grpc.TaskState;
import io.helidon.webserver.WebServer;
import io.helidon.webserver.spi.ServerFeature;
import io.helidon.webserver.testing.junit5.ServerTest;
import io.helidon.webserver.testing.junit5.SetUpFeatures;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ServerTest
class GrpcAgentMainTest {
    private final WebServer server;
    private ManagedChannel channel;
    private A2AServiceGrpc.A2AServiceBlockingStub stub;

    GrpcAgentMainTest(WebServer server) {
        this.server = server;
    }

    @BeforeEach
    void openChannel() {
        this.channel = ManagedChannelBuilder.forAddress("localhost", server.port())
                .usePlaintext()
                .build();
        this.stub = A2AServiceGrpc.newBlockingStub(channel);
    }

    @SetUpFeatures
    static List<? extends ServerFeature> features() {
        return List.of(GrpcAgentMain.serverFeature());
    }

    @Test
    void shouldCreateServerWithoutStartingIt() {
        assertNotNull(GrpcAgentMain.createServer(8080));
    }

    @Test
    void shouldExposeGrpcDiscoveryAndSendMessage() throws Exception {
        AgentCard agentCard = stub.getAgentCard(GetAgentCardRequest.getDefaultInstance());
        Task task = stub.sendMessage(SendMessageRequest.newBuilder()
                                                         .setRequest(Message.newBuilder()
                                                                             .setMessageId("msg-grpc")
                                                                             .setRole(Role.ROLE_USER)
                                                                             .addContent(Part.newBuilder()
                                                                                                 .setText("hello")
                                                                                                 .build())
                                                                             .build())
                                                         .setConfiguration(SendMessageConfiguration.getDefaultInstance())
                                                         .build())
                .getTask();

        assertEquals("grpc-agent", agentCard.getName());
        assertEquals("GRPC", agentCard.getPreferredTransport());
        assertEquals(TaskState.TASK_STATE_COMPLETED, task.getStatus().getState());
    }

    @AfterEach
    void closeChannel() throws InterruptedException {
        if (channel != null) {
            channel.shutdownNow();
            channel.awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
