package io.helidon.extensions.a2a.testing;

import java.util.List;

public record A2ATransportParityObservedList(List<A2ATransportParityObservedTask> tasks, String nextCursor) {
    /** Creates a new instance. */
    public A2ATransportParityObservedList {
        tasks = List.copyOf(tasks);
    }
}
