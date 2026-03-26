package io.helidon.extensions.a2a.core;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class A2AInMemoryMessageIdRepository implements A2AMessageIdRepository {
    private final Map<String, String> taskIdsByMessageId = new ConcurrentHashMap<>();

    @Override
    public Optional<String> taskId(String messageId) {
        Objects.requireNonNull(messageId, "messageId must not be null");
        return Optional.ofNullable(taskIdsByMessageId.get(messageId));
    }

    @Override
    public boolean register(String messageId, String taskId) {
        Objects.requireNonNull(messageId, "messageId must not be null");
        Objects.requireNonNull(taskId, "taskId must not be null");
        return taskIdsByMessageId.putIfAbsent(messageId, taskId) == null;
    }
}
