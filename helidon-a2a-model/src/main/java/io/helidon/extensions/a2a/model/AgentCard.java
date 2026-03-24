package io.helidon.extensions.a2a.model;

import java.net.URI;
import java.util.List;
import java.util.Objects;

public record AgentCard(String protocolVersion,
                        String name,
                        String description,
                        URI url,
                        AgentCapabilities capabilities,
                        List<String> defaultInputModes,
                        List<String> defaultOutputModes,
                        List<AgentSkill> skills) {
    public AgentCard {
        Objects.requireNonNull(protocolVersion, "protocolVersion must not be null");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(description, "description must not be null");
        Objects.requireNonNull(url, "url must not be null");
        Objects.requireNonNull(capabilities, "capabilities must not be null");
        defaultInputModes = List.copyOf(defaultInputModes);
        defaultOutputModes = List.copyOf(defaultOutputModes);
        skills = List.copyOf(skills);
    }
}
