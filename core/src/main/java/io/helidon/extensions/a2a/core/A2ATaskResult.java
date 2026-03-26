package io.helidon.extensions.a2a.core;

import java.util.Objects;

import io.helidon.extensions.a2a.model.A2ATask;

public record A2ATaskResult(A2ATask task) {
    /** Creates a new instance. */
    public A2ATaskResult {
        Objects.requireNonNull(task, "task must not be null");
    }
}
