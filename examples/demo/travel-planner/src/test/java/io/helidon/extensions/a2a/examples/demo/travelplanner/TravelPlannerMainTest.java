package io.helidon.extensions.a2a.examples.demo.travelplanner;

import java.net.URI;

import io.helidon.extensions.a2a.model.A2AAgentCard;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TravelPlannerMainTest {

    @Test
    void shouldCreateAgentCard() {
        A2AAgentCard agentCard = TravelPlannerMain.agentCard();

        assertEquals("travel-planner", agentCard.name());
        assertEquals("http://127.0.0.1:8091/a2a", agentCard.url().toString());
    }
}
