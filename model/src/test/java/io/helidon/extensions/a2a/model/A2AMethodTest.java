package io.helidon.extensions.a2a.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class A2AMethodTest {
    @Test
    void shouldResolveSupportedWireNamesAndStreamingRequirements() {
        assertEquals(A2AMethod.SEND_MESSAGE, A2AMethod.fromWireName("message/send"));
        assertEquals(A2AMethod.SEND_STREAMING_MESSAGE, A2AMethod.fromWireName("message/stream"));
        assertEquals(A2AMethod.GET_TASK, A2AMethod.fromWireName("tasks/get"));
        assertEquals(A2AMethod.LIST_TASKS, A2AMethod.fromWireName("tasks/list"));
        assertEquals(A2AMethod.CANCEL_TASK, A2AMethod.fromWireName("tasks/cancel"));
        assertEquals(A2AMethod.SUBSCRIBE_TO_TASK, A2AMethod.fromWireName("tasks/subscribe"));

        assertTrue(A2AMethod.SEND_STREAMING_MESSAGE.requiresStreaming());
        assertTrue(A2AMethod.SUBSCRIBE_TO_TASK.requiresStreaming());
        assertFalse(A2AMethod.SEND_MESSAGE.requiresStreaming());
        assertFalse(A2AMethod.GET_TASK.requiresStreaming());
        assertFalse(A2AMethod.LIST_TASKS.requiresStreaming());
        assertFalse(A2AMethod.CANCEL_TASK.requiresStreaming());
    }

    @Test
    void shouldRejectUnknownWireName() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                         () -> A2AMethod.fromWireName("tasks/unknown"));

        assertEquals("Unsupported method: tasks/unknown", exception.getMessage());
    }
}
