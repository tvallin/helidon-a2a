# Travel Planner Demo

This module is the downstream reservation agent for the travel demo.

## Why This Module Exists

`travel-planner` demonstrates a standalone Helidon A2A server that owns reservation logic and can be called by another agent through the A2A protocol.

## Responsibilities

- deterministic request parsing
- fixed in-memory flight and hotel selection
- confirmed reservation payload generation
- standalone server-side A2A booking behavior over JSON-RPC

## Supported Demo Catalog

The module currently returns deterministic reservations for:

- `Paris`: `Air Demo AD123` plus `Hotel Central`
- `Rome`: `Sky Bridge SB456` plus `Hotel Forum`

If the request cannot be parsed, the module falls back to `Prague -> Paris for 3 nights`.

## Run

Run the module with:

```bash
mvn -pl examples/demo/travel-planner exec:java
```

At startup the server prints:

- the discovery endpoint
- the JSON-RPC endpoint
- the planner base URI to use when starting `travel-manager`

## Request And Response Shape

Example input text:

```text
Book me a trip from Prague to Rome for 2 nights
```

Example artifact payload:

```json
{
  "tripId": "task-...",
  "origin": "Prague",
  "destination": "Rome",
  "flight": {
    "carrier": "Sky Bridge",
    "number": "SB456",
    "price": 240,
    "bookingReference": "FLT-ROM-001"
  },
  "hotel": {
    "name": "Hotel Forum",
    "nights": 2,
    "nightlyRate": 150,
    "bookingReference": "HOT-ROM-001"
  },
  "totalPrice": 540,
  "currency": "EUR",
  "status": "confirmed"
}
```
