# gRPC Agent Example

This module contains a dedicated gRPC A2A server example.

## Why This Module Exists

It demonstrates how to expose only the gRPC transport on a Helidon server, without the HTTP JSON transports enabled.

## What It Does

It starts a Helidon `WebServer`, registers `A2aGrpcFeature`, and publishes an agent card whose preferred transport is `GRPC`.

## Main Functionalities

- gRPC service registration with Helidon
- transport-specific agent-card projection for gRPC
- minimal server bootstrap for the `io.a2a.grpc.A2AService`

## How To Use It

Run the example:

```bash
mvn -pl examples/grpc-agent -am exec:java
```

The server starts on port `8080` and exposes the gRPC service `io.a2a.grpc.A2AService`.

Run the example tests:

```bash
mvn -pl examples/grpc-agent -am test
```
