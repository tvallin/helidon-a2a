package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

/**
 * Task-cancel request payload.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2ATaskCancelRequestSupport.class)
interface A2ATaskCancelRequestBlueprint {
    /**
     * Identifier of the task to cancel.
     *
     * @return task identifier
     */
    String taskId();
}
