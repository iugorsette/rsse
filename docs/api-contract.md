# API Contract Draft

The API layer will expose engine state without owning simulation behavior.

## Create Simulation

`POST /simulations`

Request:

```edn
{:entities []
 :graph {:graph/nodes #{}
         :graph/edges {}}
 :seed 42}
```

Response:

```edn
{:simulation/id "sim-1"
 :sim/tick 0
 :sim/entities {}
 :sim/events []
 :sim/timeline []}
```

## Advance Tick

`POST /simulations/:id/tick`

Response is the updated simulation state after one discrete tick.

## Read State

`GET /simulations/:id/state`

Returns the current simulation state.

## Read Timeline

`GET /simulations/:id/timeline`

Returns timeline snapshots recorded by the engine.

## Read Graph

`GET /simulations/:id/graph`

Returns nodes and directed edges for D3 rendering.
