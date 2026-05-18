(ns rsse.api.http
  (:require [reitit.ring :as ring]
            [rsse.api.codec :as codec]
            [rsse.api.store :as store]))

(defn- path-id
  [request]
  (get-in request [:path-params :id]))

(defn- not-found
  [request id]
  (codec/error-response request 404 (str "Simulation not found: " id)))

(defn- create-simulation
  [store request]
  (codec/response request 201 (store/create! store (codec/read-edn-body request))))

(defn- read-state
  [store request]
  (let [id (path-id request)]
    (if-let [simulation (store/get-simulation store id)]
      (codec/response request 200 (assoc simulation :simulation/id id))
      (not-found request id))))

(defn- read-timeline
  [store request]
  (let [id (path-id request)]
    (if-let [simulation (store/get-simulation store id)]
      (codec/response request 200 (:sim/timeline simulation))
      (not-found request id))))

(defn- read-graph
  [store request]
  (let [id (path-id request)]
    (if-let [simulation (store/get-simulation store id)]
      (codec/response request 200 (:sim/graph simulation))
      (not-found request id))))

(defn- tick-simulation
  [store request]
  (let [id (path-id request)]
    (if-let [simulation (store/tick! store id)]
      (codec/response request 200 (assoc simulation :simulation/id id))
      (not-found request id))))

(defn- schedule-event
  [store request]
  (let [id (path-id request)
        event (codec/read-edn-body request)]
    (if-let [simulation (store/schedule! store id event)]
      (codec/response request 201 (assoc simulation :simulation/id id))
      (not-found request id))))

(def cors-headers
  {"access-control-allow-origin" "*"
   "access-control-allow-methods" "GET,POST,OPTIONS"
   "access-control-allow-headers" "content-type,accept"})

(defn- wrap-cors
  [handler]
  (fn [request]
    (if (= :options (:request-method request))
      {:status 204
       :headers cors-headers
       :body ""}
      (update (handler request) :headers merge cors-headers))))

(defn app
  ([] (app store/default-store))
  ([store]
   (ring/ring-handler
    (ring/router
     [["/simulations"
       {:post #(create-simulation store %)
        :options identity}]
      ["/simulations/:id/state"
       {:get #(read-state store %)
        :options identity}]
      ["/simulations/:id/timeline"
       {:get #(read-timeline store %)
        :options identity}]
      ["/simulations/:id/graph"
       {:get #(read-graph store %)
        :options identity}]
      ["/simulations/:id/tick"
       {:post #(tick-simulation store %)
        :options identity}]
      ["/simulations/:id/events"
       {:post #(schedule-event store %)
        :options identity}]])
    (ring/create-default-handler)
    {:middleware [wrap-cors]})))
