package io.helidon.extensions.a2a.httpjson;

import java.net.URI;

import io.helidon.extensions.a2a.model.A2AAgentCard;
import io.helidon.extensions.a2a.model.A2AAgentInterface;
import io.helidon.extensions.a2a.model.A2AAgentSkill;
import io.helidon.extensions.a2a.model.A2ATransport;

import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;

final class A2AAgentCardJsonMapper {
    JsonObject map(A2AAgentCard agentCard) {
        return map(agentCard, agentCard.url(), A2ATransport.HTTP_JSON);
    }

    JsonObject map(A2AAgentCard agentCard, URI resolvedUrl) {
        return map(agentCard, resolvedUrl, A2ATransport.HTTP_JSON);
    }

    JsonObject map(A2AAgentCard agentCard, URI resolvedUrl, A2ATransport transport) {
        A2AAgentCard projectedCard = agentCard.withPrimaryInterface(A2AAgentInterface.create(resolvedUrl, transport));
        JsonArrayBuilder inputModes = Json.createArrayBuilder();
        projectedCard.defaultInputModes().forEach(inputModes::add);

        JsonArrayBuilder outputModes = Json.createArrayBuilder();
        projectedCard.defaultOutputModes().forEach(outputModes::add);

        JsonArrayBuilder skills = Json.createArrayBuilder();
        for (A2AAgentSkill skill : projectedCard.skills()) {
            skills.add(Json.createObjectBuilder()
                               .add("id", skill.id())
                               .add("name", skill.name())
                               .add("description", skill.description())
                               .add("tags", Json.createArrayBuilder()));
        }

        JsonArrayBuilder additionalInterfaces = Json.createArrayBuilder();
        projectedCard.additionalInterfaces().forEach(agentInterface -> additionalInterfaces.add(Json.createObjectBuilder()
                .add("url", agentInterface.url().toString())
                .add("transport", agentInterface.transport().wireName())));

        var builder = Json.createObjectBuilder()
                .add("protocolVersion", projectedCard.protocolVersion())
                .add("name", projectedCard.name())
                .add("description", projectedCard.description())
                .add("url", projectedCard.url().toString())
                .add("version", projectedCard.protocolVersion())
                .add("preferredTransport", projectedCard.preferredTransport().wireName())
                .add("capabilities", Json.createObjectBuilder()
                        .add("streaming", projectedCard.capabilities().streaming())
                        .add("pushNotifications", projectedCard.capabilities().pushNotifications())
                        .add("stateTransitionHistory", projectedCard.capabilities().stateTransitionHistory()))
                .add("defaultInputModes", inputModes)
                .add("defaultOutputModes", outputModes)
                .add("skills", skills);

        if (!projectedCard.additionalInterfaces().isEmpty()) {
            builder.add("additionalInterfaces", additionalInterfaces);
        }
        return builder.build();
    }
}
