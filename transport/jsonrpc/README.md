# Helidon A2A JSON-RPC

This module exposes the Helidon A2A server over JSON-RPC.

## Why This Module Exists

The official Java A2A client currently interoperates through JSON-RPC. This module is the main compatibility transport for third-party Java client testing and the simplest way to attach A2A support to an HTTP Helidon server.

## What It Does

It provides Helidon WebServer integration for:

- `A2AJsonRpcTransportProvider` discovered through `A2AExtensionFeature`
- JSON-RPC request handling through `A2APrototypeJsonRpcService`
- agent-card discovery at `/.well-known/agent-card.json`
- JSON mapping helpers for the published card and protocol payloads
- SSE-backed streaming for `message/stream`, `tasks/subscribe`, and `tasks/resubscribe`

## Main Functionalities

- transport-specific projection of the agent card with `JSONRPC` as the preferred transport
- non-streaming and streaming A2A method support over the `/a2a` endpoint
- Helidon bootstrap integration through `WebServer.Builder.addFeature(...)`
- interoperability with the official Java A2A JSON-RPC client

## How To Use It

Add the dependency:

```xml
<dependency>
    <groupId>io.helidon.extensions.a2a</groupId>
    <artifactId>helidon4-extensions-a2a-jsonrpc</artifactId>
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

The module exposes:

- discovery: `/.well-known/agent-card.json`
- JSON-RPC endpoint: `/a2a`

Run this module's tests:

```bash
mvn -pl transport/jsonrpc -am test
```
