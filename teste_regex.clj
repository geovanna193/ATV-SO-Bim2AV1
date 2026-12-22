(def codigo-re
  #"(?<![\p{L}\p{N}_])CH-[0-9]{4}(?![\p{L}\p{N}_])")

(def codigo-re-verbose
  #"(?x)
    (?<![\p{L}\p{N}_])   # sem letra, numero ou _ antes
    CH-                  # prefixo literal
    [0-9]{4}             # quatro algarismos ASCII
    (?![\p{L}\p{N}_])    # sem letra, numero ou _ depois
  ")

(def casos
  [["CH-2048" ["CH-2048"]]
   ["(CH-0007)" ["CH-0007"]]
   ["Chamado CH-0001 aberto" ["CH-0001"]]
   ["XCH-2048" []]
   ["CH-20480" []]
   ["CH-20A8" []]
   ["" []]
   ["ÉCH-2048" []]
   ["CH-2048_" []]
   ["_CH-2048" []]
   ;; extensao: extrair todos os codigos de um texto
   ["CH-2048,CH-0001" ["CH-2048" "CH-0001"]]
   ["CH-2048 CH-2048" ["CH-2048" "CH-2048"]]
   ["Erro em CH-9999." ["CH-9999"]]
   ["CH-2048-CH-0001" ["CH-2048" "CH-0001"]]])

(def falhas (atom 0))

(doseq [re [codigo-re codigo-re-verbose]
        [texto esperado] casos]
  (let [obtido (vec (re-seq re texto))
        ok? (= obtido esperado)]
    (when-not ok? (swap! falhas inc))
    (println (if ok? "OK    " "FALHOU") (pr-str texto)
             "obtido:" obtido "esperado:" esperado)))

(println "Falhas:" @falhas)