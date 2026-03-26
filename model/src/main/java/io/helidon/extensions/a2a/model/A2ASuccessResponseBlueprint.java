package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

/**
 * Successful protocol response envelope.
 *
 * @param <R> result payload type
 */
@Prototype.Blueprint(decorator = A2ASuccessResponseDecorator.class)
interface A2ASuccessResponseBlueprint<R> {
    /**
     * Identifier of the request that produced the response.
     *
     * @return request identifier
     */
    String requestId();

    /**
     * Method-specific response result.
     *
     * @return response result payload
     */
    R result();
}
