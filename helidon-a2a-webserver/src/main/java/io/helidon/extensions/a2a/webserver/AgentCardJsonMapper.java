package io.helidon.extensions.a2a.webserver;

import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;

import io.helidon.extensions.a2a.model.AgentCard;
import io.helidon.extensions.a2a.model.AgentSkill;

final class AgentCardJsonMapper {
    JsonObject map(AgentCard agentCard) {
        JsonArrayBuilder inputModes = Json.createArrayBuilder();
        agentCard.defaultInputModes().forEach(inputModes::add);

        JsonArrayBuilder outputModes = Json.createArrayBuilder();
        agentCard.defaultOutputModes().forEach(outputModes::add);

        JsonArrayBuilder skills = Json.createArrayBuilder();
        for (AgentSkill skill : agentCard.skills()) {
            skills.add(Json.createObjectBuilder()
                               .add("id", skill.id())
                               .add("name", skill.name())
                               .add("description", skill.description()));
        }

        return Json.createObjectBuilder()
                .add("protocolVersion", agentCard.protocolVersion())
                .add("name", agentCard.name())
                .add("description", agentCard.description())
                .add("url", agentCard.url().toString())
                .add("capabilities", Json.createObjectBuilder()
                        .add("streaming", agentCard.capabilities().streaming())
                        .add("pushNotifications", agentCard.capabilities().pushNotifications())
                        .add("stateTransitionHistory", agentCard.capabilities().stateTransitionHistory()))
                .add("defaultInputModes", inputModes)
                .add("defaultOutputModes", outputModes)
                .add("skills", skills)
                .build();
    }
}
