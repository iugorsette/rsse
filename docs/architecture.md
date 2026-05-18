# Architecture

```text
Visualization Layer  Angular + D3
        |
        | REST / WebSocket
        v
Simulation API       Ring + Reitit
        |
        v
Scientific Engine    Clojure core
        |
        +-- Event Engine
        +-- Probability Engine
        +-- Graph Engine
        +-- Reaction Engine
        +-- Timeline Store
```

## Current Implementation Boundary

The implemented code lives in `engine/` and keeps all simulation operations as
plain immutable data transformations. This keeps the scientific model easy to
test before adding process state, HTTP handlers or visualization.

## Data Flow

1. A simulation starts with normalized entities and an optional graph.
2. Events are scheduled for future ticks.
3. Each tick pulls due events from the queue.
4. Reactions transform entity state, energy and graph relationships.
5. A timeline snapshot records the result for replay.
