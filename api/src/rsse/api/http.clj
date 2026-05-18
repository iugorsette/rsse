(ns rsse.api.http
  (:require [reitit.ring :as ring]
            [rsse.api.codec :as codec]
            [rsse.api.store :as store]))

(defn- path-id
  [request]
  (get-in request [:path-params :id]))

(defn- not-found
  [id]
  (codec/error-response 404 (str "Simulation not found: " id)))

(defn- create-simulation
  [store request]
  (codec/edn-response 201 (store/create! store (codec/read-edn-body request))))

(defn- read-state
  [store request]
  (let [id (path-id request)]
    (if-let [simulation (store/get-simulation store id)]
      (codec/edn-response (assoc simulation :simulation/id id))
      (not-found id))))

(defn- read-timeline
  [store request]
  (let [id (path-id request)]
    (if-let [simulation (store/get-simulation store id)]
      (codec/edn-response (:sim/timeline simulation))
      (not-found id))))

(defn- read-graph
  [store request]
  (let [id (path-id request)]
    (if-let [simulation (store/get-simulation store id)]
      (codec/edn-response (:sim/graph simulation))
      (not-found id))))

(defn- tick-simulation
  [store request]
  (let [id (path-id request)]
    (if-let [simulation (store/tick! store id)]
      (codec/edn-response (assoc simulation :simulation/id id))
      (not-found id))))

(defn- schedule-event
  [store request]
  (let [id (path-id request)
        event (codec/read-edn-body request)]
    (if-let [simulation (store/schedule! store id event)]
      (codec/edn-response 201 (assoc simulation :simulation/id id))
      (not-found id))))

(defn app
  ([] (app store/default-store))
  ([store]
   (ring/ring-handler
    (ring/router
     [["/simulations"
       {:post #(create-simulation store %)}]
      ["/simulations/:id/state"
       {:get #(read-state store %)}]
      ["/simulations/:id/timeline"
       {:get #(read-timeline store %)}]
      ["/simulations/:id/graph"
       {:get #(read-graph store %)}]
      ["/simulations/:id/tick"
       {:post #(tick-simulation store %)}]
      ["/simulations/:id/events"
       {:post #(schedule-event store %)}]])
    (ring/create-default-handler))))
