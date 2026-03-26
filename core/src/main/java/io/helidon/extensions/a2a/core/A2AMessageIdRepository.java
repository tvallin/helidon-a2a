package io.helidon.extensions.a2a.core;

import java.util.Optional;

/**
 * Repository mapping message identifiers to task identifiers.
 */
public interface A2AMessageIdRepository {
    /**
     * Resolves the task identifier for a message.
     *
     * @param messageId message identifier
     * @return associated task identifier when present
     */
    Optional<String> taskId(String messageId);

    /**
     * Registers a message-to-task mapping.
     *
     * @param messageId message identifier
     * @param taskId task identifier
     * @return {@code true} when the mapping was added
     */
    boolean register(String messageId, String taskId);
}
