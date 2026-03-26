# Helidon A2A TCK Runner

This module runs the external A2A TCK against the local Helidon basic example server.

## Why This Module Exists

The internal transport and interoperability tests verify the Helidon implementation from this repository's point of view. This module adds a separate compliance check by invoking the upstream A2A TCK as an external process.

## What It Does

It:

- starts the `basic-agent` example as the system under test
- waits for the discovery endpoint to become ready
- builds the correct TCK command line from Maven and system properties
- runs the external Python-based TCK and returns its exit status to Maven

The build pins the expected public TCK ref through Maven property `a2a.tck.ref` so CI and local runs can stay aligned on the same external revision.

## Main Functionalities

- configuration loading through `A2aTckConfig`
- command construction through `A2aTckCommandFactory`
- readiness probing before the TCK starts
- configurable category, report path, Python executable, and strictness flags

## Prerequisites

- A checked out A2A TCK repository
- Python available on your machine

## Run

```bash
mvn -pl tck exec:java \
  -Da2a.tck.home=/path/to/a2a-tck \
  -Da2a.tck.category=mandatory
```

The runner starts the Helidon example server locally, executes the requested TCK category, and stops the server when the run completes.

## Useful Properties

- `a2a.tck.home`: required path to the TCK checkout
- `a2a.tck.ref`: pinned external TCK ref, default inherited from the parent build
- `a2a.tck.category`: `mandatory`, `capabilities`, `transport-equivalence`, `quality`, `features`, or `all`
- `a2a.tck.port`: local port for the example server, default `8080`
- `a2a.tck.python`: Python executable, default `python3`
- `a2a.tck.report`: optional compliance report path, default `target/a2a-tck-report.json`
- `a2a.tck.skipAgentCard`: `true` to pass `--skip-agent-card`
- `a2a.tck.verbose`: `true` to pass `--verbose`
- `a2a.tck.qualityRequired`: `true` to pass `--quality-required`
- `a2a.tck.featuresRequired`: `true` to pass `--features-required`

## How To Use It In Development

Run the module tests:

```bash
mvn -pl tck -am test
```

Run the external TCK:

```bash
mvn -pl tck -am exec:java \
  -Da2a.tck.home=/path/to/a2a-tck
```
