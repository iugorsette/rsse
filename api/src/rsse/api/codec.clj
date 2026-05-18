(ns rsse.api.codec
  (:require [clojure.edn :as edn]
            [clojure.string :as str]))

(defn read-edn-body
  [request]
  (if-let [body (:body request)]
    (let [raw (slurp body)]
      (if (str/blank? raw)
        {}
        (edn/read-string raw)))
    {}))

(defn edn-response
  ([body] (edn-response 200 body))
  ([status body]
   {:status status
    :headers {"content-type" "application/edn; charset=utf-8"}
    :body (pr-str body)}))

(defn error-response
  [status message]
  (edn-response status {:error/message message}))
