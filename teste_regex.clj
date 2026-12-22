(def codigo-re
  #"(?<![\p{L}\p{N}])CH-[0-9]{4}(?![\p{L}\p{N}])")

(def casos
  [;; enunciado
   ["CH-2048" ["CH-2048"]]
   ["(CH-0007)" ["CH-0007"]]
   ["Chamado CH-0001 aberto" ["CH-0001"]]
   ["XCH-2048" []]
   ["CH-20480" []]
   ["CH-20A8" []]
   ;; borda
   ["" []]
   ["ÉCH-2048" []]
   ["CH-2048,CH-0001" ["CH-2048" "CH-0001"]]
   ;; desafio: decisão nova, underscore colado invalida o código
   ["CH-2048_" []]
   ["_CH-2048" []]])

(let [falhas (atom 0)]
  (doseq [[texto esperado] casos]
    (let [obtido (vec (re-seq codigo-re texto))
          ok? (= obtido esperado)]
      (when-not ok? (swap! falhas inc))
      (println (if ok? "OK    " "FALHOU") (pr-str texto)
               "obtido:" obtido "esperado:" esperado)))
  (println "Falhas:" @falhas))