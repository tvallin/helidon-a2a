package io.helidon.extensions.a2a.examples.demo.travelplanner;

import java.util.List;

import io.helidon.extensions.a2a.core.A2AAgentRequest;
import io.helidon.extensions.a2a.core.A2AAgentResult;
import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2ATextPart;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TravelPlannerAgentTest {
    private final TravelPlannerAgent agent = new TravelPlannerAgent();

    @Test
    void shouldCreateParisReservationFromTravelPrompt() {
        A2AAgentResult result = agent.respond(new A2AAgentRequest("task-demo-1001",
                                                                  "ctx-demo-1001",
                                                                  requestMessage("Book me a trip from Prague to Paris for 3 nights"),
                                                                  List.of()));

        String payload = ((A2ATextPart) result.message().parts().getFirst()).text();

        assertTrue(payload.contains("\"tripId\": \"task-demo-1001\""));
        assertTrue(payload.contains("\"origin\": \"Prague\""));
        assertTrue(payload.contains("\"destination\": \"Paris\""));
        assertTrue(payload.contains("\"carrier\": \"Air Demo\""));
        assertTrue(payload.contains("\"number\": \"AD123\""));
        assertTrue(payload.contains("\"name\": \"Hotel Central\""));
        assertTrue(payload.contains("\"nights\": 3"));
        assertTrue(payload.contains("\"totalPrice\": 820"));
        assertTrue(payload.contains("\"status\": \"confirmed\""));
        assertEquals("application/json", result.artifacts().getFirst().mimeType());
    }

    @Test
    void shouldFallbackToDefaultTripWhenPromptCannotBeParsed() {
        A2AAgentResult result = agent.respond(new A2AAgentRequest("task-demo-1002",
                                                                  "ctx-demo-1002",
                                                                  requestMessage("Please reserve something nice"),
                                                                  List.of()));

        String payload = ((A2ATextPart) result.message().parts().getFirst()).text();

        assertTrue(payload.contains("\"origin\": \"Prague\""));
        assertTrue(payload.contains("\"destination\": \"Paris\""));
        assertTrue(payload.contains("\"totalPrice\": 820"));
    }

    private static A2AMessage requestMessage(String text) {
        return A2AMessage.create("msg-demo",
                                 A2AMessageRole.USER,
                                 List.of(A2ATextPart.create(text)),
                                 null,
                                 null);
    }
}
