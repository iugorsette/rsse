(ns rsse.engine.sim-test
  (:require [clojure.test :refer [deftest is testing]]
            [rsse.engine.sim :as sim]))

(def base
  (sim/create {:entities [{:entity/id "mol-1"
                           :entity/type :molecule
                           :entity/name :glucose
                           :entity/energy 50
                           :entity/state :stable}
                          {:entity/id "mol-2"
                           :entity/type :molecule
                           :entity/name :atp
                           :entity/energy 30
                           :entity/state :charged}]}))

(deftest scheduled-events-advance-with-time
  (let [result (-> base
                   (sim/schedule {:event/id "evt-1"
                                  :event/type :mutation
                                  :event/tick 1
                                  :event/entities ["mol-1"]
                                  :event/payload {:state :reactive}})
                   (sim/schedule {:event/id "evt-2"
                                  :event/type :decay
                                  :event/tick 2
                                  :event/entities ["mol-2"]
                                  :event/payload {:energy-loss 7}})
                   (sim/run 2))]
    (testing "events mutate immutable state through pure transformations"
      (is (= :reactive (get-in result [:sim/entities "mol-1" :entity/state])))
      (is (= 23 (get-in result [:sim/entities "mol-2" :entity/energy]))))
    (testing "timeline records one snapshot per tick"
      (is (= [1 2] (mapv :timeline/tick (:sim/timeline result))))
      (is (= ["evt-1"] (mapv :event/id (:timeline/events (first (:sim/timeline result)))))))))

(deftest replay-returns-historical-snapshots
  (let [result (sim/run base 3)]
    (is (= [1 2] (mapv :timeline/tick (sim/replay result 2))))))
