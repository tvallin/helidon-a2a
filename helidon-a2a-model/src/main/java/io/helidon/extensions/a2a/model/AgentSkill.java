package io.helidon.extensions.a2a.model;

import java.util.Objects;

public record AgentSkill(String id, String name, String description) {
    public AgentSkill {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(description, "description must not be null");
    }
}
