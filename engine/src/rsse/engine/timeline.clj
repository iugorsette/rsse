(ns rsse.engine.timeline)

(defn snapshot
  [sim events]
  {:timeline/tick (:sim/tick sim)
   :timeline/events (vec events)
   :timeline/entities (:sim/entities sim)
   :timeline/graph (:sim/graph sim)})

(defn record
  [sim events]
  (update sim :sim/timeline conj (snapshot sim events)))

(defn replay
  "Returns timeline snapshots up to and including tick."
  [sim tick]
  (->> (:sim/timeline sim)
       (filter #(<= (:timeline/tick %) tick))
       vec))
