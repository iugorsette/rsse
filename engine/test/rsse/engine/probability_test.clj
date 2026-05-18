(ns rsse.engine.probability-test
  (:require [clojure.test :refer [deftest is]]
            [rsse.engine.probability :as probability]))

(deftest seeded-transitions-are-repeatable
  (let [transitions {:stable 0.2 :reactive 0.8}]
    (is (= (probability/transition 99 transitions)
           (probability/transition 99 transitions)))))

(deftest entropy-measures-distribution-uncertainty
  (is (= 1.0 (probability/entropy {:a 0.5 :b 0.5}))))
