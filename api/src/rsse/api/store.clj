(ns rsse.api.store
  (:require [rsse.engine.sim :as sim]))

(defn create-store
  []
  (atom {:next-id 1
         :simulations {}}))

(def default-store
  (create-store))

(defn- allocate-id
  [state]
  [(str "sim-" (:next-id state))
   (update state :next-id inc)])

(defn create!
  [store config]
  (let [simulation (sim/create config)
        [id state] (allocate-id @store)]
    (swap! store (fn [_]
                   (assoc-in state [:simulations id] simulation)))
    (assoc simulation :simulation/id id)))

(defn get-simulation
  [store id]
  (get-in @store [:simulations id]))

(defn update-simulation!
  [store id f]
  (let [updated (atom nil)]
    (swap! store
           (fn [state]
             (if-let [current (get-in state [:simulations id])]
               (let [next-state (f current)]
                 (reset! updated next-state)
                 (assoc-in state [:simulations id] next-state))
               state)))
    @updated))

(defn tick!
  [store id]
  (update-simulation! store id sim/tick))

(defn schedule!
  [store id event]
  (update-simulation! store id #(sim/schedule % event)))

(defn clear!
  [store]
  (clojure.core/reset! store {:next-id 1
                              :simulations {}}))
