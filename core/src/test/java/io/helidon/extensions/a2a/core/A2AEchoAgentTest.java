package io.helidon.extensions.a2a.core;

import java.util.List;

import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2ATextPart;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class A2AEchoAgentTest {
    @Test
    void shouldEchoIncomingTextIntoMessageAndArtifact() {
        A2AEchoAgent agent = new A2AEchoAgent();
        A2AAgentResult result = agent.respond(new A2AAgentRequest("task-1",
                                                                  "ctx-1",
                                                                  A2AMessage.create("msg-1",
                                                                              A2AMessageRole.USER,
                                                                              List.of(A2ATextPart.create("hello")),
                                                                              null,
                                                                              null),
                                                                  List.of()));

        assertEquals(A2AMessageRole.AGENT, result.message().role());
        assertEquals("task-1", result.message().taskId());
        assertEquals("ctx-1", result.message().contextId());
        assertEquals("Echo: hello", ((A2ATextPart) result.message().parts().getFirst()).text());
        assertEquals(1, result.artifacts().size());
        assertEquals("Echo: hello", ((A2ATextPart) result.artifacts().getFirst().parts().getFirst()).text());
    }
}
