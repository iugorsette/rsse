(ns rsse.engine.entity)

(defn normalize
  "Returns an entity with the required RSSE keys and conservative defaults."
  [entity]
  (merge {:entity/type :unknown
          :entity/energy 0
          :entity/state :stable}
         entity))

(defn index-by-id
  [entities]
  (into {}
        (map (fn [entity]
               (let [normalized (normalize entity)]
                 [(:entity/id normalized) normalized])))
        entities))

(defn update-energy
  [entity delta]
  (update entity :entity/energy (fnil + 0) delta))

(defn set-state
  [entity state]
  (assoc entity :entity/state state))

(defn energy-filter
  "A transducer that keeps entities whose energy is at least min-energy."
  [min-energy]
  (filter #(>= (:entity/energy %) min-energy)))

(defn energy-map
  "A transducer that applies delta energy to every entity passing through it."
  [delta]
  (map #(update-energy % delta)))
