(ns rsse.engine.reaction
  (:require [rsse.engine.entity :as entity]
            [rsse.engine.graph :as graph]
            [rsse.engine.probability :as probability]))

(defn bind
  [sim [a b]]
  (if (and a b)
    (-> sim
        (assoc-in [:sim/entities a :entity/state] :bound)
        (assoc-in [:sim/entities b :entity/state] :bound)
        (update :sim/graph graph/add-edge a b {:edge/type :bind}))
    sim))

(defn decay
  [sim ids {:keys [energy-loss] :or {energy-loss 1}}]
  (reduce (fn [state id]
            (update-in state [:sim/entities id] entity/update-energy (- energy-loss)))
          sim
          ids))

(defn split
  [sim ids]
  (reduce (fn [state id]
            (assoc-in state [:sim/entities id :entity/state] :split))
          sim
          ids))

(defn mutation
  [sim ids {:keys [state] :or {state :mutated}}]
  (reduce (fn [state* id]
            (assoc-in state* [:sim/entities id :entity/state] state))
          sim
          ids))

(defn stochastic
  [sim ids {:keys [seed outcomes]}]
  (let [state (probability/transition seed outcomes)]
    (mutation sim ids {:state state})))

(defn apply-event
  [sim {:event/keys [type entities payload]}]
  (case type
    :bind (bind sim entities)
    :decay (decay sim entities payload)
    :split (split sim entities)
    :mutation (mutation sim entities payload)
    :stochastic (stochastic sim entities payload)
    sim))

(defn apply-events
  [sim events]
  (reduce apply-event sim events))
