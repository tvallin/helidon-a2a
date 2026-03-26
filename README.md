# Helidon A2A Project

This repository provides an A2A server implementation for Helidon 4.4.0.

## Why This Module Exists

The root module is the Maven aggregator for the whole project. It keeps the version, shared dependency management, and the module layout in one place so transport modules, testing utilities, examples, and the TCK runner evolve together.

## What It Does

The project is split into focused modules:

- `model`: transport-neutral A2A domain model
- `core`: protocol service, executor contracts, validation, and in-memory runtime helpers
- `transport`: parent module for the transport implementations
- `transport/jsonrpc`: JSON-RPC transport for Helidon WebServer
- `transport/httpjson`: HTTP+JSON transport for Helidon WebServer
- `transport/grpc`: gRPC transport for Helidon WebServer
- `testing`: shared interoperability and parity test fixtures
- `examples`: runnable example applications
- `tck`: runner for the external A2A TCK

## Main Functionalities

- A2A agent card publication
- `message/send` and `message/stream`
- `tasks/get`, `tasks/list`, `tasks/cancel`
- `tasks/subscribe` and `tasks/resubscribe`
- transport-specific bindings for JSON-RPC, HTTP+JSON, and gRPC
- shared transport-parity and interoperability coverage

Push notification configuration endpoints are not implemented yet.

## How To Use It

Build the whole project:

```bash
mvn test
```

Build a specific module and its dependencies:

```bash
mvn -pl transport/jsonrpc -am test
```

Run one of the examples:

```bash
mvn -pl examples/complex-agent -am exec:java
```

Use the module READMEs below for transport-specific integration details.
