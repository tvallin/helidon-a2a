package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

/**
 * Capability flags advertised in an agent card.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2AAgentCapabilitiesSupport.class)
interface A2AAgentCapabilitiesBlueprint {
    /**
     * Whether the agent supports streaming task or message updates.
     *
     * @return {@code true} when streaming is supported
     */
    boolean streaming();

    /**
     * Whether the agent supports push-notification configuration.
     *
     * @return {@code true} when push notifications are supported
     */
    boolean pushNotifications();

    /**
     * Whether the agent exposes state-transition history for tasks.
     *
     * @return {@code true} when state-transition history is supported
     */
    boolean stateTransitionHistory();
}
