# Phase 2 Decision Note

## Outcome

The repository now follows the target phase 2 module layout:

- `helidon-a2a-model`
- `helidon-a2a-core`
- `helidon-a2a-webserver`
- `helidon-a2a-testing`
- `helidon-a2a-examples`
- `helidon-a2a-examples/basic-agent`

## Current Boundaries

- `helidon-a2a-model` contains transport-neutral value types for the agent card shape currently needed by the prototype.
- `helidon-a2a-core` contains the first runtime-facing SPI, `AgentCardProvider`.
- `helidon-a2a-webserver` owns Helidon HTTP, JSON-RPC, SSE, and JSON mapping concerns, exposed as the `A2aServerFeature` `HttpFeature`.
- `helidon-a2a-testing` provides reusable sample cards for tests and examples.
- `helidon-a2a-examples` is the Maven aggregator for example applications.
- `helidon-a2a-examples/basic-agent` is the runnable bootstrap application.

## Decision

Keep the JSON-RPC and SSE behavior in the webserver module as prototype transport code until the model and runtime layers become richer in phase 3 and phase 4.

This preserves clean module boundaries now without pretending the current JSON-RPC payloads are already the final A2A protocol model.

## Next Step

Phase 3 should add the first real protocol types and validation logic on top of the new `model` and `core` module structure.
