package io.helidon.extensions.a2a.model;

import java.util.List;

import io.helidon.builder.api.Option;
import io.helidon.builder.api.Prototype;

/**
 * A2A message exchanged between a user and an agent.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2AMessageSupport.class)
interface A2AMessageBlueprint {
    /**
     * Stable message identifier.
     *
     * @return message identifier
     */
    String messageId();

    /**
     * Role of the message author.
     *
     * @return message role
     */
    A2AMessageRole role();

    /**
     * Ordered content parts of the message.
     *
     * @return message parts
     */
    @Option.Singular
    List<A2APart> parts();

    /**
     * Task identifier associated with the message, when available.
     *
     * @return task identifier or {@code null}
     */
    @Option.DefaultCode("null")
    String taskId();

    /**
     * Conversation or execution context identifier, when available.
     *
     * @return context identifier or {@code null}
     */
    @Option.DefaultCode("null")
    String contextId();
}
