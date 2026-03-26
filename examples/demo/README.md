# Helidon A2A Demo

This directory contains a minimal end-to-end travel booking demo for Helidon A2A.

The demo uses two separate A2A servers:

- `travel-manager`
- `travel-planner`

`travel-manager` is the user-facing orchestration agent. It now answers requests through LangChain4j `AiServices`. `travel-planner` is the downstream reservation agent with a fixed in-memory catalog.

The first implementation uses JSON-RPC only and runs the two agents as separate Helidon processes.

## Request Flow

1. A caller sends a plain text booking prompt to `travel-manager`.
2. `travel-manager` passes the prompt into a LangChain4j `AiServices` assistant.
3. the assistant invokes a local booking tool.
4. that tool calls `travel-planner` through LangChain4j's A2A client over JSON-RPC.
5. `travel-planner` selects a deterministic flight and hotel, then returns a reservation payload.
6. `travel-manager` returns a user-facing confirmation plus the downstream reservation JSON artifact.

## Why JSON-RPC First

The first iteration uses JSON-RPC because:

- it already has verified interop with the official Java A2A client in this repository
- it keeps the demo focused on agent orchestration instead of multi-transport setup
- it provides a simple manual invocation path with a single `POST /a2a` request

## Local Run

Start the downstream planner agent first:

```bash
mvn -pl examples/demo/travel-planner exec:java
```

Start the manager agent in a second terminal:

```bash
mvn -pl examples/demo/travel-manager exec:java
```

If the planner agent runs on a different base URI, pass it as the first argument:

```bash
mvn -pl examples/demo/travel-manager -Dexec.args="http://127.0.0.1:8091" exec:java
```

## Manual Invocation

For a human-readable response, use the plain-text demo endpoint on `travel-manager`:

```bash
curl -X POST http://127.0.0.1:8090/demo/book-text \
  -H 'Content-Type: text/plain' \
  --data 'Book me a trip from Prague to Paris for 3 nights'
```

This returns a plain confirmation string such as:

```text
Trip task-... confirmed from Prague to Paris. Flight Air Demo AD123 and Hotel Central for 3 nights. Total price 820 EUR.
```

If you want the raw A2A protocol response, send a JSON-RPC request to `/a2a`:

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

## Sample Response

The returned task includes:

- a final agent reply from `travel-manager`
- a JSON reservation artifact produced by `travel-planner`

For the Paris request above, the task result contains a confirmation similar to:

```text
Trip task-... confirmed from Prague to Paris. Flight Air Demo AD123 and Hotel Central for 3 nights. Total price 820 EUR.
```

and an artifact payload similar to:

```json
{
  "tripId": "task-...",
  "origin": "Prague",
  "destination": "Paris",
  "flight": {
    "carrier": "Air Demo",
    "number": "AD123",
    "price": 280,
    "bookingReference": "FLT-PAR-001"
  },
  "hotel": {
    "name": "Hotel Central",
    "nights": 3,
    "nightlyRate": 180,
    "bookingReference": "HOT-PAR-001"
  },
  "totalPrice": 820,
  "currency": "EUR",
  "status": "confirmed"
}
```
