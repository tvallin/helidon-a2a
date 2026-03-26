package io.helidon.extensions.a2a.core;

import java.time.Instant;
import java.util.List;

import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2ATask;
import io.helidon.extensions.a2a.model.A2ATaskState;
import io.helidon.extensions.a2a.model.A2ATaskStatus;
import io.helidon.extensions.a2a.model.A2ATextPart;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

class A2AInMemoryTaskRepositoryTest {
    @Test
    void shouldStoreAndFindTasks() {
        A2AInMemoryTaskRepository repository = new A2AInMemoryTaskRepository();
        A2ATask task = task("task-1");

        A2ATask saved = repository.save(task);

        assertSame(task, saved);
        assertEquals(task, repository.findById("task-1").orElseThrow());
    }

    @Test
    void shouldListSavedTasks() {
        A2AInMemoryTaskRepository repository = new A2AInMemoryTaskRepository();
        A2ATask first = task("task-1");
        A2ATask second = task("task-2");

        repository.save(first);
        repository.save(second);

        assertEquals(List.of(first, second), repository.list().stream().sorted((left, right) -> left.taskId().compareTo(right.taskId())).toList());
    }

    @Test
    void shouldReturnEmptyForUnknownTask() {
        assertFalse(new A2AInMemoryTaskRepository().findById("missing").isPresent());
    }

    private static A2ATask task(String taskId) {
        A2AMessage message = A2AMessage.create("msg-" + taskId,
                                      A2AMessageRole.USER,
                                      List.of(A2ATextPart.create("hello")),
                                      taskId,
                                      taskId);
        return A2ATask.create(taskId,
                        taskId,
                        A2ATaskStatus.create(A2ATaskState.SUBMITTED, message, Instant.parse("2026-03-24T10:00:00Z")),
                        List.of(),
                        List.of(message));
    }
}
