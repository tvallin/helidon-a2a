package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

/**
 * Plain-text message or artifact part.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2ATextPartSupport.class)
interface A2ATextPartBlueprint extends A2APart {
    /**
     * Text payload carried by the part.
     *
     * @return text payload
     */
    String text();

    /**
     * Constant part kind for text payloads.
     *
     * @return the literal value {@code text}
     */
    @Override
    default String kind() {
        return "text";
    }
}
