/**
 * Helidon A2A HTTP+JSON transport module.
 */
module io.helidon.extensions.a2a.httpjson {
    requires java.net.http;
    requires transitive io.helidon.extensions.a2a.bootstrap;
    requires transitive io.helidon.extensions.a2a.core;
    requires io.helidon.http.media.jsonp;
    requires io.helidon.webserver;
    requires io.helidon.webserver.sse;

    exports io.helidon.extensions.a2a.httpjson;

    provides io.helidon.extensions.a2a.bootstrap.A2ATransportProvider
            with io.helidon.extensions.a2a.httpjson.A2AHttpJsonTransportProvider;
}
