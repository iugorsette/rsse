(ns rsse.api.server
  (:require [ring.adapter.jetty :as jetty]
            [rsse.api.http :as http]))

(defn -main
  [& _]
  (let [port (Integer/parseInt (or (System/getenv "PORT") "3000"))]
    (println "RSSE API listening on" port)
    (jetty/run-jetty (http/app) {:port port
                                 :join? true})))
