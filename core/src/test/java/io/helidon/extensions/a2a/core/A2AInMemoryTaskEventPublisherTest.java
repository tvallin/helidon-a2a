package io.helidon.extensions.a2a.core;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import io.helidon.extensions.a2a.model.A2AArtifact;
import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2AStreamingEvent;
import io.helidon.extensions.a2a.model.A2ATaskArtifactUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATaskCompletedEvent;
import io.helidon.extensions.a2a.model.A2ATaskState;
import io.helidon.extensions.a2a.model.A2ATaskStatus;
import io.helidon.extensions.a2a.model.A2ATaskStatusUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATextPart;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class A2AInMemoryTaskEventPublisherTest {
    @Test
    void shouldKeepPublishedHistory() {
        A2AInMemoryTaskEventPublisher publisher = new A2AInMemoryTaskEventPublisher();
        A2AStreamingEvent first = A2ATaskStatusUpdateEvent.create("task-1", status(A2ATaskState.SUBMITTED));
        A2AStreamingEvent second = A2ATaskCompletedEvent.create("task-1", status(A2ATaskState.COMPLETED));

        publisher.publish(first);
        publisher.publish(second);

        assertEquals(List.of(first, second), publisher.history("task-1"));
    }

    @Test
    void shouldNotifySubscribersOfFutureEvents() {
        A2AInMemoryTaskEventPublisher publisher = new A2AInMemoryTaskEventPublisher();
        List<A2AStreamingEvent> received = new ArrayList<>();

        publisher.subscribe("task-1", received::add);
        publisher.publish(A2ATaskStatusUpdateEvent.create("task-1", status(A2ATaskState.WORKING)));
        publisher.publish(A2ATaskArtifactUpdateEvent.create("task-1",
                                                      A2AArtifact.create("artifact-1",
                                                                         "response.txt",
                                                                         "text/plain",
                                                                         List.of(A2ATextPart.create("hello")))));

        assertEquals(2, received.size());
    }

    @Test
    void shouldReturnEmptyHistoryForUnknownTask() {
        assertTrue(new A2AInMemoryTaskEventPublisher().history("missing").isEmpty());
    }

    private static A2ATaskStatus status(A2ATaskState state) {
        return A2ATaskStatus.create(state,
                              A2AMessage.create("msg-1",
                                          A2AMessageRole.AGENT,
                                          List.of(A2ATextPart.create("hello")),
                                          "task-1",
                                          "task-1"),
                              Instant.parse("2026-03-24T10:00:00Z"));
    }
}
