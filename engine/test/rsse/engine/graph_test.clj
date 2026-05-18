(ns rsse.engine.graph-test
  (:require [clojure.test :refer [deftest is]]
            [rsse.engine.graph :as graph]
            [rsse.engine.sim :as sim]))

(deftest graph-propagates-energy-to-neighbors
  (let [state (sim/create {:entities [{:entity/id "a" :entity/energy 100}
                                      {:entity/id "b" :entity/energy 0}
                                      {:entity/id "c" :entity/energy 0}]
                           :graph (-> graph/empty-graph
                                      (graph/add-edge "a" "b")
                                      (graph/add-edge "a" "c"))})
        result (graph/propagate-energy state "a" 0.2)]
    (is (= 80.0 (get-in result [:sim/entities "a" :entity/energy])))
    (is (= 10.0 (get-in result [:sim/entities "b" :entity/energy])))
    (is (= 10.0 (get-in result [:sim/entities "c" :entity/energy])))))
