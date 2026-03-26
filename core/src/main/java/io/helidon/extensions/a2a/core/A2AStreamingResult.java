package io.helidon.extensions.a2a.core;

import java.util.Objects;

import io.helidon.extensions.a2a.model.A2AStreamingEvent;

public record A2AStreamingResult(A2AStreamingEvent event) {
    /** Creates a new instance. */
    public A2AStreamingResult {
        Objects.requireNonNull(event, "event must not be null");
    }
}
