package io.helidon.extensions.a2a.core;

import java.util.List;
import java.util.Optional;

import io.helidon.extensions.a2a.model.A2ATask;

/**
 * Repository of task snapshots.
 */
public interface A2ATaskRepository {
    /**
     * Saves a task snapshot.
     *
     * @param task task to persist
     * @return persisted task
     */
    A2ATask save(A2ATask task);

    /**
     * Finds a task by identifier.
     *
     * @param taskId task identifier
     * @return matching task when present
     */
    Optional<A2ATask> findById(String taskId);

    /**
     * Lists all known tasks.
     *
     * @return immutable task list
     */
    List<A2ATask> list();
}
