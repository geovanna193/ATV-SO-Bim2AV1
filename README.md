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

**Prompt de refinamento:** Você é um assistente de programação que explica suas decisões.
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


