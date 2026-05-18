(ns rsse.engine-test-runner
  (:require [clojure.test :as test]
            [rsse.engine.sim-test]
            [rsse.engine.probability-test]
            [rsse.engine.graph-test]
            [rsse.engine.dsl-test]
            [rsse.api.http-test]))

(defn -main
  [& _]
  (let [result (test/run-tests 'rsse.engine.sim-test
                               'rsse.engine.probability-test
                               'rsse.engine.graph-test
                               'rsse.engine.dsl-test
                               'rsse.api.http-test)]
    (when (pos? (+ (:fail result) (:error result)))
      (System/exit 1))))
