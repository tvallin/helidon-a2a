package io.helidon.extensions.a2a.bootstrap;

import java.util.ArrayList;
import java.util.List;

final class A2ATestTransportRegistrations {
    private static final List<String> REGISTERED_TRANSPORTS = new ArrayList<>();
    private static final List<A2AServerContext> CONTEXTS = new ArrayList<>();
    private static final List<A2AServerRuntime> RUNTIMES = new ArrayList<>();

    private A2ATestTransportRegistrations() {
    }

    static void reset() {
        REGISTERED_TRANSPORTS.clear();
        CONTEXTS.clear();
        RUNTIMES.clear();
    }

    static void record(String transport, A2AServerContext context) {
        REGISTERED_TRANSPORTS.add(transport);
        CONTEXTS.add(context);
        RUNTIMES.add(context.runtime());
    }

    static List<String> registeredTransports() {
        return List.copyOf(REGISTERED_TRANSPORTS);
    }

    static List<A2AServerContext> contexts() {
        return List.copyOf(CONTEXTS);
    }

    static List<A2AServerRuntime> runtimes() {
        return List.copyOf(RUNTIMES);
    }
}
