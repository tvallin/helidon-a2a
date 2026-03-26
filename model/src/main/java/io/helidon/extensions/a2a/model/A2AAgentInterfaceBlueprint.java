package io.helidon.extensions.a2a.model;

import java.net.URI;

import io.helidon.builder.api.Prototype;

/**
 * Transport-specific agent interface entry.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2AAgentInterfaceSupport.class)
interface A2AAgentInterfaceBlueprint {
    /**
     * Endpoint URL for the interface.
     *
     * @return interface URL
     */
    URI url();

    /**
     * Transport implemented by the interface.
     *
     * @return transport
     */
    A2ATransport transport();
}
