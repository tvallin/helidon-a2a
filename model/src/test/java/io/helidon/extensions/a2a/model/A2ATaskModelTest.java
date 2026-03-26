package io.helidon.extensions.a2a.model;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class A2ATaskModelTest {
    @Test
    void shouldCreateTaskGraph() {
        A2AMessage message = A2AMessage.create("msg-1",
                                      A2AMessageRole.AGENT,
                                      List.of(A2ATextPart.create("done")),
                                      "task-1",
                                      "ctx-1");
        A2AArtifact artifact = A2AArtifact.create("artifact-1",
                                         "response.txt",
                                         "text/plain",
                                         List.of(A2ATextPart.create("payload")));
        A2ATaskStatus status = A2ATaskStatus.create(A2ATaskState.COMPLETED, message, Instant.parse("2026-03-24T10:00:00Z"));
        A2ATask task = A2ATask.create("task-1", "ctx-1", status, List.of(artifact), List.of(message));

        assertEquals("task-1", task.taskId());
        assertEquals(A2ATaskState.COMPLETED, task.status().state());
        assertEquals(1, task.artifacts().size());
        assertEquals(1, task.history().size());
    }

    @Test
    void shouldRejectBlankArtifactName() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                         () -> A2AArtifact.create("artifact-1",
                                                                            " ",
                                                                            "text/plain",
                                                                            List.of(A2ATextPart.create("payload"))));

        assertEquals("name must not be blank", exception.getMessage());
    }

    @Test
    void shouldRejectNullTaskTimestamp() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                                                     () -> A2ATaskStatus.create(A2ATaskState.SUBMITTED, null, null));

        assertEquals("timestamp must not be null", exception.getMessage());
    }
}
