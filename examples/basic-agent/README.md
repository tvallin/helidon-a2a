# Basic Agent Example

This module contains the smallest runnable JSON-RPC A2A server in the repository.

## Why This Module Exists

It is the minimal bootstrap path for a Helidon A2A server and the simplest example used by tests and the TCK runner.

## What It Does

It starts a Helidon `WebServer`, registers `A2aServerFeature`, and publishes a simple agent card with one skill over JSON-RPC.

## Main Functionalities

- JSON-RPC discovery and `/a2a` endpoint
- single-skill agent-card publication
- minimal integration path for `routing.addFeature(...)`
- reusable bootstrap used by the TCK module

## How To Use It

Run the example:

```bash
mvn -pl examples/basic-agent -am exec:java
```

The server starts on port `8080` and exposes:

- discovery: `http://127.0.0.1:8080/.well-known/agent-card.json`
- JSON-RPC endpoint: `http://127.0.0.1:8080/a2a`

Run the example tests:

```bash
mvn -pl examples/basic-agent -am test
```
