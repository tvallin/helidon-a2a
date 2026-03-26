# Bootstrap Module

## Why This Module Exists

This module introduces the transport bootstrap and SPI for Helidon A2A.

It exists so the core runtime can stay transport-agnostic while transport implementations are discovered from the classpath.

## What It Does

- defines the transport provider SPI
- defines the shared server context exposed to providers
- provides the bootstrap `A2AExtensionFeature`
- discovers providers through `ServiceLoader`

## Current Functionality

- load `A2ATransportProvider` implementations from the classpath
- sort providers deterministically by transport
- fail fast when no transport provider is present
- expose shared runtime objects to providers:
  - `A2AAgentCardSupplier`
  - `A2AExecutor`
  - `A2AProtocolService`
  - Helidon `ServerFeatureContext`

Phase 1 only adds the bootstrap and SPI. Existing transports are not migrated to this module yet.

## How To Use It

Add the module dependency and register the bootstrap feature:

```java
WebServer server = WebServer.builder()
        .addFeature(A2AExtensionFeature.create(agentCardSupplier, executor))
        .build();
```

At this phase, bootstrap succeeds only when at least one transport provider is available on the classpath.
