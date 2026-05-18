(ns rsse.engine.probability)

(defn rng
  [seed]
  (java.util.Random. (long seed)))

(defn weighted-choice
  "Chooses one option from [{:value x :weight n}] using a java.util.Random."
  [^java.util.Random random options]
  (let [total (reduce + (map :weight options))
        target (* (.nextDouble random) total)]
    (loop [remaining options
           acc 0.0]
      (let [{:keys [value weight]} (first remaining)
            next-acc (+ acc weight)]
        (if (or (>= next-acc target) (empty? (rest remaining)))
          value
          (recur (rest remaining) next-acc))))))

(defn transition
  [seed transitions]
  (weighted-choice (rng seed)
                   (map (fn [[value weight]]
                          {:value value :weight weight})
                        transitions)))

(defn entropy
  "Computes Shannon entropy for a probability map."
  [distribution]
  (let [log2 #(/ (Math/log %) (Math/log 2))]
    (- (reduce + (map (fn [[_ probability]]
                        (if (pos? probability)
                          (* probability (log2 probability))
                          0.0))
                      distribution)))))
