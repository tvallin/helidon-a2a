package io.helidon.extensions.a2a.testing;

import java.util.List;

public record A2ATransportParityObservedAgentCard(String name,
                                               String preferredTransport,
                                               boolean streaming,
                                               boolean pushNotifications,
                                               List<String> skillIds,
                                               List<String> additionalTransports) {
    /** Creates a new instance. */
    public A2ATransportParityObservedAgentCard {
        skillIds = List.copyOf(skillIds);
        additionalTransports = List.copyOf(additionalTransports);
    }
}
