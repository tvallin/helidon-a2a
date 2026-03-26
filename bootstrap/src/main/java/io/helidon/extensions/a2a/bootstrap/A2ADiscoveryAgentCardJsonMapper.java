package io.helidon.extensions.a2a.bootstrap;

import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentInterface;
import io.helidon.extensions.a2a.model.A2AAgentSkill;

import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;

final class A2ADiscoveryAgentCardJsonMapper {
    JsonObject map(A2AAgentCard agentCard) {
        JsonArrayBuilder inputModes = Json.createArrayBuilder();
        agentCard.defaultInputModes().forEach(inputModes::add);

        JsonArrayBuilder outputModes = Json.createArrayBuilder();
        agentCard.defaultOutputModes().forEach(outputModes::add);

        JsonArrayBuilder skills = Json.createArrayBuilder();
        for (A2AAgentSkill skill : agentCard.skills()) {
            skills.add(Json.createObjectBuilder()
                               .add("id", skill.id())
                               .add("name", skill.name())
                               .add("description", skill.description())
                               .add("tags", Json.createArrayBuilder()));
        }

        JsonArrayBuilder additionalInterfaces = Json.createArrayBuilder();
        for (A2AAgentInterface agentInterface : agentCard.additionalInterfaces()) {
            additionalInterfaces.add(Json.createObjectBuilder()
                                            .add("url", agentInterface.url().toString())
                                            .add("transport", agentInterface.transport().wireName()));
        }

        var builder = Json.createObjectBuilder()
                .add("protocolVersion", agentCard.protocolVersion())
                .add("name", agentCard.name())
                .add("description", agentCard.description())
                .add("url", agentCard.url().toString())
                .add("version", agentCard.protocolVersion())
                .add("preferredTransport", agentCard.preferredTransport().wireName())
                .add("capabilities", Json.createObjectBuilder()
                        .add("streaming", agentCard.capabilities().streaming())
                        .add("pushNotifications", agentCard.capabilities().pushNotifications())
                        .add("stateTransitionHistory", agentCard.capabilities().stateTransitionHistory()))
                .add("defaultInputModes", inputModes)
                .add("defaultOutputModes", outputModes)
                .add("skills", skills);

        if (!agentCard.additionalInterfaces().isEmpty()) {
            builder.add("additionalInterfaces", additionalInterfaces);
        }

        return builder.build();
    }
}
