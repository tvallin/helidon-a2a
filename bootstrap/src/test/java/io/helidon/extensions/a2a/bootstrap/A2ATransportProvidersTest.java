package io.helidon.extensions.a2a.bootstrap;

import java.net.URL;
import java.util.List;

import io.helidon.extensions.a2a.model.A2AAgentInterface;
import io.helidon.extensions.a2a.model.A2ATransport;
import io.helidon.webserver.http.ServerRequest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class A2ATransportProvidersTest {
    @Test
    void shouldReturnEmptyWhenNoProvidersArePresent() {
        List<A2ATransportProvider> providers = A2ATransportProviders.load(new EmptyClassLoader());

        assertEquals(List.of(), providers);
    }

    @Test
    void shouldLoadSingleProviderFromServiceLoader() {
        List<A2ATransportProvider> providers = A2ATransportProviders.load(new ResourceMappingClassLoader("service-loader/single-provider"));

        assertEquals(List.of(A2ATransport.JSON_RPC), providers.stream().map(A2ATransportProvider::transport).toList());
    }

    @Test
    void shouldLoadMultipleProvidersFromServiceLoader() {
        List<A2ATransportProvider> providers = A2ATransportProviders.load(A2ATransportProvidersTest.class.getClassLoader());

        assertEquals(List.of(A2ATransport.JSON_RPC, A2ATransport.HTTP_JSON),
                     providers.stream().map(A2ATransportProvider::transport).toList());
    }

    @Test
    void shouldRejectDuplicateTransportProvidersLoadedFromServiceLoader() {
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> A2ATransportProviders.load(
                new ResourceMappingClassLoader("service-loader/duplicate-provider")));

        assertEquals("Multiple A2A transport providers found for JSONRPC", exception.getMessage());
    }

    static final class EmptyClassLoader extends ClassLoader {
        EmptyClassLoader() {
            super(null);
        }

        @Override
        public java.util.Enumeration<URL> getResources(String name) {
            return java.util.Collections.emptyEnumeration();
        }
    }

    static final class ResourceMappingClassLoader extends ClassLoader {
        private static final String SERVICES_RESOURCE = "META-INF/services/io.helidon.extensions.a2a.bootstrap.A2ATransportProvider";
        private final String mappedResource;

        ResourceMappingClassLoader(String mappedResource) {
            super(A2ATransportProvidersTest.class.getClassLoader());
            this.mappedResource = mappedResource;
        }

        @Override
        public java.util.Enumeration<URL> getResources(String name) throws java.io.IOException {
            if (SERVICES_RESOURCE.equals(name)) {
                URL resource = getParent().getResource(mappedResource);
                return resource == null
                        ? java.util.Collections.emptyEnumeration()
                        : java.util.Collections.enumeration(List.of(resource));
            }
            return super.getResources(name);
        }
    }

    public static final class DuplicateJsonRpcProviderA implements A2ATransportProvider {
        @Override
        public A2ATransport transport() {
            return A2ATransport.JSON_RPC;
        }

        @Override
        public A2AAgentInterface agentInterface(ServerRequest request) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void register(A2AServerContext context) {
        }
    }

    public static final class DuplicateJsonRpcProviderB implements A2ATransportProvider {
        @Override
        public A2ATransport transport() {
            return A2ATransport.JSON_RPC;
        }

        @Override
        public A2AAgentInterface agentInterface(ServerRequest request) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void register(A2AServerContext context) {
        }
    }
}
