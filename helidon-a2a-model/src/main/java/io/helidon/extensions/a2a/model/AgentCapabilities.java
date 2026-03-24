package io.helidon.extensions.a2a.model;

public record AgentCapabilities(boolean streaming,
                                boolean pushNotifications,
                                boolean stateTransitionHistory) {
}
