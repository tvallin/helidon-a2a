/**
 * Helidon A2A JSON-RPC transport module.
 */
module io.helidon.extensions.a2a.jsonrpc {
    requires transitive io.helidon.extensions.a2a.bootstrap;
    requires transitive io.helidon.extensions.a2a.core;
    requires io.helidon.http.media.jsonp;
    requires io.helidon.jsonrpc.core;
    requires static io.helidon.webclient.jsonrpc;
    requires io.helidon.webserver;
    requires io.helidon.webserver.jsonrpc;
    requires io.helidon.webserver.sse;

    exports io.helidon.extensions.a2a.webserver;

    provides io.helidon.extensions.a2a.bootstrap.A2ATransportProvider
            with io.helidon.extensions.a2a.webserver.A2AJsonRpcTransportProvider;
}
