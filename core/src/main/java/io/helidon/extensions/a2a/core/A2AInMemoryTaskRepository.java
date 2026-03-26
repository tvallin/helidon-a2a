package io.helidon.extensions.a2a.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import io.helidon.extensions.a2a.model.A2ATask;

public final class A2AInMemoryTaskRepository implements A2ATaskRepository {
    private final ConcurrentMap<String, A2ATask> tasks = new ConcurrentHashMap<>();

    @Override
    public A2ATask save(A2ATask task) {
        Objects.requireNonNull(task, "task must not be null");
        tasks.put(task.taskId(), task);
        return task;
    }

    @Override
    public Optional<A2ATask> findById(String taskId) {
        Objects.requireNonNull(taskId, "taskId must not be null");
        return Optional.ofNullable(tasks.get(taskId));
    }

    @Override
    public List<A2ATask> list() {
        return List.copyOf(new ArrayList<>(tasks.values()));
    }
}
