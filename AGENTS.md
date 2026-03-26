# Project Guidance

## Scope

This repository implements A2A support for Helidon 4.4.0 without using the official `a2a-java` server SDK.

Supported architecture direction:

- `model`: transport-neutral protocol model
- `core`: shared runtime semantics and protocol service
- `transport`: parent module for transport implementations
- `transport/jsonrpc`: JSON-RPC transport
- `transport/httpjson`: HTTP+JSON transport
- `transport/grpc`: gRPC transport
- `testing`: shared testing helpers and interop tests
- `examples`: runnable examples
- `tck`: external TCK runner

## Core Design Rules

- Keep `core` transport-neutral.
- Transport adapters must delegate to `A2aProtocolService`.
- Do not duplicate task lifecycle logic across transports.
- Transport-specific request parsing and response encoding must stay inside transport modules.
- Prefer stable package APIs even when Maven modules are renamed or split.

## Transport Rules

- JSON-RPC lives in `transport/jsonrpc`.
- HTTP+JSON lives in `transport/httpjson`.
- gRPC lives in `transport/grpc`.
- `transport` is the parent aggregator for transport implementations. Do not put transport runtime logic directly in `transport`.
- The transport capability contract lives in `codex/TRANSPORT-CAPABILITY-MATRIX.md`.
- Discovery endpoints are transport-specific today.
- Multi-interface agent card support is implemented in the shared model through `preferredTransport` plus `additionalInterfaces`.
- Current HTTP+JSON binding is exposed under `/a2a`.
- Current HTTP+JSON routes are:
  - `POST /a2a/message:send`
  - `POST /a2a/message:stream`
  - `GET /a2a/tasks`
  - `GET /a2a/tasks/{taskId}`
  - `POST /a2a/tasks/{taskId}:cancel`
  - `POST /a2a/tasks/{taskId}:subscribe`
- HTTP+JSON streaming uses SSE.
- gRPC is implemented as a `ServerFeature`, not an `HttpFeature`.
- gRPC currently implements:
  - `GetAgentCard`
  - `SendMessage`
  - `SendStreamingMessage`
  - `GetTask`
  - `CancelTask`
  - `TaskSubscription`
- Transport-specific discovery should project the current transport as the primary interface and expose the others through `additionalInterfaces`.
- gRPC push-notification configuration RPCs are currently explicit `UNIMPLEMENTED` responses.
- gRPC must use checked-in local protobuf definitions and generated sources from this repository, not the upstream `a2a-java-sdk-spec-grpc` artifact.
- Example applications now include dedicated JSON-RPC, HTTP+JSON, and gRPC variants under `examples`.
- `examples/complex-agent` is the canonical multi-transport example bootstrap path.
- Semantic parity is required for send/get/cancel/context/artifact behavior across all transports.
- Streaming semantics must align across transports even when framing differs.
- Transport-specific endpoint shapes, status envelopes, and framing details may differ only where the capability matrix explicitly allows it.

## Testing Rules

- Use the Helidon testing framework with `@ServerTest` and `@SetUpRoute` for server tests.
- For gRPC server tests, prefer Helidon's gRPC JUnit extension and inject `GrpcRouting.Builder` or `GrpcClient` rather than hand-rolling channels.
- In `testing`, use only the official A2A Java client for protocol interaction.
- Do not use `HttpClient` in `testing`.
- Do not use `sleep` in tests. Use `CountDownLatch`.
- Cover every supported A2A method explicitly.
- When a feature is unsupported, test the capability signaling and failure path explicitly.
- Shared compatibility assertions should follow `codex/TRANSPORT-CAPABILITY-MATRIX.md`.

## Code Style Rules

- Do not use fully qualified class names unless there is an import clash.
- Keep examples realistic and feature-complete when they are meant to demonstrate the protocol surface.
- Keep transport adapters thin and explicit rather than clever or generic.

## Current Shared Boundary

Use these core types as the transport handoff:

- `A2aProtocolService`
- `A2aTaskResult`
- `A2aTaskListResult`
- `A2aStreamingResult`

If a new transport needs behavior that is not available through that boundary, extend the shared protocol layer first instead of bypassing it.

## Near-Term Plan

- Keep JSON-RPC green while adding new transports.
- Add gRPC as the next dedicated transport module.
- Add multi-interface agent card support after transport modules are in place.
- Expand compatibility tests so all transports are checked for equivalent semantics.
- When examples start exposing multiple transports, update this file with the canonical example bootstrap path.
