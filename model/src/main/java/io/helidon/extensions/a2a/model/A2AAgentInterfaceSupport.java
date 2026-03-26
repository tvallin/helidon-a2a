package io.helidon.extensions.a2a.model;

import java.net.URI;
import java.util.Objects;

import io.helidon.builder.api.Prototype;

final class A2AAgentInterfaceSupport {
    private A2AAgentInterfaceSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2AAgentInterface create(URI url, A2ATransport transport) {
        Objects.requireNonNull(url, "url must not be null");
        return A2AAgentInterface.builder()
                .url(url)
                .transport(A2ATransport.requireSupported(transport))
                .build();
    }
}
