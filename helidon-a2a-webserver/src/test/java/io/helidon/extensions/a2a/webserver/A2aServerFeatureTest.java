package io.helidon.extensions.a2a.webserver;

import org.junit.jupiter.api.Test;

import io.helidon.extensions.a2a.testing.TestAgentCards;
import io.helidon.webserver.http.HttpRouting;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class A2aServerFeatureTest {
    @Test
    void shouldRejectNullAgentCardProvider() {
        assertThrows(NullPointerException.class, () -> A2aServerFeature.create(null));
    }

    @Test
    void shouldRegisterFeatureIntoRoutingBuilder() {
        HttpRouting routing = HttpRouting.builder()
                .addFeature(A2aServerFeature.create(TestAgentCards::basicCard))
                .build();

        assertNotNull(routing);
    }
}
