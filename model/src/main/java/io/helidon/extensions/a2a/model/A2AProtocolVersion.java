package io.helidon.extensions.a2a.model;

/**
 * Supported A2A protocol versions.
 */
public final class A2AProtocolVersion {
    /**
     * A2A protocol version 1.0.
     */
    public static final String V1 = "1.0";

    private A2AProtocolVersion() {
    }

    /**
     * Whether the provided protocol version is supported.
     *
     * @param version protocol version to test
     * @return {@code true} when the version is supported
     */
    public static boolean isSupported(String version) {
        return V1.equals(version);
    }

    /**
     * Validates a protocol version.
     *
     * @param version protocol version to validate
     * @return validated protocol version
     */
    public static String requireSupported(String version) {
        String candidate = A2AValidationSupport.requireNotBlank(version, "protocolVersion");
        if (!isSupported(candidate)) {
            throw new IllegalArgumentException("Unsupported protocolVersion: " + candidate);
        }
        return candidate;
    }
}
