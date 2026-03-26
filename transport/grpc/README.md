# Helidon A2A gRPC

This module exposes the Helidon A2A server over gRPC.

## Why This Module Exists

The A2A specification includes a gRPC transport with its own service contract and payload projection rules. This module adapts the shared Helidon A2A runtime to the generated gRPC API.

## What It Does

It provides:

- `A2AGrpcTransportProvider` discovered through `A2AExtensionFeature`
- `A2AGrpcService` implementing the A2A gRPC service
- `A2AGrpcPayloads` for mapping between model objects and protobuf types
- checked-in protobuf definitions under `src/main/proto`
- transport-specific agent-card projection with `GRPC` as the preferred transport

## Main Functionalities

- exposes the `io.a2a.grpc.A2AService` gRPC service
- supports unary and streaming A2A operations through the gRPC contract
- reuses the shared executor, repositories, and validation from `core`
- keeps protobuf and transport-specific mapping isolated from the rest of the project
- generates the `io.helidon.extensions.a2a.grpc` classes locally from repository-owned proto files

## How To Use It

Add the dependency:

```xml
<dependency>
    <groupId>io.helidon.extensions.a2a</groupId>
    <artifactId>helidon4-extensions-a2a-grpc</artifactId>
    <version>${project.version}</version>
</dependency>
```

Register the feature:

```java
WebServer server = WebServer.builder()
        .port(8080)
        .addFeature(A2AExtensionFeature.create(new A2AAgentCardProvider(card)))
        .build();
```

The service is exposed on the same server port under the gRPC service name `io.a2a.grpc.A2AService`.

Run this module's tests:

```bash
mvn -pl transport/grpc -am test
```
