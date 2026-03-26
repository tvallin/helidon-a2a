package io.helidon.extensions.a2a.model;

/**
 * Task lifecycle states.
 */
public enum A2ATaskState {
    /**
     * Task has been accepted and queued.
     */
    SUBMITTED,
    /**
     * Task is actively executing.
     */
    WORKING,
    /**
     * Task is waiting for additional input.
     */
    INPUT_REQUIRED,
    /**
     * Task is waiting for authentication.
     */
    AUTH_REQUIRED,
    /**
     * Task completed successfully.
     */
    COMPLETED,
    /**
     * Task was canceled.
     */
    CANCELED,
    /**
     * Task failed.
     */
    FAILED,
    /**
     * Task was rejected.
     */
    REJECTED
}
