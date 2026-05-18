(ns rsse.api.codec
  (:require [cheshire.core :as json]
            [clojure.edn :as edn]
            [clojure.string :as str]))

(def keyword-value-keys
  #{:entity/type
    :entity/name
    :entity/state
    :event/type
    :edge/type
    :state})

(defn- json-request?
  [request]
  (str/includes? (get-in request [:headers "content-type"] "") "application/json"))

(defn- wants-json?
  [request]
  (str/includes? (get-in request [:headers "accept"] "") "application/json"))

(defn- wire-key->domain
  [k]
  (if (and (string? k) (str/includes? k "/"))
    (let [[namespace name] (str/split k #"/" 2)]
      (keyword namespace name))
    (keyword k)))

(declare wire->domain)

(defn- wire-entry->domain
  [[k v]]
  (let [domain-key (wire-key->domain k)]
    [domain-key
     (if (and (contains? keyword-value-keys domain-key) (string? v))
       (keyword v)
       (wire->domain v))]))

(defn wire->domain
  [value]
  (cond
    (map? value) (into {} (map wire-entry->domain) value)
    (vector? value) (mapv wire->domain value)
    (sequential? value) (map wire->domain value)
    :else value))

(defn- domain-key->wire
  [k]
  (if (keyword? k)
    (if-let [namespace (namespace k)]
      (str namespace "/" (name k))
      (name k))
    (str k)))

(defn domain->wire
  [value]
  (cond
    (map? value) (into {} (map (fn [[k v]]
                                 [(domain-key->wire k) (domain->wire v)]))
                       value)
    (keyword? value) (name value)
    (set? value) (mapv domain->wire value)
    (vector? value) (mapv domain->wire value)
    (sequential? value) (mapv domain->wire value)
    :else value))

(defn read-edn-body
  [request]
  (if-let [body (:body request)]
    (let [raw (slurp body)]
      (if (str/blank? raw)
        {}
        (if (json-request? request)
          (wire->domain (json/parse-string raw))
          (edn/read-string raw))))
    {}))

(defn edn-response
  ([body] (edn-response 200 body))
  ([status body]
   {:status status
    :headers {"content-type" "application/edn; charset=utf-8"}
    :body (pr-str body)}))

(defn response
  [request status body]
  (if (wants-json? request)
    {:status status
     :headers {"content-type" "application/json; charset=utf-8"}
     :body (json/generate-string (domain->wire body))}
    (edn-response status body)))

(defn error-response
  [request status message]
  (response request status {:error/message message}))
