# Helidon A2A Plan

## Goal

Build an A2A protocol integration for Helidon 4.4.0 without using the official `a2a-java` SDK.

The first implementation target should be A2A JSON-RPC over HTTP, plus the `/.well-known/agent-card.json` discovery endpoint. The initial feature set should cover the core task and messaging flow while keeping the implementation modular enough to add more transports later.

## Scope For The First Release

Implement:

- `GET /.well-known/agent-card.json`
- `SendMessage`
- `SendStreamingMessage`
- `GetTask`
- `ListTasks`
- `CancelTask`
- `SubscribeToTask` if the transport design supports it cleanly in the first pass

Defer:

- REST binding
- gRPC binding
- Push notification configuration
- Signed or extended agent card features
- File transfer optimizations
- Any optional features that force multi-transport parity too early

## Guiding Principles

- Build on Helidon 4.4.0 primitives, not on `a2a-java`
- Keep the protocol model transport-neutral
- Keep Helidon-specific code isolated in a dedicated module
- Treat the A2A specification as the source of truth
- Use the public TCK as a regression tool, not as the primary design authority

## Phase 1: Transport Spike

Before finalizing the architecture, run a short spike to validate whether Helidon's JSON-RPC server support can cleanly host A2A streaming semantics.

Goals:

- Verify non-streaming JSON-RPC method handling
- Verify SSE support for `SendStreamingMessage`
- Verify SSE support for `SubscribeToTask`
- Determine whether Helidon JSON-RPC APIs are sufficient, or whether A2A JSON-RPC should be implemented directly as an `HttpService` with Helidon SSE underneath

Expected outcome:

- A written decision on the transport approach
- A small prototype proving request routing and stream emission

## Phase 2: Repository And Module Layout

Convert the repository into a multi-module Maven project with these modules:

- `helidon-a2a-model`
- `helidon-a2a-core`
- `helidon-a2a-webserver`
- `helidon-a2a-testing`
- `examples/basic-agent`

Module responsibilities:

- `helidon-a2a-model`: protocol objects and validation primitives
- `helidon-a2a-core`: protocol semantics, runtime interfaces, task execution lifecycle
- `helidon-a2a-webserver`: Helidon 4.4.0 WebServer binding
- `helidon-a2a-testing`: shared test fixtures and protocol assertions
- `examples/basic-agent`: runnable reference service

## Phase 3: Protocol Model And Validation

Create immutable Java types for the A2A entities needed in the first milestone:

- `AgentCard`
- `AgentCapabilities`
- `AgentSkill`
- `Message`
- `Part`
- `Task`
- `TaskStatus`
- `Artifact`
- Streaming event payload types
- Request and response envelope types
- A2A error types

Add validation rules for:

- Required fields
- Protocol version handling
- Method-level capability checks
- Valid task state transitions
- Request shape validation
- Idempotency behavior around `messageId`

## Phase 4: Core Runtime API

Define transport-independent SPIs and runtime contracts. Initial candidates:

- `A2aAgent`
- `A2aExecutor`
- `TaskRepository`
- `TaskEventPublisher`
- `AgentCardProvider`
- `A2aSecurityProvider`

The core runtime should own:

- Task creation and lookup
- Multi-turn conversation context
- Task lifecycle management
- Cancellation
- Artifact production
- Streaming subscription handling

Start with an in-memory implementation for task storage and event delivery.

## Phase 5: Helidon WebServer Binding

Implement the Helidon-facing module with:

- `GET /.well-known/agent-card.json`
- One JSON-RPC endpoint, such as `/a2a`
- SSE response handling for `SendStreamingMessage`
- SSE response handling for `SubscribeToTask`

Requirements:

- Preserve A2A method names exactly
- Keep request and response mapping explicit
- Isolate transport concerns from protocol logic
- Support long-running task flows cleanly

If the spike shows Helidon's JSON-RPC abstraction is not a good fit for streaming, implement the JSON-RPC binding directly over HTTP request handling while still using Helidon SSE for stream delivery.

## Phase 6: Helidon-Native Integration Hooks

Add extension points for Helidon ecosystem concerns:

- Authentication and authorization
- Configuration
- Metrics
- Tracing
- Logging

These should remain optional integration hooks, not hard dependencies baked into the core protocol implementation.

## Phase 7: Testing Strategy

Test at three levels:

1. Unit tests
   - Model validation
   - Error mapping
   - Task lifecycle state transitions
   - Idempotency handling

2. Integration tests
   - WebServer JSON-RPC request handling
   - SSE streaming behavior
   - Agent card discovery endpoint
   - Cancellation and subscription flows

3. Compatibility tests
   - Run against the public A2A TCK
   - Pin the TCK to a known commit or version in CI
   - Treat the A2A specification as authoritative if TCK and current spec diverge

## Phase 8: Delivery Milestones

### Milestone 1

- Parent build updated to multi-module structure
- Base dependency management for Helidon 4.4.0
- Protocol model skeleton
- In-memory runtime skeleton

### Milestone 2

- Agent card endpoint
- Non-streaming JSON-RPC methods
- Core task storage and retrieval
- Basic integration tests

### Milestone 3

- SSE streaming for `SendStreamingMessage`
- SSE subscription support
- Cancellation flow
- Multi-turn task progression

### Milestone 4

- Security and observability hooks
- Example application
- TCK integration
- CI hardening
- Documentation

## What Not To Do Initially

- Do not implement REST and gRPC in parallel with the first JSON-RPC version
- Do not chase every optional A2A feature before the core lifecycle is solid
- Do not couple the protocol model to Helidon transport types
- Do not bake unstable assumptions from the public TCK into the core API

## Immediate Next Steps

1. Update the parent `pom.xml` into a multi-module build.
2. Create the five initial modules.
3. Run the transport spike for JSON-RPC plus SSE.
4. Write the first protocol model types and validation rules.
5. Implement the in-memory runtime and the agent card endpoint.
