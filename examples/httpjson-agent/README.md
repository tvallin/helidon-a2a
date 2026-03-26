# HTTP+JSON Agent Example

This module contains a dedicated HTTP+JSON A2A server example.

## Why This Module Exists

It demonstrates the standalone HTTP+JSON transport without JSON-RPC or gRPC enabled, which makes it easier to evaluate that binding in isolation.

## What It Does

It starts a Helidon `WebServer`, registers `A2aHttpJsonFeature`, and publishes an agent card whose preferred transport is `HTTP+JSON`.

## Main Functionalities

- transport-specific agent-card projection for HTTP+JSON
- HTTP+JSON request handling on `/a2a`
- minimal Helidon registration pattern for the HTTP+JSON transport

## How To Use It

Run the example:

```bash
mvn -pl examples/httpjson-agent -am exec:java
```

The server starts on port `8080` and exposes:

- discovery: `http://127.0.0.1:8080/.well-known/agent-card.json`
- HTTP+JSON endpoint: `http://127.0.0.1:8080/a2a`

Run the example tests:

```bash
mvn -pl examples/httpjson-agent -am test
```
