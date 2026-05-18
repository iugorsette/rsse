# RSSE - Reactive Scientific Simulation Engine

RSSE is an educational scientific simulation platform built around a Clojure
core. The goal is not scientific perfection. The goal is to learn and build a
computational engine for dynamic complex systems:

```text
entities -> states -> events -> transformations -> propagation
```

The current milestone focuses on a pure, testable simulation engine. API and
visualization layers are scaffolded as future modules.

## Monorepo

```text
engine/   Clojure simulation core
api/      Future Ring + Reitit HTTP/WebSocket layer
web/      Future Angular + D3 visualization layer
docs/     Roadmap and architecture notes
examples/ Example simulations
```

## Engine Features

- immutable entity model
- discrete ticks and event queue
- deterministic timeline replay
- pure reaction transformations
- seeded weighted probability
- graph propagation and neighbor influence
- small scientific DSL via `defreaction`

## Run

Install the Clojure CLI, then:

```bash
clojure -M:demo
clojure -M:test
clojure -M:api
```

This repository intentionally starts dependency-light: the engine uses only
Clojure/JVM standard capabilities so the simulation concepts stay visible.
