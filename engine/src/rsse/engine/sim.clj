(ns rsse.engine.sim
  (:require [rsse.engine.entity :as entity]
            [rsse.engine.event :as event]
            [rsse.engine.graph :as graph]
            [rsse.engine.reaction :as reaction]
            [rsse.engine.timeline :as timeline]))

(defn create
  ([] (create {}))
  ([{:keys [entities graph seed]}]
   {:sim/tick 0
    :sim/entities (entity/index-by-id entities)
    :sim/events []
    :sim/timeline []
    :sim/graph (or graph graph/empty-graph)
    :sim/seed (or seed 42)}))

(def schedule event/schedule)

(defn tick
  [sim]
  (let [advanced (update sim :sim/tick inc)
        due (event/due-events advanced)]
    (-> advanced
        (event/remove-due due)
        (reaction/apply-events due)
        (timeline/record due))))

(defn run
  [sim ticks]
  (nth (iterate tick sim) ticks))

(defn replay
  [sim tick]
  (timeline/replay sim tick))
