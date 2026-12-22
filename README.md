# ATV-SO-Bim2AV1
Atividade avaliativa 1 do segundo bimestre de sistemas operacionais.
A regex foi:
#"(?<![\p{L}\p{N}])CH-[0-9]{4}(?![\p{L}\p{N}])"

O código de teste foi (teste_regex.clj):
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

Ao executar com `clojure -M teste_regex.clj`, 9 casos passaram e 2 falharam:
- Entrada "CH-2048_": obtido [CH-2048], esperado []
- Entrada "_CH-2048": obtido [CH-2048], esperado []


# Saída do terminal:
teste1.png

 ## Diagnóstico e prompt de refinamento:
Apesar de estar com a saída correta, no promtpt não está definido o que conta como letra ou algarismo, não está listado o que continua permitido ao redor e os exemplos não cobriam os limites do requisito.

**Prompt de refinamento1:** Você é um assistente de programação que explica suas decisões.
Contexto: Clojure (regex do Java, usando re-seq).
Tarefa: proponha uma expressão regular que localize códigos no formato
"CH-" seguido de exatamente quatro algarismos ASCII (0 a 9).
Requisito de limites: não aceite o código se houver letra ou algarismo
imediatamente antes ou depois dele. Pontuação e espaços ao redor são
permitidos. O resultado deve conter apenas o código, sem os caracteres ao redor.
Exemplos (entrada -> resultado esperado do re-seq):
- "CH-2048" -> ("CH-2048")
- "(CH-0007)" -> ("CH-0007")
- "Chamado CH-0001 aberto" -> ("CH-0001")
- "XCH-2048" -> ()
- "CH-20480" -> ()
- "CH-20A8" -> ()
Formato da resposta:
1. A regex em uma linha e uma versão legível com a flag (?x) e comentários.
2. Explicação de cada parte.
3. Pelo menos três casos de borda, incluindo válidos e inválidos.
4. Um código de teste em Clojure com todos os exemplos acima.
5. Liste as ambiguidades que você encontrou (ex.: minúsculas, hífen após o código) em vez de decidir sozinho.
Não afirme que a solução está correta sem testá-la. Diga explicitamente o que você executou de fato e o que apenas analisou.

O código de teste foi (codigo_test.clj):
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
   ["string vazia"                     ""                              nil]])

(deftest casos-de-borda
  (doseq [[nome re] variantes
          [rotulo entrada esperado] bordas]
    (testing (str nome " / " rotulo)
      (is (= esperado (some-> (re-seq re entrada) vec))))))

(deftest versoes-equivalentes
  (doseq [[_ entrada _] (concat exemplos bordas)]
    (is (= (re-seq codigo-re entrada) (re-seq codigo-re-x entrada)))))

(let [r (run-tests 'codigo-test)]
  (System/exit (if (successful? r) 0 1)))
 # Saída do terminal:
teste2.png

 ## Diagnóstico e prompt de refinamento:
A execução foi correta porém faltou ajuste nos casos de borda (preferi acrescentar casos com underscore) e no teste de equivalência (para comparar as duas regex em todos os casos).

EX:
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


**Prompt de refinamento3:**
A regex anterior foi (versão em uma linha):
#"(?<![\p{L}\p{N}])CH-[0-9]{4}(?![\p{L}\p{N}])"

e a versão com (?x):
#"(?x)
    (?<! [\p{L}\p{N}] )   # nada de letra/numero imediatamente antes
    CH-                   # prefixo literal, maiusculo
    [0-9]{4}              # exatamente 4 algarismos ASCII
    (?! [\p{L}\p{N}] )    # nada de letra/numero imediatamente depois
  "

O código de teste foi (codigo_test.clj):
[cole o arquivo completo]

Executei localmente com `clojure -M codigo_test.clj`. A saída foi:
[cole aqui a saída real do terminal, com as falhas]

Resumo dos resultados que identifiquei:
- Entrada "CH-2048_": obtido ["CH-2048"], esperado nil (falhou nas duas versões)
- Entrada "_CH-2048": obtido ["CH-2048"], esperado nil (falhou nas duas versões)
- Todos os outros casos passaram, inclusive "ÉCH-2048" e os 6 exemplos do
  enunciado.

Causa que identifiquei: meu prompt inicial não definia se o underscore
invalida o código. Como "_" não é letra nem algarismo, ele foi aceito. Agora o
requisito é: um underscore imediatamente antes ou depois do código também
invalida a correspondência. Continuam permitidos ao redor do código: espaço,
hífen, ponto, vírgula, parênteses e colchetes.

Tarefa 1 (regex):
Explique a causa provável da falha, proponha a menor alteração necessária nas
duas versões (uma linha e (?x)) e confirme se as duas continuam equivalentes.
Mantenha a distinção entre letras Unicode e ASCII: "ÉCH-2048" deve continuar
sendo rejeitado. Se pretender usar \w, avise se ele mudaria esse
comportamento no Java.

Tarefa 2 (revisão do meu teste):
Revise também o código de teste e aponte qualquer problema. Em particular,
verifique o teste `versoes-equivalentes`: os `exemplos` têm 2 elementos
([entrada esperado]) e as `bordas` têm 3 ([rotulo entrada esperado]); confirme
se a desestruturação `[_ entrada _]` pega a entrada correta em cada lista e
proponha a correção, se houver erro.

Atualize a lista de testes incluindo os casos do underscore e casos de
regressão que confirmem que a correção não quebrou o comportamento anterior
("(CH-0007)", "CH-2048,CH-0001", "ÉCH-2048", "Chamado CH-0001 aberto",
"CH-2048-CH-0001").

Mostre o que você executou de fato e como; se não conseguir executar, diga
isso explicitamente. Aponte qualquer nova ambiguidade que encontrar.

# Saída do terminal:
teste3.png

 ## Diagnóstico e prompt de refinamento:
A saída está correta, prompt e códigos ajustados.