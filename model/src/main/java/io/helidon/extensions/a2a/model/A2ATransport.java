package io.helidon.extensions.a2a.model;

/**
 * Supported A2A transports.
 */
public enum A2ATransport {
    /**
     * JSON-RPC transport.
     */
    JSON_RPC("JSONRPC"),

    /**
     * HTTP+JSON transport.
     */
    HTTP_JSON("HTTP+JSON"),

    /**
     * gRPC transport.
     */
    GRPC("GRPC");

    private final String wireName;

    A2ATransport(String wireName) {
        this.wireName = wireName;
    }

    /**
     * Returns the wire-level transport name.
     *
     * @return wire-level transport name
     */
    public String wireName() {
        return wireName;
    }

    /**
     * Validates a transport value.
     *
     * @param transport transport value to validate
     * @return validated transport value
     */
    public static A2ATransport requireSupported(A2ATransport transport) {
        if (transport == null) {
            throw new NullPointerException("transport must not be null");
        }
        return transport;
    }

    @Override
    public String toString() {
        return wireName;
    }
}
