package io.helidon.extensions.a2a.core;

import io.helidon.extensions.a2a.model.A2ATaskState;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class A2ATaskStateTransitionsTest {
    @Test
    void shouldAllowWorkingToCompleted() {
        assertTrue(A2ATaskStateTransitions.canTransition(A2ATaskState.WORKING, A2ATaskState.COMPLETED));
    }

    @Test
    void shouldRejectCompletedToWorking() {
        assertFalse(A2ATaskStateTransitions.canTransition(A2ATaskState.COMPLETED, A2ATaskState.WORKING));
        assertThrows(IllegalArgumentException.class,
                     () -> A2ATaskStateTransitions.requireTransition(A2ATaskState.COMPLETED, A2ATaskState.WORKING));
    }
}
