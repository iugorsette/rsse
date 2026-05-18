# RSSE API

Ring + Reitit module exposing the simulation engine as EDN over HTTP.

Implemented endpoints:

- `POST /simulations`
- `POST /simulations/:id/tick`
- `GET /simulations/:id/state`
- `GET /simulations/:id/timeline`
- `GET /simulations/:id/graph`
- `POST /simulations/:id/events`

The API should remain thin: validate requests, call the Clojure engine, and
serialize immutable simulation states for clients.

Run locally:

```bash
clojure -M:api
```

The server listens on port `3000` by default.
