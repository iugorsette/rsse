# RSSE API

Future Ring + Reitit module.

Planned endpoints:

- `POST /simulations`
- `POST /simulations/:id/tick`
- `GET /simulations/:id/state`
- `GET /simulations/:id/timeline`
- `GET /simulations/:id/graph`

The API should remain thin: validate requests, call the Clojure engine, and
serialize immutable simulation states for clients.
