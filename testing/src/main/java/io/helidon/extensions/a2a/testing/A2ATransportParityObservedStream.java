package io.helidon.extensions.a2a.testing;

public record A2ATransportParityObservedStream(boolean hasTask,
                                            boolean hasStatusUpdate,
                                            boolean hasArtifactUpdate,
                                            boolean hasFinalStatusUpdate) {
}
