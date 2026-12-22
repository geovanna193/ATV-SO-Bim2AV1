(ns codigo-test-v2
  (:require [clojure.test :refer [deftest is testing run-tests successful?]]))

(def codigo-re
  #"(?<![\p{L}\p{N}_])CH-[0-9]{4}(?![\p{L}\p{N}_])")

(def codigo-re-x
  #"(?x)
    (?<! [\p{L}\p{N}_] )  # nada de letra/numero/underscore imediatamente antes
    CH-                   # prefixo literal, maiusculo
    [0-9]{4}              # exatamente 4 algarismos ASCII
    (?! [\p{L}\p{N}_] )   # nada de letra/numero/underscore imediatamente depois
  ")

(def variantes {"uma linha" codigo-re "verbose (?x)" codigo-re-x})

;; TODOS os conjuntos: [rotulo entrada esperado]; esperado = vetor ou nil
(def exemplos
  [["enunciado: CH-2048"                "CH-2048"                ["CH-2048"]]
   ["enunciado: (CH-0007)"              "(CH-0007)"              ["CH-0007"]]
   ["enunciado: Chamado CH-0001 aberto" "Chamado CH-0001 aberto" ["CH-0001"]]
   ["enunciado: XCH-2048"               "XCH-2048"               nil]
   ["enunciado: CH-20480"               "CH-20480"               nil]
   ["enunciado: CH-20A8"                "CH-20A8"                nil]])

(def bordas
  [["inicio e fim da string"           "CH-0000"                     ["CH-0000"]]
   ["colchetes e virgula"              "[CH-2048],CH-0001"           ["CH-2048" "CH-0001"]]
   ["quebra de linha e tab"            "CH-2048\nCH-0001\tCH-0002"   ["CH-2048" "CH-0001" "CH-0002"]]
   ["ponto final colado"               "Veja CH-2048."               ["CH-2048"]]
   ["3 algarismos"                     "CH-204"                      nil]
   ["5 algarismos"                     "CH-20480"                    nil]
   ["sem hifen"                        "CH2048"                      nil]
   ["algarismo antes"                  "1CH-2048"                    nil]
   ["letra depois"                     "CH-2048A"                    nil]
   ["algarismos fullwidth (nao ASCII)" "CH-\uFF12\uFF10\uFF14\uFF18" nil]
   ["string vazia"                     ""                            nil]])

(def underscore
  [["_ depois"                          "CH-2048_"        nil]
   ["_ antes"                           "_CH-2048"        nil]
   ["__ dos dois lados"                 "__CH-2048__"     nil]
   ["_ depois, seguido de letra"        "CH-2048_X"       nil]
   ["_ entre dois codigos"              "CH-2048_CH-0001" nil]
   ["_ separado por espaco (permitido)" "CH-2048 _"       ["CH-2048"]]
   ["_ separado por espaco antes"       "_ CH-2048"       ["CH-2048"]]
   ["permitidos: espaco"                " CH-2048 "       ["CH-2048"]]
   ["permitidos: hifen"                 "-CH-2048-"       ["CH-2048"]]
   ["permitidos: ponto"                 ".CH-2048."       ["CH-2048"]]
   ["permitidos: virgula"               ",CH-2048,"       ["CH-2048"]]
   ["permitidos: parenteses"            "(CH-2048)"       ["CH-2048"]]
   ["permitidos: colchetes"             "[CH-2048]"       ["CH-2048"]]])

(def regressao
  [["regressao: (CH-0007)"              "(CH-0007)"             ["CH-0007"]]
   ["regressao: CH-2048,CH-0001"        "CH-2048,CH-0001"       ["CH-2048" "CH-0001"]]
   ["regressao: ÉCH-2048"               "\u00C9CH-2048"         nil]
   ["regressao: CH-2048É"               "CH-2048\u00C9"         nil]
   ["regressao: Chamado CH-0001 aberto" "Chamado CH-0001 aberto" ["CH-0001"]]
   ["regressao: CH-2048-CH-0001"        "CH-2048-CH-0001"       ["CH-2048" "CH-0001"]]])

(defn encontrados [re s] (some-> (re-seq re s) vec))

(defn confere [conjunto]
  (doseq [[nome re] variantes
          [rotulo entrada esperado] conjunto]
    (testing (str nome " / " rotulo " / " (pr-str entrada))
      (is (= esperado (encontrados re entrada))))))

(deftest exemplos-do-enunciado (confere exemplos))
(deftest casos-de-borda (confere bordas))
(deftest underscore-invalida (confere underscore))
(deftest regressao-do-comportamento-anterior (confere regressao))

(def todos (concat exemplos bordas underscore regressao))

(deftest versoes-equivalentes
  (doseq [[_ entrada _] todos]
    (is (= (re-seq codigo-re entrada) (re-seq codigo-re-x entrada))
        (pr-str entrada))))

(def tokens ["CH-" "CH-2048" "CH-204" "20" "0" "A" "_" "\u00C9" " " "-" "(" "." "\u0301"])
(defn sequencias [n]
  (reduce (fn [acc _] (for [p acc t tokens] (str p t))) [""] (range n)))

(deftest versoes-equivalentes-combinatorio
  (let [entradas (mapcat sequencias (range 1 5))
        com-match (atom 0)]
    (doseq [s entradas]
      (let [a (re-seq codigo-re s) b (re-seq codigo-re-x s)]
        (when a (swap! com-match inc))
        (when-not (= a b) (is (= a b) (pr-str s)))))
    (is (pos? @com-match))
    (is (= 30940 (count entradas)))))

(let [r (run-tests 'codigo-test-v2)]
  (when-not (successful? r) (System/exit 1)))