package io.helidon.extensions.a2a.core;

import java.util.List;
import java.util.UUID;

import io.helidon.extensions.a2a.model.A2AArtifact;
import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2APart;
import io.helidon.extensions.a2a.model.A2ATextPart;

public final class A2AEchoAgent implements A2AAgent {
    @Override
    public A2AAgentResult respond(A2AAgentRequest request) {
        String echoedText = "Echo: " + firstText(request.message().parts());
        A2AMessage reply = A2AMessage.create("msg-" + UUID.randomUUID(),
                                    A2AMessageRole.AGENT,
                                    List.of(A2ATextPart.create(echoedText)),
                                    request.taskId(),
                                    request.contextId());
        A2AArtifact artifact = A2AArtifact.create("artifact-" + UUID.randomUUID(),
                                         "response.txt",
                                         "text/plain",
                                         List.of(A2ATextPart.create(echoedText)));
        return new A2AAgentResult(reply, List.of(artifact));
    }

    /** Executes the operation. */
    private static String firstText(List<A2APart> parts) {
        for (A2APart part : parts) {
            if (part instanceof A2ATextPart textPart) {
                return textPart.text();
            }
        }
        return "";
    }
}
