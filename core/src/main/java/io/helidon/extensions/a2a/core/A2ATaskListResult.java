package io.helidon.extensions.a2a.core;

import java.util.List;
import java.util.Objects;

import io.helidon.extensions.a2a.model.A2ATask;

public record A2ATaskListResult(List<A2ATask> tasks,
                                String nextCursor) {
    /** Creates a new instance. */
    public A2ATaskListResult {
        Objects.requireNonNull(tasks, "tasks must not be null");
        tasks = List.copyOf(tasks);
    }
}
