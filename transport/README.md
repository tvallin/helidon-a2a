# Helidon A2A Transport Aggregate

This module owns the transport implementation submodules.

## Why This Module Exists

The transport implementations belong together structurally. This module groups the JSON-RPC, HTTP+JSON, and gRPC bindings under one parent so the repository layout mirrors the architecture.

## What It Does

It aggregates these transport submodules:

- `jsonrpc`
- `httpjson`
- `grpc`

It does not add runtime logic of its own. The runtime implementations live in the child modules below this directory.

## Main Functionalities

- groups the transport implementations under one Maven parent
- centralizes the transport portion of the repository layout
- keeps JSON-RPC, HTTP+JSON, and gRPC as separate deployable artifacts

## How To Use It

Build all transport implementations:

```bash
mvn -pl transport -am test
```

Build one transport implementation:

```bash
mvn -pl transport/jsonrpc -am test
```
