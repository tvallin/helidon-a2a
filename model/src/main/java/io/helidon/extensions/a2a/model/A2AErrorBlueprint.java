package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

/**
 * Protocol error object.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2AErrorSupport.class)
interface A2AErrorBlueprint {
    /**
     * Protocol-specific error code.
     *
     * @return error code
     */
    int code();

    /**
     * Human-readable error message.
     *
     * @return error message
     */
    String message();
}
