package io.helidon.extensions.a2a.core;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import io.helidon.extensions.a2a.model.A2ATaskState;

public final class A2ATaskStateTransitions {
    private static final Map<A2ATaskState, Set<A2ATaskState>> ALLOWED = new EnumMap<>(A2ATaskState.class);

    static {
        ALLOWED.put(A2ATaskState.SUBMITTED,
                    EnumSet.of(A2ATaskState.SUBMITTED,
                               A2ATaskState.WORKING,
                               A2ATaskState.INPUT_REQUIRED,
                               A2ATaskState.AUTH_REQUIRED,
                               A2ATaskState.COMPLETED,
                               A2ATaskState.CANCELED,
                               A2ATaskState.FAILED,
                               A2ATaskState.REJECTED));
        ALLOWED.put(A2ATaskState.WORKING,
                    EnumSet.of(A2ATaskState.WORKING,
                               A2ATaskState.INPUT_REQUIRED,
                               A2ATaskState.AUTH_REQUIRED,
                               A2ATaskState.COMPLETED,
                               A2ATaskState.CANCELED,
                               A2ATaskState.FAILED));
        ALLOWED.put(A2ATaskState.INPUT_REQUIRED,
                    EnumSet.of(A2ATaskState.INPUT_REQUIRED,
                               A2ATaskState.WORKING,
                               A2ATaskState.CANCELED,
                               A2ATaskState.FAILED));
        ALLOWED.put(A2ATaskState.AUTH_REQUIRED,
                    EnumSet.of(A2ATaskState.AUTH_REQUIRED,
                               A2ATaskState.WORKING,
                               A2ATaskState.CANCELED,
                               A2ATaskState.FAILED));
        ALLOWED.put(A2ATaskState.COMPLETED, EnumSet.of(A2ATaskState.COMPLETED));
        ALLOWED.put(A2ATaskState.CANCELED, EnumSet.of(A2ATaskState.CANCELED));
        ALLOWED.put(A2ATaskState.FAILED, EnumSet.of(A2ATaskState.FAILED));
        ALLOWED.put(A2ATaskState.REJECTED, EnumSet.of(A2ATaskState.REJECTED));
    }

    private A2ATaskStateTransitions() {
    }

    /**
     * Whether a task can transition between two states.
     *
     * @param from current task state
     * @param to requested task state
     * @return {@code true} when the transition is allowed
     */
    public static boolean canTransition(A2ATaskState from, A2ATaskState to) {
        Objects.requireNonNull(from, "from must not be null");
        Objects.requireNonNull(to, "to must not be null");
        return ALLOWED.getOrDefault(from, Set.of()).contains(to);
    }

    /**
     * Validates a state transition.
     *
     * @param from current task state
     * @param to requested task state
     */
    public static void requireTransition(A2ATaskState from, A2ATaskState to) {
        if (!canTransition(from, to)) {
            throw new IllegalArgumentException("Invalid task transition: " + from + " -> " + to);
        }
    }
}
