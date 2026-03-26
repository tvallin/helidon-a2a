/**
 * Helidon A2A bootstrap and transport-provider SPI module.
 */
module io.helidon.extensions.a2a.bootstrap {
    requires java.net.http;
    requires transitive io.helidon.extensions.a2a.core;
    requires io.helidon.http.media.jsonp;
    requires transitive io.helidon.webserver;

    exports io.helidon.extensions.a2a.bootstrap;

    uses io.helidon.extensions.a2a.bootstrap.A2ATransportProvider;
}
