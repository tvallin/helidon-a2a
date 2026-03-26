package io.helidon.extensions.a2a.model;

import java.util.List;

import io.helidon.builder.api.Option;
import io.helidon.builder.api.Prototype;

/**
 * Task snapshot returned by the protocol.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2ATaskSupport.class)
interface A2ATaskBlueprint {
    /**
     * Stable task identifier.
     *
     * @return task identifier
     */
    String taskId();

    /**
     * Context identifier shared across related messages and tasks.
     *
     * @return context identifier
     */
    String contextId();

    /**
     * Current task status.
     *
     * @return task status
     */
    A2ATaskStatus status();

    /**
     * Artifacts produced by the task.
     *
     * @return task artifacts
     */
    @Option.Singular
    List<A2AArtifact> artifacts();

    /**
     * Ordered message history for the task.
     *
     * @return task message history
     */
    @Option.Singular
    List<A2AMessage> history();
}
