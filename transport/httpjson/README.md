# Helidon A2A HTTP+JSON

This module exposes the Helidon A2A server over HTTP+JSON.

## Why This Module Exists

The A2A specification includes an HTTP+JSON transport in addition to JSON-RPC and gRPC. This module implements the HTTP+JSON binding without changing the transport-neutral core runtime.

## What It Does

It provides:

- `A2AHttpJsonTransportProvider` discovered through `A2AExtensionFeature`
- `A2AHttpJsonService` for HTTP+JSON request handling
- `A2AAgentCardService` for discovery
- payload mapping in `A2AHttpJsonPayloads`
- JSON projection of agent cards with `HTTP+JSON` as the preferred transport

## Main Functionalities

- publishes the transport-specific agent card projection
- supports non-streaming task and message operations over HTTP+JSON
- supports streaming operations using server-sent events where applicable
- keeps wire-format logic local to the transport module while reusing `core`

## How To Use It

Add the dependency:

```xml
<dependency>
    <groupId>io.helidon.extensions.a2a</groupId>
    <artifactId>helidon4-extensions-a2a-httpjson</artifactId>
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
- HTTP+JSON endpoint: `/a2a`

Run this module's tests:

```bash
mvn -pl transport/httpjson -am test
```
