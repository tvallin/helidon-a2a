package io.helidon.extensions.a2a.model;

/**
 * Supported A2A protocol methods.
 */
public enum A2AMethod {
    /**
     * Message send request.
     */
    SEND_MESSAGE("message/send"),
    /**
     * Streaming message request.
     */
    SEND_STREAMING_MESSAGE("message/stream"),
    /**
     * Task lookup request.
     */
    GET_TASK("tasks/get"),
    /**
     * Task listing request.
     */
    LIST_TASKS("tasks/list"),
    /**
     * Task cancellation request.
     */
    CANCEL_TASK("tasks/cancel"),
    /**
     * Task subscription request.
     */
    SUBSCRIBE_TO_TASK("tasks/subscribe");

    private final String wireName;

    /** Creates a new instance. */
    A2AMethod(String wireName) {
        this.wireName = wireName;
    }

    /**
     * Returns the wire-level method name.
     *
     * @return wire-level method name
     */
    public String wireName() {
        return wireName;
    }

    /**
     * Whether the method requires streaming support.
     *
     * @return {@code true} when the method depends on streaming
     */
    public boolean requiresStreaming() {
        return this == SEND_STREAMING_MESSAGE || this == SUBSCRIBE_TO_TASK;
    }

    /**
     * Resolves a method from its wire representation.
     *
     * @param wireName wire-level method name
     * @return resolved method
     */
    public static A2AMethod fromWireName(String wireName) {
        String candidate = A2AValidationSupport.requireNotBlank(wireName, "method");
        for (A2AMethod value : values()) {
            if (value.wireName.equals(candidate)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unsupported method: " + candidate);
    }
}
