package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

/**
 * Task-subscription request payload.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2ATaskSubscriptionRequestSupport.class)
interface A2ATaskSubscriptionRequestBlueprint {
    /**
     * Identifier of the task to subscribe to.
     *
     * @return task identifier
     */
    String taskId();
}
