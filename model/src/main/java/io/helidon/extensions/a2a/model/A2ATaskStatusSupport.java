package io.helidon.extensions.a2a.model;

import java.time.Instant;
import java.util.Objects;

import io.helidon.builder.api.Prototype;

final class A2ATaskStatusSupport {
    private A2ATaskStatusSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2ATaskStatus create(A2ATaskState state, A2AMessage message, Instant timestamp) {
        Objects.requireNonNull(state, "state must not be null");
        Objects.requireNonNull(timestamp, "timestamp must not be null");
        A2ATaskStatus.Builder builder = A2ATaskStatus.builder()
                .state(state)
                .timestamp(timestamp);
        if (message != null) {
            builder.message(message);
        }
        return builder.build();
    }
}
