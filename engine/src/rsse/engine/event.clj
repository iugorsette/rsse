(ns rsse.engine.event)

(defn schedule
  [sim event]
  (update sim :sim/events conj event))

(defn due-events
  [sim]
  (->> (:sim/events sim)
       (filter #(<= (:event/tick %) (:sim/tick sim)))
       (sort-by :event/tick)
       vec))

(defn remove-due
  [sim due]
  (let [due-ids (set (map :event/id due))]
    (update sim :sim/events
            (fn [events]
              (vec (remove #(contains? due-ids (:event/id %)) events))))))
