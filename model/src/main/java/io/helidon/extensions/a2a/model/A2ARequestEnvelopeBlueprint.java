package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

/**
 * Protocol request envelope.
 *
 * @param <P> request payload type
 */
@Prototype.Blueprint(decorator = A2ARequestEnvelopeDecorator.class)
interface A2ARequestEnvelopeBlueprint<P> {
    /**
     * Stable request identifier.
     *
     * @return request identifier
     */
    String requestId();

    /**
     * Wire-level protocol method name.
     *
     * @return method name
     */
    String method();

    /**
     * Method-specific request payload.
     *
     * @return request payload
     */
    P params();
}
