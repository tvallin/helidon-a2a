package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

/**
 * Message-send request payload.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2AMessageSendRequestSupport.class)
interface A2AMessageSendRequestBlueprint {
    /**
     * Message submitted by the client.
     *
     * @return request message
     */
    A2AMessage message();
}
