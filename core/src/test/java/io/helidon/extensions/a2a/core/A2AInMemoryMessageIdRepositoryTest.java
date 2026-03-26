package io.helidon.extensions.a2a.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class A2AInMemoryMessageIdRepositoryTest {
    @Test
    void shouldPreserveFirstTaskIdForMessageId() {
        A2AInMemoryMessageIdRepository repository = new A2AInMemoryMessageIdRepository();

        assertTrue(repository.register("msg-1", "task-1"));
        assertFalse(repository.register("msg-1", "task-2"));
        assertEquals("task-1", repository.taskId("msg-1").orElseThrow());
    }
}
