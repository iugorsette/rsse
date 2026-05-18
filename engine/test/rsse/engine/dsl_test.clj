(ns rsse.engine.dsl-test
  (:require [clojure.test :refer [deftest is]]
            [rsse.engine.dsl :refer [defreaction]]))

(defreaction glycolysis
  {:input [:glucose :atp]
   :output [:pyruvate :energy]
   :cost 10
   :probability 0.85})

(deftest defreaction-creates-declarative-reaction-data
  (is (= {:reaction/name :glycolysis
          :input [:glucose :atp]
          :output [:pyruvate :energy]
          :cost 10
          :probability 0.85}
         glycolysis)))
