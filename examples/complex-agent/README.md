# Complex Agent Example

This module contains the canonical multi-transport Helidon A2A example.

## Why This Module Exists

The single-transport examples show the smallest possible server for one binding. This module exists to show the intended production-style composition where one Helidon server exposes JSON-RPC, HTTP+JSON, and gRPC together on top of the same executor and task state.

It is meant to show how to:

- publish a non-trivial agent card
- register multiple agent skills
- expose all A2A operations currently implemented by this project
- keep task state in memory
- replay task history over streaming endpoints

## What It Demonstrates

The example starts a Helidon `WebServer` and registers all three transport bindings from [ComplexAgentMain.java](src/main/java/io/helidon/extensions/a2a/examples/complex/ComplexAgentMain.java):

- `A2aServerFeature` for JSON-RPC
- `A2aHttpJsonFeature` for HTTP+JSON
- `A2aGrpcFeature` for gRPC

The server uses a custom in-memory executor from [WorkspaceAssistantExecutor.java](src/main/java/io/helidon/extensions/a2a/examples/complex/WorkspaceAssistantExecutor.java) instead of the default echo agent. That executor:

- seeds example tasks at startup
- creates new tasks for incoming `message/send`
- emits streaming history for `message/stream`
- serves stored tasks for `tasks/get`
- returns all known tasks for `tasks/list`
- supports cancellation for submitted/working tasks
- replays stored task events for `tasks/subscribe` and `tasks/resubscribe`

## Agent Card

The published agent card advertises:

- `streaming = true`
- `pushNotifications = false`
- `stateTransitionHistory = true`
- primary transport `JSONRPC`
- additional interfaces for `HTTP+JSON` and `GRPC`

It also exposes three example skills:

- `roadmap-planner`
- `review-analyst`
- `release-summarizer`

The executor routes requests by prompt prefix:

- `plan:` produces roadmap-style output
- `review:` produces review findings
- `summarize:` produces summary output
- any other text gets a generic response

## Supported A2A Operations

This example covers every A2A operation currently supported by this repository:

- `message/send`
- `message/stream`
- `tasks/get`
- `tasks/list`
- `tasks/cancel`
- `tasks/subscribe`
- `tasks/resubscribe`

Push notification configuration operations are not implemented by the server yet, so they are not demonstrated here.

## Run It

From the repository root:

```bash
mvn -pl examples/complex-agent -am exec:java
```

The example starts on port `8080` by default and prints:

- discovery endpoint: `http://127.0.0.1:8080/.well-known/agent-card.json`
- JSON-RPC endpoint: `http://127.0.0.1:8080/a2a`
- HTTP+JSON endpoint: `http://127.0.0.1:8080/a2a`
- gRPC service: `localhost:8080`

## How To Use It In Development

Run the example:

```bash
mvn -pl examples/complex-agent -am exec:java
```

Run the example tests:

```bash
mvn -pl examples/complex-agent -am test
```

## Try It

### Discover the agent card

```bash
curl http://127.0.0.1:8080/.well-known/agent-card.json
```

### Send a non-streaming message

```bash
curl -X POST http://127.0.0.1:8080/a2a \
  -H 'Content-Type: application/json' \
  -d '{
    "jsonrpc":"2.0",
    "id":"req-send",
    "method":"message/send",
    "params":{
      "message":{
        "role":"user",
        "messageId":"msg-plan-1",
        "parts":[{"text":"plan: Build a delivery roadmap"}]
      }
    }
  }'
```

### Send a streaming message

```bash
curl -N -X POST http://127.0.0.1:8080/a2a \
  -H 'Content-Type: application/json' \
  -H 'Accept: text/event-stream' \
  -d '{
    "jsonrpc":"2.0",
    "id":"req-stream",
    "method":"message/stream",
    "params":{
      "message":{
        "role":"user",
        "messageId":"msg-review-1",
        "parts":[{"text":"review: Verify the release checklist"}]
      }
    }
  }'
```

### Get a seeded task

```bash
curl -X POST http://127.0.0.1:8080/a2a \
  -H 'Content-Type: application/json' \
  -d '{
    "jsonrpc":"2.0",
    "id":"req-get",
    "method":"tasks/get",
    "params":{"id":"task-review-template"}
  }'
```

### List tasks

```bash
curl -X POST http://127.0.0.1:8080/a2a \
  -H 'Content-Type: application/json' \
  -d '{
    "jsonrpc":"2.0",
    "id":"req-list",
    "method":"tasks/list",
    "params":{"limit":10}
  }'
```

### Cancel a seeded submitted task

```bash
curl -X POST http://127.0.0.1:8080/a2a \
  -H 'Content-Type: application/json' \
  -d '{
    "jsonrpc":"2.0",
    "id":"req-cancel",
    "method":"tasks/cancel",
    "params":{"id":"task-plan-backlog"}
  }'
```

### Subscribe to an existing task history

```bash
curl -N -X POST http://127.0.0.1:8080/a2a \
  -H 'Content-Type: application/json' \
  -H 'Accept: text/event-stream' \
  -d '{
    "jsonrpc":"2.0",
    "id":"req-subscribe",
    "method":"tasks/subscribe",
    "params":{"id":"task-review-template"}
  }'
```

### Resubscribe to an existing task history

```bash
curl -N -X POST http://127.0.0.1:8080/a2a \
  -H 'Content-Type: application/json' \
  -H 'Accept: text/event-stream' \
  -d '{
    "jsonrpc":"2.0",
    "id":"req-resubscribe",
    "method":"tasks/resubscribe",
    "params":{"id":"task-review-template"}
  }'
```

## Seeded Tasks

The example boots with two tasks already present:

- `task-review-template`
  - completed
  - contains history and an artifact
  - useful for `tasks/get`, `tasks/subscribe`, and `tasks/resubscribe`
- `task-plan-backlog`
  - submitted
  - useful for `tasks/cancel`

## Notes

- Storage is in-memory only.
- Restarting the process resets all dynamically created tasks.
- This is an example transport/server integration, not a production persistence model.

## Tests

The example is covered by [ComplexAgentMainTest.java](src/test/java/io/helidon/extensions/a2a/examples/complex/ComplexAgentMainTest.java).

The test suite verifies JSON-RPC, HTTP+JSON, and gRPC behavior against the running example server.
