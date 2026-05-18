# RSSE 12-Week Roadmap

## Weeks 1-2: Functional Foundations

Study sequences, immutable data, function composition, reducers and
transducers. Implement entity transformations as pure functions.

Deliverable: transform collections of scientific entities without global state.

## Weeks 3-4: Core Simulation Engine

Model entities, global simulation state, discrete ticks and scheduled events.

Deliverable: in-memory simulation with scheduled events and tick advancement.

## Week 5: Timeline and Replay

Record snapshots and event traces per tick.

Deliverable: deterministic replay from `T=0` to `T=n`.

## Week 6: Reaction Engine

Represent reactions as pure transformations over simulation state.

Deliverable: `bind`, `decay`, `split` and `mutation` reactions.

## Week 7: Probability Engine

Add weighted outcomes and seeded stochastic choices.

Deliverable: probabilistic simulations that are repeatable with the same seed.

## Week 8: Graph Engine

Model relationships, neighbors, propagation and energetic influence.

Deliverable: energy/event propagation between connected entities.

## Week 9: Scientific DSL

Create declarative reaction definitions.

Deliverable: `defreaction` declarations for inputs, outputs, cost and effects.

## Week 10: API

Expose the engine through Ring + Reitit.

Deliverable: create simulation, tick simulation, read state, timeline and graph.

## Week 11: Angular + D3 Visualization

Show graph, timeline and energy heatmap.

Deliverable: UI consuming the simulation API.

## Week 12: Consolidation

Document examples, polish tests and connect the demo.

Deliverable: small end-to-end simulation with replay and visualization.
