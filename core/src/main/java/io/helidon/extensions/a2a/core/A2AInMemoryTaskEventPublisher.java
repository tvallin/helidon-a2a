package io.helidon.extensions.a2a.core;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import io.helidon.extensions.a2a.model.A2AStreamingEvent;

public final class A2AInMemoryTaskEventPublisher implements A2ATaskEventPublisher {
    private final ConcurrentMap<String, CopyOnWriteArrayList<A2AStreamingEvent>> history = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, CopyOnWriteArrayList<Consumer<A2AStreamingEvent>>> subscribers =
            new ConcurrentHashMap<>();

    @Override
    public void publish(A2AStreamingEvent event) {
        Objects.requireNonNull(event, "event must not be null");
        history.computeIfAbsent(event.taskId(), ignored -> new CopyOnWriteArrayList<>())
                .add(event);
        subscribers.getOrDefault(event.taskId(), new CopyOnWriteArrayList<>())
                .forEach(consumer -> consumer.accept(event));
    }

    @Override
    public void subscribe(String taskId, Consumer<A2AStreamingEvent> consumer) {
        Objects.requireNonNull(taskId, "taskId must not be null");
        Objects.requireNonNull(consumer, "consumer must not be null");
        subscribers.computeIfAbsent(taskId, ignored -> new CopyOnWriteArrayList<>())
                .add(consumer);
    }

    @Override
    public List<A2AStreamingEvent> history(String taskId) {
        Objects.requireNonNull(taskId, "taskId must not be null");
        return List.copyOf(history.getOrDefault(taskId, new CopyOnWriteArrayList<>()));
    }
}
