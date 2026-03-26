package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

/**
 * Task-query request payload.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2ATaskQueryRequestSupport.class)
interface A2ATaskQueryRequestBlueprint {
    /**
     * Identifier of the requested task.
     *
     * @return task identifier
     */
    String taskId();
}
