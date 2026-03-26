# Helidon A2A Model

This module contains the transport-neutral Java model for the A2A protocol.

## Why This Module Exists

Every transport needs the same protocol types. This module keeps the shared request, response, task, agent-card, and event types independent from Helidon routing or wire-format concerns.

## What It Does

It defines the domain objects used across the project, including:

- agent metadata: `AgentCard`, `AgentCapabilities`, `AgentSkill`, `AgentInterface`
- protocol envelope and method types: `A2aRequestEnvelope`, `A2aSuccessResponse`, `A2aErrorResponse`, `A2aMethod`
- messaging types: `Message`, `Part`, `TextPart`, `MessageSendRequest`
- task types: `Task`, `TaskStatus`, `TaskState`, `TaskQueryRequest`, `TaskListRequest`, `TaskCancelRequest`, `TaskSubscriptionRequest`
- streaming events: `TaskStatusUpdateEvent`, `TaskArtifactUpdateEvent`, `TaskCompletedEvent`
- transport and validation helpers: `A2aTransport`, `ValidationSupport`

## Main Functionalities

- immutable protocol data structures
- validation of required fields and value constraints
- a shared protocol vocabulary reused by all server transports
- support for multi-transport agent cards through `preferredTransport` and `additionalInterfaces`

## How To Use It

Add the dependency:

```xml
<dependency>
    <groupId>io.helidon.extensions.a2a</groupId>
    <artifactId>model</artifactId>
    <version>${project.version}</version>
</dependency>
```

Use the types from your executor or transport integration:

```java
AgentCard card = new AgentCard(
        "1.0",
        "my-agent",
        "Example agent",
        URI.create("http://127.0.0.1:8080/a2a"),
        new AgentCapabilities(true, false, true),
        List.of("text/plain"),
        List.of("text/plain"),
        List.of(new AgentSkill("assistant", "Assistant", "Demo skill")));
```

Run this module's tests:

```bash
mvn -pl model -am test
```
