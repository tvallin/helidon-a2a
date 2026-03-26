package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

/**
 * Failed protocol response envelope.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2AErrorResponseSupport.class)
interface A2AErrorResponseBlueprint {
    /**
     * Identifier of the request that produced the error.
     *
     * @return request identifier
     */
    String requestId();

    /**
     * Error payload returned to the client.
     *
     * @return error payload
     */
    A2AError error();
}
