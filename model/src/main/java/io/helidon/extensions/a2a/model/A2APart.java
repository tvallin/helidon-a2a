package io.helidon.extensions.a2a.model;

/**
 * Common contract for message or artifact parts.
 */
public interface A2APart {
    /**
     * Part kind identifier.
     *
     * @return kind identifier
     */
    String kind();
}
