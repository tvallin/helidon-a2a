package io.helidon.extensions.a2a.testing;

public record A2ATransportParityObservedTask(String id,
                                          String contextId,
                                          String state,
                                          String firstHistoryMessageId,
                                          String firstHistoryText,
                                          String firstArtifactText) {
}
