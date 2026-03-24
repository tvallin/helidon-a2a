package io.helidon.extensions.a2a.webserver;

import java.util.Objects;

import io.helidon.extensions.a2a.core.AgentCardProvider;
import io.helidon.webserver.http.HttpFeature;
import io.helidon.webserver.http.HttpRouting;
import io.helidon.webserver.jsonrpc.JsonRpcRouting;

public final class A2aServerFeature implements HttpFeature {
    private final AgentCardProvider agentCardProvider;

    private A2aServerFeature(AgentCardProvider agentCardProvider) {
        this.agentCardProvider = agentCardProvider;
    }

    public static A2aServerFeature create(AgentCardProvider agentCardProvider) {
        Objects.requireNonNull(agentCardProvider, "agentCardProvider must not be null");
        return new A2aServerFeature(agentCardProvider);
    }

    @Override
    public void setup(HttpRouting.Builder routing) {
        JsonRpcRouting jsonRpcRouting = JsonRpcRouting.builder()
                .service(new PrototypeJsonRpcService())
                .build();

        routing.register(new AgentCardService(agentCardProvider))
                .register(jsonRpcRouting);
    }
}
