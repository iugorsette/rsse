(ns rsse.engine.demo
  (:require [rsse.engine.graph :as graph]
            [rsse.engine.sim :as sim]))

(defn sample-sim
  []
  (-> (sim/create {:entities [{:entity/id "glucose"
                               :entity/type :molecule
                               :entity/name :glucose
                               :entity/energy 50
                               :entity/state :stable}
                              {:entity/id "atp"
                               :entity/type :molecule
                               :entity/name :atp
                               :entity/energy 30
                               :entity/state :charged}]
                   :graph (graph/add-edge graph/empty-graph "glucose" "atp" {:edge/type :influence})})
      (sim/schedule {:event/id "evt-1"
                     :event/type :mutation
                     :event/tick 1
                     :event/entities ["glucose"]
                     :event/payload {:state :reactive}})
      (sim/schedule {:event/id "evt-2"
                     :event/type :decay
                     :event/tick 2
                     :event/entities ["atp"]
                     :event/payload {:energy-loss 5}})))

(defn -main
  [& _]
  (let [result (sim/run (sample-sim) 2)]
    (println "RSSE demo")
    (println "tick:" (:sim/tick result))
    (println "entities:" (:sim/entities result))
    (println "timeline:" (:sim/timeline result))))
