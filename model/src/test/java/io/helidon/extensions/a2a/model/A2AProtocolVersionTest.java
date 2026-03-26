package io.helidon.extensions.a2a.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class A2AProtocolVersionTest {
    @Test
    void shouldRecognizeSupportedVersion() {
        assertTrue(A2AProtocolVersion.isSupported("1.0"));
        assertFalse(A2AProtocolVersion.isSupported("0.9"));
    }

    @Test
    void shouldRejectUnsupportedVersion() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                         () -> A2AProtocolVersion.requireSupported("0.9"));

        assertEquals("Unsupported protocolVersion: 0.9", exception.getMessage());
    }
}
