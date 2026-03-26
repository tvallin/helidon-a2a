package io.helidon.extensions.a2a.model;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import io.helidon.builder.api.Option;
import io.helidon.builder.api.Prototype;

/**
 * A2A agent card exposed to clients for discovery.
 */
@Prototype.Blueprint(decorator = A2AAgentCardDecorator.class)
interface A2AAgentCardBlueprint {
    /**
     * Protocol version implemented by the agent.
     *
     * @return supported protocol version
     */
    String protocolVersion();

    /**
     * Human-readable agent name.
     *
     * @return agent name
     */
    String name();

    /**
     * Human-readable description of the agent.
     *
     * @return agent description
     */
    String description();

    /**
     * Canonical URL for the primary agent interface.
     *
     * @return agent endpoint URL
     */
    URI url();

    /**
     * Capability flags advertised by the agent.
     *
     * @return agent capabilities
     */
    A2AAgentCapabilities capabilities();

    /**
     * Input content types accepted by default.
     *
     * @return default input modes
     */
    @Option.Singular
    List<String> defaultInputModes();

    /**
     * Output content types produced by default.
     *
     * @return default output modes
     */
    @Option.Singular
    List<String> defaultOutputModes();

    /**
     * Skills advertised by the agent.
     *
     * @return advertised skills
     */
    @Option.Singular
    List<A2AAgentSkill> skills();

    /**
     * Preferred transport exposed as the primary interface.
     *
     * @return preferred transport
     */
    @Option.DefaultCode("A2ATransport.JSON_RPC")
    A2ATransport preferredTransport();

    /**
     * Additional transport interfaces exposed by the agent.
     *
     * @return additional transport interfaces
     */
    @Option.Singular
    List<A2AAgentInterface> additionalInterfaces();

    /**
     * Returns every interface exposed by the card, including the primary one.
     *
     * @return immutable list of all transport interfaces
     */
    default List<A2AAgentInterface> allInterfaces() {
        List<A2AAgentInterface> interfaces = new ArrayList<>();
        interfaces.add(A2AAgentInterface.create(url(), preferredTransport()));
        interfaces.addAll(additionalInterfaces());
        return List.copyOf(interfaces);
    }

    /**
     * Resolves the interface exposed for a given transport.
     *
     * @param transport transport to resolve
     * @return matching interface when present
     */
    default Optional<A2AAgentInterface> interfaceFor(A2ATransport transport) {
        A2ATransport normalizedTransport = A2ATransport.requireSupported(transport);
        return allInterfaces().stream()
                .filter(candidate -> candidate.transport().equals(normalizedTransport))
                .findFirst();
    }

    /**
     * Returns a copy of the card with a different primary interface.
     *
     * @param primaryInterface interface to promote as primary
     * @return copied agent card with the supplied primary interface
     */
    default A2AAgentCard withPrimaryInterface(A2AAgentInterface primaryInterface) {
        Objects.requireNonNull(primaryInterface, "primaryInterface must not be null");

        List<A2AAgentInterface> additional = allInterfaces().stream()
                .filter(candidate -> !candidate.transport().equals(primaryInterface.transport()))
                .toList();

        return A2AAgentCard.builder((A2AAgentCard) this)
                .url(primaryInterface.url())
                .preferredTransport(primaryInterface.transport())
                .additionalInterfaces(additional)
                .build();
    }
}
