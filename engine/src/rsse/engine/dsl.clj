(ns rsse.engine.dsl)

(defmacro defreaction
  "Defines a reaction spec as data. The engine can later compile richer specs."
  [name spec]
  `(def ~name
     (assoc ~spec :reaction/name ~(keyword name))))
