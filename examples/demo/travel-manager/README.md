# Travel Manager Demo

This module is the entrypoint agent for the travel demo.

## Why This Module Exists

`travel-manager` demonstrates the server-side Helidon A2A integration for an orchestration agent that answers requests through LangChain4j `AiServices` and delegates booking to another A2A agent.

## Responsibilities

- exposes a Helidon A2A server for the `travel-manager` agent
- exposes a LangChain4j `AiServices` assistant for user-facing answers
- discovers `travel-planner` through LangChain4j's A2A client integration
- delegates the booking request over JSON-RPC through a LangChain4j tool
- returns a user-facing confirmation plus the downstream reservation JSON artifact

## How It Works

When `travel-manager` receives a request such as `Book me a trip from Prague to Paris for 3 nights`, it:

1. receives the user prompt through Helidon A2A or the demo text endpoint
2. passes the prompt to a LangChain4j `AiServices` assistant
3. the assistant invokes a local booking tool
4. that tool uses `AgenticServices.a2aBuilder(...)` to call `travel-planner`
5. the assistant returns the final confirmation string while the raw downstream JSON is kept as the artifact

The downstream artifact is returned unchanged as `travel-reservation.json`.

The demo uses a deterministic local chat model so it does not require an external LLM during tests or local runs. The `travel-manager` server itself is still exposed by Helidon A2A.

## Run

The default downstream planner endpoint is `http://127.0.0.1:8091`.

Run the module with `mvn -pl examples/demo/travel-manager exec:java` after starting `travel-planner`.

To override the downstream planner base URI:

```bash
mvn -pl examples/demo/travel-manager -Dexec.args="http://127.0.0.1:8091" exec:java
```

At startup the server prints:

- the configured downstream planner endpoint
- the discovery endpoint
- the JSON-RPC endpoint
- a ready-to-paste `curl` command for manual booking

## Manual Request

For a human-readable response, use the demo text endpoint:

```bash
curl -X POST http://127.0.0.1:8090/demo/book-text \
  -H 'Content-Type: text/plain' \
  --data 'Book me a trip from Prague to Paris for 3 nights'
```

This returns only the confirmation string.

If you want the raw A2A JSON-RPC task envelope, use `/a2a`:

Example JSON-RPC request:

```bash
curl -X POST http://127.0.0.1:8090/a2a \
  -H 'Content-Type: application/json' \
  -H 'Accept: application/json' \
  -d '{
    "jsonrpc": "2.0",
    "id": "demo-booking-1",
    "method": "message/send",
    "params": {
      "message": {
        "messageId": "demo-booking-1",
        "role": "user",
        "parts": [
          {
            "kind": "text",
            "text": "Book me a trip from Prague to Paris for 3 nights"
          }
        ]
      }
    }
  }'
```

Example confirmation text returned in the completed task:

```text
Trip task-... confirmed from Prague to Paris. Flight Air Demo AD123 and Hotel Central for 3 nights. Total price 820 EUR.
```
