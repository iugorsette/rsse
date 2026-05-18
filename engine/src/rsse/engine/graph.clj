(ns rsse.engine.graph
  (:require [rsse.engine.entity :as entity]))

(def empty-graph
  {:graph/nodes #{}
   :graph/edges {}})

(defn add-node
  [graph node-id]
  (update graph :graph/nodes conj node-id))

(defn add-edge
  ([graph from to]
   (add-edge graph from to {}))
  ([graph from to attrs]
   (-> graph
       (add-node from)
       (add-node to)
       (assoc-in [:graph/edges from to] attrs))))

(defn neighbors
  [graph node-id]
  (keys (get-in graph [:graph/edges node-id] {})))

(defn propagate-energy
  "Moves a fraction of source energy to outgoing neighbors."
  [sim source-id fraction]
  (let [source (get-in sim [:sim/entities source-id])
        ids (vec (neighbors (:sim/graph sim) source-id))
        amount (double (* (:entity/energy source 0) fraction))
        share (if (seq ids) (/ amount (count ids)) 0.0)]
    (if (seq ids)
      (reduce (fn [state id]
                (update-in state [:sim/entities id] entity/update-energy share))
              (update-in sim [:sim/entities source-id] entity/update-energy (- amount))
              ids)
      sim)))
