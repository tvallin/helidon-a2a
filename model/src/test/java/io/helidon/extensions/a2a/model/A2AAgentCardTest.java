package io.helidon.extensions.a2a.model;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class A2AAgentCardTest {
    @Test
    void shouldCopyCollectionsDefensively() {
        List<String> inputModes = new ArrayList<>(List.of("text/plain"));
        List<String> outputModes = new ArrayList<>(List.of("text/plain"));
        List<A2AAgentSkill> skills = new ArrayList<>(List.of(A2AAgentSkill.create("skill-1", "Skill", "Description")));
        List<A2AAgentInterface> additionalInterfaces = new ArrayList<>(List.of(A2AAgentInterface.create(URI.create("http://127.0.0.1/http"),
                                                                                                A2ATransport.HTTP_JSON)));

        A2AAgentCard card = cardBuilder()
                .url(URI.create("http://127.0.0.1"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(inputModes)
                .addDefaultOutputModes(outputModes)
                .addSkills(skills)
                .preferredTransport(A2ATransport.JSON_RPC)
                .addAdditionalInterfaces(additionalInterfaces)
                .build();

        inputModes.add("application/json");
        outputModes.add("application/json");
        skills.add(A2AAgentSkill.create("skill-2", "Skill 2", "Description 2"));
        additionalInterfaces.add(A2AAgentInterface.create(URI.create("http://127.0.0.1/grpc"), A2ATransport.GRPC));

        assertEquals(List.of("text/plain"), card.defaultInputModes());
        assertEquals(List.of("text/plain"), card.defaultOutputModes());
        assertEquals(1, card.skills().size());
        assertEquals(1, card.additionalInterfaces().size());

        assertThrows(UnsupportedOperationException.class, () -> card.defaultInputModes().add("application/json"));
        assertThrows(UnsupportedOperationException.class, () -> card.defaultOutputModes().add("application/json"));
        assertThrows(UnsupportedOperationException.class,
                     () -> card.skills().add(A2AAgentSkill.create("skill-3", "Skill 3", "Description 3")));
        assertThrows(UnsupportedOperationException.class,
                     () -> card.additionalInterfaces().add(A2AAgentInterface.create(URI.create("http://127.0.0.1/grpc"),
                                                                              A2ATransport.GRPC)));
    }

    @Test
    void shouldRejectNullProtocolVersion() {
        assertThrows(NullPointerException.class,
                     () -> cardBuilder()
                             .protocolVersion(null)
                             .name("agent")
                             .description("desc")
                             .url(URI.create("http://127.0.0.1"))
                             .capabilities(A2AAgentCapabilities.create(true, false, false))
                             .addDefaultInputModes(List.of("text/plain"))
                             .addDefaultOutputModes(List.of("text/plain"))
                             .addSkills(List.of(A2AAgentSkill.create("skill-1", "Skill", "Description")))
                             .build());
    }

    @Test
    void shouldRejectNullCapabilities() {
        assertThrows(NullPointerException.class,
                     () -> cardBuilder()
                             .url(URI.create("http://127.0.0.1"))
                             .capabilities((A2AAgentCapabilities) null)
                             .addDefaultInputModes(List.of("text/plain"))
                             .addDefaultOutputModes(List.of("text/plain"))
                             .addSkills(List.of(A2AAgentSkill.create("skill-1", "Skill", "Description")))
                             .build());
    }

    @Test
    void shouldRejectUnsupportedProtocolVersion() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                         () -> cardBuilder()
                                                                 .protocolVersion("0.9")
                                                                 .url(URI.create("http://127.0.0.1"))
                                                                 .capabilities(A2AAgentCapabilities.create(true, false, false))
                                                                 .addDefaultInputModes(List.of("text/plain"))
                                                                 .addDefaultOutputModes(List.of("text/plain"))
                                                                 .addSkills(List.of(A2AAgentSkill.create("skill-1",
                                                                                                         "Skill",
                                                                                                         "Description")))
                                                                 .build());

        assertEquals("Unsupported protocolVersion: 0.9", exception.getMessage());
    }

    @Test
    void shouldRejectEmptyInputModes() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                         () -> cardBuilder()
                                                                 .url(URI.create("http://127.0.0.1"))
                                                                 .capabilities(A2AAgentCapabilities.create(true, false, false))
                                                                 .addDefaultOutputModes(List.of("text/plain"))
                                                                 .addSkills(List.of(A2AAgentSkill.create("skill-1",
                                                                                                         "Skill",
                                                                                                         "Description")))
                                                                 .build());

        assertEquals("defaultInputModes must not be empty", exception.getMessage());
    }

    @Test
    void shouldDefaultToJsonRpcPrimaryInterface() {
        A2AAgentCard card = basicCard(URI.create("http://127.0.0.1"));

        assertEquals(A2ATransport.JSON_RPC, card.preferredTransport());
        assertEquals(1, card.allInterfaces().size());
        assertEquals("http://127.0.0.1", card.allInterfaces().getFirst().url().toString());
    }

    @Test
    void shouldProjectNewPrimaryInterface() {
        A2AAgentCard card = cardBuilder()
                .url(URI.create("http://127.0.0.1/jsonrpc"))
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("skill-1", "Skill", "Description")))
                .preferredTransport(A2ATransport.JSON_RPC)
                .addAdditionalInterfaces(List.of(A2AAgentInterface.create(URI.create("http://127.0.0.1/http"),
                                                                          A2ATransport.HTTP_JSON),
                                                A2AAgentInterface.create(URI.create("dns:///a2a:7443"),
                                                                          A2ATransport.GRPC)))
                .build();

        A2AAgentCard projected = card.withPrimaryInterface(A2AAgentInterface.create(URI.create("http://127.0.0.1/http"), A2ATransport.HTTP_JSON));

        assertEquals(A2ATransport.HTTP_JSON, projected.preferredTransport());
        assertEquals("http://127.0.0.1/http", projected.url().toString());
        assertEquals(2, projected.additionalInterfaces().size());
        assertEquals(A2ATransport.JSON_RPC, projected.additionalInterfaces().getFirst().transport());
    }

    private static A2AAgentCard basicCard(URI uri) {
        return cardBuilder()
                .url(uri)
                .capabilities(A2AAgentCapabilities.create(true, false, false))
                .addDefaultInputModes(List.of("text/plain"))
                .addDefaultOutputModes(List.of("text/plain"))
                .addSkills(List.of(A2AAgentSkill.create("skill-1", "Skill", "Description")))
                .build();
    }

    private static A2AAgentCard.Builder cardBuilder() {
        return A2AAgentCard.builder()
                .protocolVersion("1.0")
                .name("agent")
                .description("desc");
    }
}
