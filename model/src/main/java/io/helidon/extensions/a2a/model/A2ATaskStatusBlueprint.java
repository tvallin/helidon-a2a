package io.helidon.extensions.a2a.model;

import java.time.Instant;

import io.helidon.builder.api.Option;
import io.helidon.builder.api.Prototype;

/**
 * Status section of a task snapshot.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2ATaskStatusSupport.class)
interface A2ATaskStatusBlueprint {
    /**
     * Current lifecycle state of the task.
     *
     * @return task state
     */
    A2ATaskState state();

    /**
     * Optional message associated with the status update.
     *
     * @return status message or {@code null}
     */
    @Option.DefaultCode("null")
    A2AMessage message();

    /**
     * Timestamp at which the status was recorded.
     *
     * @return status timestamp
     */
    Instant timestamp();
}
