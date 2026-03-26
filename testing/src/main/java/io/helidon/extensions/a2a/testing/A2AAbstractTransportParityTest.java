package io.helidon.extensions.a2a.testing;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

public abstract class A2AAbstractTransportParityTest {
    /**
     * Returns the transport name expected in the exposed agent card.
     *
     * @return expected transport name
     */
    protected abstract String expectedTransport();

    /**
     * Returns the shared fixture executor.
     *
     * @return fixture executor
     */
    protected abstract A2ATransportParityFixtureExecutor fixtureExecutor();

    protected abstract A2ATransportParityBinding binding() throws Exception;

    @BeforeEach
    void resetFixtureExecutor() {
        fixtureExecutor().reset();
    }

    @Test
    void shouldExposeTransportSpecificAgentCard() throws Exception {
        try (A2ATransportParityBinding binding = binding()) {
            A2ATransportParityObservedAgentCard agentCard = binding.getAgentCard();

            assertEquals("basic-agent", agentCard.name());
            assertEquals(expectedTransport(), agentCard.preferredTransport());
            assertTrue(agentCard.streaming());
            assertFalse(agentCard.pushNotifications());
            assertTrue(agentCard.skillIds().contains("basic-agent"));
            assertFalse(agentCard.additionalTransports().contains(expectedTransport()));
            assertTrue(agentCard.additionalTransports().isEmpty()
                    || agentCard.additionalTransports().contains("JSONRPC")
                    || agentCard.additionalTransports().contains("HTTP+JSON")
                    || agentCard.additionalTransports().contains("GRPC"));
        }
    }

    @Test
    void shouldSendMessageAndGetTask() throws Exception {
        CountDownLatch submitLatch = fixtureExecutor().expectSubmit();
        try (A2ATransportParityBinding binding = binding()) {
            A2ATransportParityObservedTask sendTask = binding.sendMessage("msg-send", "hello");

            await(submitLatch);
            A2ATransportParityObservedTask resolvedTask = binding.getTask(sendTask.id());

            assertEquals("task-msg-send", sendTask.id());
            assertEquals("ctx-msg-send", sendTask.contextId());
            assertEquals("completed", resolvedTask.state());
            assertEquals("msg-send", resolvedTask.firstHistoryMessageId());
            assertEquals("hello", resolvedTask.firstHistoryText());
            assertEquals("Echo: hello", resolvedTask.firstArtifactText());
        }
    }

    @Test
    void shouldCancelTask() throws Exception {
        try (A2ATransportParityBinding binding = binding()) {
            A2ATransportParityObservedTask canceledTask = binding.cancelTask("task-open");

            assertEquals("task-open", canceledTask.id());
            assertEquals("canceled", canceledTask.state());
        }
    }

    @Test
    void shouldStreamMessage() throws Exception {
        CountDownLatch streamingLatch = fixtureExecutor().expectStreamingSubmit();
        try (A2ATransportParityBinding binding = binding()) {
            A2ATransportParityObservedStream stream = binding.sendStreamingMessage("msg-stream", "stream");

            await(streamingLatch);
            assertTrue(stream.hasTask() || stream.hasStatusUpdate());
            assertTrue(stream.hasStatusUpdate());
            assertTrue(stream.hasArtifactUpdate());
            assertTrue(stream.hasFinalStatusUpdate());
            assertEquals("task-msg-stream", fixtureExecutor().lastStreamingTaskId());
            assertTrue(fixtureExecutor().lastStreamingEventCount() >= 4);
        }
    }

    @Test
    void shouldSubscribeToTask() throws Exception {
        CountDownLatch subscribeLatch = fixtureExecutor().expectSubscribe();
        try (A2ATransportParityBinding binding = binding()) {
            A2ATransportParityObservedStream stream = binding.subscribeToTask("task-live");

            await(subscribeLatch);
            assertTrue(stream.hasTask() || stream.hasStatusUpdate());
            assertTrue(stream.hasStatusUpdate());
            assertTrue(stream.hasArtifactUpdate());
            assertEquals("task-live", fixtureExecutor().lastSubscribedTaskId());
            assertTrue(fixtureExecutor().lastSubscribedEventCount() >= 3);
        }
    }

    @Test
    void shouldMapUnknownTaskErrors() throws Exception {
        try (A2ATransportParityBinding binding = binding()) {
            A2ATransportParityObservedError error = binding.unknownTaskError();

            assertEquals("NOT_FOUND", error.category());
            assertTrue(error.message().contains("Unknown taskId: missing-task"));
        }
    }

    @Test
    void shouldListTasksWhenSupported() throws Exception {
        try (A2ATransportParityBinding binding = binding()) {
            assumeTrue(binding.supportsListTasks());

            A2ATransportParityObservedList firstPage = binding.listTasks(1, null);
            assertEquals(1, firstPage.tasks().size());
            assertEquals("task-1", firstPage.tasks().getFirst().id());
            assertEquals("task-1", firstPage.nextCursor());

            A2ATransportParityObservedList secondPage = binding.listTasks(1, firstPage.nextCursor());
            assertEquals(1, secondPage.tasks().size());
            assertEquals("task-2", secondPage.tasks().getFirst().id());
        }
    }

    @Test
    void shouldResubscribeWhenSupported() throws Exception {
        CountDownLatch subscribeLatch = fixtureExecutor().expectSubscribe();
        try (A2ATransportParityBinding binding = binding()) {
            assumeTrue(binding.supportsResubscribe());

            A2ATransportParityObservedStream stream = binding.resubscribeToTask("task-replay");

            await(subscribeLatch);
            assertTrue(stream.hasStatusUpdate());
            assertTrue(stream.hasArtifactUpdate());
            assertTrue(stream.hasFinalStatusUpdate());
            assertEquals("task-replay", fixtureExecutor().lastSubscribedTaskId());
            assertTrue(fixtureExecutor().lastSubscribedEventCount() >= 4);
        }
    }

    @Test
    void shouldRejectInvalidMessagesWhenProbeSupported() throws Exception {
        try (A2ATransportParityBinding binding = binding()) {
            assumeTrue(binding.supportsInvalidMessageProbe());

            A2ATransportParityObservedError error = binding.invalidMessageError();
            assertEquals("INVALID_ARGUMENT", error.category());
            assertTrue(error.message().contains("message"));
        }
    }

    @Test
    void shouldRejectUnsupportedPushNotificationsWhenProbeSupported() throws Exception {
        try (A2ATransportParityBinding binding = binding()) {
            assumeTrue(binding.supportsPushNotificationProbe());

            A2ATransportParityObservedError error = binding.unsupportedPushNotificationError();
            assertEquals("UNIMPLEMENTED", error.category());
            assertFalse(error.message().isBlank());
        }
    }

    private static void await(CountDownLatch latch) throws InterruptedException {
        assertTrue(latch.await(5, TimeUnit.SECONDS), "timed out waiting for server-side interaction");
    }
}
