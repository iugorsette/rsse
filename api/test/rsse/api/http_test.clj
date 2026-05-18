(ns rsse.api.http-test
  (:require [cheshire.core :as json]
            [clojure.edn :as edn]
            [clojure.test :refer [deftest is testing]]
            [rsse.api.http :as http]
            [rsse.api.store :as store])
  (:import [java.io ByteArrayInputStream]))

(defn request
  ([method uri] (request method uri nil))
  ([method uri body]
   (cond-> {:request-method method
            :uri uri
            :headers {"accept" "application/edn"}}
     body (assoc :body (ByteArrayInputStream. (.getBytes (pr-str body) "UTF-8"))))))

(defn json-request
  [method uri body]
  {:request-method method
   :uri uri
   :headers {"accept" "application/json"
             "content-type" "application/json"}
   :body (ByteArrayInputStream. (.getBytes (json/generate-string body) "UTF-8"))})

(defn parse-body
  [response]
  (edn/read-string (:body response)))

(deftest simulation-api-lifecycle
  (let [store (store/create-store)
        app (http/app store)
        create-response (app (request :post "/simulations"
                                      {:entities [{:entity/id "glucose"
                                                   :entity/type :molecule
                                                   :entity/name :glucose
                                                   :entity/energy 50
                                                   :entity/state :stable}]}))
        created (parse-body create-response)
        id (:simulation/id created)]
    (testing "creates a simulation"
      (is (= 201 (:status create-response)))
      (is (= "sim-1" id))
      (is (= 0 (:sim/tick created))))

    (testing "schedules an event"
      (let [response (app (request :post (str "/simulations/" id "/events")
                                   {:event/id "evt-1"
                                    :event/type :mutation
                                    :event/tick 1
                                    :event/entities ["glucose"]
                                    :event/payload {:state :reactive}}))]
        (is (= 201 (:status response)))
        (is (= ["evt-1"] (mapv :event/id (:sim/events (parse-body response)))))))

    (testing "advances a tick through the engine"
      (let [response (app (request :post (str "/simulations/" id "/tick")))
            body (parse-body response)]
        (is (= 200 (:status response)))
        (is (= 1 (:sim/tick body)))
        (is (= :reactive (get-in body [:sim/entities "glucose" :entity/state])))))

    (testing "reads state, timeline and graph"
      (is (= 200 (:status (app (request :get (str "/simulations/" id "/state"))))))
      (is (= 1 (count (parse-body (app (request :get (str "/simulations/" id "/timeline")))))))
      (is (= {:graph/nodes #{}
              :graph/edges {}}
             (parse-body (app (request :get (str "/simulations/" id "/graph")))))))))

(deftest missing-simulation-returns-404
  (let [app (http/app (store/create-store))
        response (app (request :get "/simulations/missing/state"))]
    (is (= 404 (:status response)))
    (is (= {:error/message "Simulation not found: missing"}
           (parse-body response)))))

(deftest json-clients-can-use-the-api
  (let [store (store/create-store)
        app (http/app store)
        response (app (json-request :post "/simulations"
                                    {"entities" [{"entity/id" "glucose"
                                                  "entity/type" "molecule"
                                                  "entity/name" "glucose"
                                                  "entity/energy" 50
                                                  "entity/state" "stable"}]}))
        body (json/parse-string (:body response))]
    (is (= 201 (:status response)))
    (is (= "application/json; charset=utf-8" (get-in response [:headers "content-type"])))
    (is (= "sim-1" (get body "simulation/id")))
    (is (= "stable" (get-in body ["sim/entities" "glucose" "entity/state"])))))
