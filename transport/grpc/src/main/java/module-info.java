/**
 * Helidon A2A gRPC transport module.
 */
module io.helidon.extensions.a2a.grpc {
    requires com.google.common;
    requires transitive io.helidon.extensions.a2a.bootstrap;
    requires transitive io.helidon.extensions.a2a.core;
    requires com.google.protobuf;
    requires io.grpc;
    requires io.grpc.protobuf;
    requires io.grpc.stub;
    requires io.helidon.webserver;
    requires io.helidon.webserver.grpc;
    requires static java.annotation;

    exports io.helidon.extensions.a2a.grpc;

    provides io.helidon.extensions.a2a.bootstrap.A2ATransportProvider
            with io.helidon.extensions.a2a.grpc.A2AGrpcTransportProvider;
}
