package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

final class A2AAgentCapabilitiesSupport {
    private A2AAgentCapabilitiesSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2AAgentCapabilities create(boolean streaming,
                                       boolean pushNotifications,
                                       boolean stateTransitionHistory) {
        return A2AAgentCapabilities.builder()
                .streaming(streaming)
                .pushNotifications(pushNotifications)
                .stateTransitionHistory(stateTransitionHistory)
                .build();
    }
}
