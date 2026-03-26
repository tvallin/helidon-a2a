# Helidon A2A Testing

This module contains shared testing fixtures and interoperability coverage for the Helidon A2A extension.

## Why This Module Exists

The transport modules need consistent semantic tests without duplicating the same fixture logic in three places. This module centralizes shared A2A test cards, fixture executors, and JSON-RPC client interop coverage.

## What It Does

It provides:

- reusable test data through `A2ATestAgentCards`
- a shared parity contract in `A2AAbstractTransportParityTest`
- fixture-side executor behavior in `A2ATransportParityFixtureExecutor`
- observed transport-neutral assertions through the `TransportParityObserved*` types
- official Java client interoperability tests for JSON-RPC

## Main Functionalities

- verifies that the Helidon server can be exercised by the official Java A2A client
- defines shared expectations for discovery, send, stream, get, list, cancel, subscribe, and resubscribe flows
- lets HTTP+JSON and gRPC modules plug in transport-native bindings while keeping one semantic contract
- follows Helidon's `@ServerTest` and `@SetUpRoute` testing model for in-process server tests

## How To Use It

This module is mainly for contributors and sibling transport modules.

Run the shared test suite:

```bash
mvn -pl testing -am test
```

Use it from transport modules by depending on it with `test` scope and extending the parity test contract:

```java
class MyTransportParityTest extends A2AAbstractTransportParityTest {
    // provide a binding and a fixture executor
}
```

The official Java client coverage in this module is intentionally JSON-RPC only, because the upstream Java client currently ships a JSON-RPC transport.
