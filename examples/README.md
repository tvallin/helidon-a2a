# Helidon A2A Examples

This Maven module groups the runnable example applications for the Helidon A2A extension.

## Why This Module Exists

The transport and core modules are libraries. This module provides runnable applications that show how those libraries are assembled into real Helidon servers for different transport layouts.

## What It Does

It contains four example applications:

- `basic-agent`
  - JSON-RPC only bootstrap example
- `httpjson-agent`
  - HTTP+JSON only example
- `grpc-agent`
  - gRPC only example
- `complex-agent`
  - multi-transport reference example exposing JSON-RPC, HTTP+JSON, and gRPC together

## Main Functionalities

- shows minimal registration for each transport feature
- demonstrates how agent cards are authored for single-transport and multi-transport deployment
- provides executable entry points for manual verification
- provides test-backed sample applications that can be used as templates

The canonical integration reference is `complex-agent`. The dedicated single-transport examples are useful when you want the smallest possible starting point for one binding.

## How To Use It

Run one example from the repository root with:

```bash
mvn -pl examples/<module> -am exec:java
```

Run all example tests:

```bash
mvn -pl examples/basic-agent,examples/httpjson-agent,examples/grpc-agent,examples/complex-agent -am test
```

Each example module has its own README with transport-specific details.
