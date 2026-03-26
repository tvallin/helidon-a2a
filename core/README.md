# Helidon A2A Core

This module contains the transport-independent server runtime for the Helidon A2A extension.

## Why This Module Exists

The project needs one place for protocol execution semantics that is shared by JSON-RPC, HTTP+JSON, and gRPC. This module keeps business logic out of transport adapters.

## What It Does

It provides the core contracts and default implementations used by all transports:

- `A2aProtocolService` for protocol operation dispatch
- `A2aExecutor` and `A2aAgent` for plugging in agent behavior
- `A2AAgentCardProvider` and `A2AAgentCardSupplier` for discovery
- request, capability, and security validation
- in-memory repositories and publishers for tasks, events, and message ids
- `DefaultA2aExecutor` and `EchoA2aAgent` for bootstrap and examples

## Main Functionalities

- validates incoming A2A requests before execution
- dispatches supported operations to a shared executor
- manages task persistence and event replay in memory
- supports streaming and non-streaming flows
- exposes extension points for custom agents, repositories, and security policies

## How To Use It

Add the dependency:

```xml
<dependency>
    <groupId>io.helidon.extensions.a2a</groupId>
    <artifactId>core</artifactId>
    <version>${project.version}</version>
</dependency>
```

Create an agent card provider and reuse the default executor:

```java
A2AAgentCardProvider provider = new A2AAgentCardProvider(card);
DefaultA2aExecutor executor = new DefaultA2aExecutor(new EchoA2aAgent());
```

Transport modules accept these core pieces when they register their features.

Run this module's tests:

```bash
mvn -pl core -am test
```
