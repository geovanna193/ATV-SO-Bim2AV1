(ns codigo-test
  (:require [clojure.test :refer [deftest is testing run-tests successful?]]))

(def codigo-re
  #"(?<![\p{L}\p{N}])CH-[0-9]{4}(?![\p{L}\p{N}])")

(def codigo-re-x
  #"(?x)
    (?<! [\p{L}\p{N}] )   # nada de letra/numero imediatamente antes
    CH-                   # prefixo literal, maiusculo
    [0-9]{4}              # exatamente 4 algarismos ASCII
    (?! [\p{L}\p{N}] )    # nada de letra/numero imediatamente depois
  ")

(def variantes {"uma linha" codigo-re "verbose (?x)" codigo-re-x})

;; entrada -> resultado esperado do re-seq (nil = nada encontrado)
(def exemplos
  [["CH-2048"                "(\"CH-2048\")"]
   ["(CH-0007)"              "(\"CH-0007\")"]
   ["Chamado CH-0001 aberto" "(\"CH-0001\")"]
   ["XCH-2048"               "nil"]
   ["CH-20480"               "nil"]
   ["CH-20A8"                "nil"]])

(deftest exemplos-do-enunciado
  (doseq [[nome re] variantes
          [entrada esperado] exemplos]
    (testing (str nome " / " (pr-str entrada))
      (is (= esperado (pr-str (re-seq re entrada)))))))

(def bordas
  [["inicio e fim da string"           "CH-0000"                       ["CH-0000"]]
   ["colchetes e virgula"              "[CH-2048],CH-0001"             ["CH-2048" "CH-0001"]]
   ["quebra de linha e tab"            "CH-2048\nCH-0001\tCH-0002"     ["CH-2048" "CH-0001" "CH-0002"]]
   ["ponto final colado"               "Veja CH-2048."                 ["CH-2048"]]
   ["3 algarismos"                     "CH-204"                        nil]
   ["5 algarismos"                     "CH-20480"                      nil]
   ["sem hifen"                        "CH2048"                        nil]
   ["algarismo antes"                  "1CH-2048"                      nil]
   ["letra depois"                     "CH-2048A"                      nil]
   ["algarismos fullwidth (nao ASCII)" "CH-\uFF12\uFF10\uFF14\uFF18"   nil]
   ["string vazia"                     ""                              nil] 
   ["underscore depois" "CH-2048_" nil]
   ["underscore antes"  "_CH-2048" nil]])
(deftest casos-de-borda
  (doseq [[nome re] variantes
          [rotulo entrada esperado] bordas]
    (testing (str nome " / " rotulo)
      (is (= esperado (some-> (re-seq re entrada) vec))))))

((deftest versoes-equivalentes
   (doseq [entrada (concat (map first exemplos) (map second bordas))]
     (is (= (re-seq codigo-re entrada) (re-seq codigo-re-x entrada)))))

(let [r (run-tests 'codigo-test)]
  (System/exit (if (successful? r) 0 1))))