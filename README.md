# ATV-SO-Bim2AV1

Atividade avaliativa 1 do segundo bimestre de Sistemas Operacionais: engenharia de prompts e expressões regulares.

**Dupla:** Geovanna Negreiros
**Linguagem:** Clojure (regex do Java, com `re-seq`)

## 1. Requisito e exemplos

Localizar em um texto códigos no formato `CH-` seguido de **exatamente quatro algarismos ASCII** (0 a 9).

- Não pode haver letra, número ou underscore (`_`) colado antes ou depois do código.
- Espaço, hífen, ponto, vírgula, parênteses e colchetes são permitidos ao redor.
- O resultado contém apenas o código. O prefixo `CH-` deve ser maiúsculo.

| Entrada | Resultado esperado |
|---|---|
| `CH-2048` | `CH-2048` |
| `(CH-0007)` | `CH-0007` |
| `Chamado CH-0001 aberto` | `CH-0001` |
| `XCH-2048` | nenhum |
| `CH-20480` | nenhum |
| `CH-20A8` | nenhum |

## 2. Prompt inicial e regex sugerida

```text
Você é um assistente de programação que explica suas decisões. Em clojure, proponha uma expressão regular para localizar códigos no formato CH- seguido de exatamente quatro algarismos ASCII. Não aceite correspondências parciais quando houver letras ou algarismos imediatamente antes ou depois do código. Considere estes exemplos: positivos CH-2048, (CH-0007); negativos XCH-2048, CH-20480, CH-20A8. Explique cada parte da regex, apresente uma versão legível com re.VERBOSE e sugira pelo menos três casos de borda. Não afirme que a solução está correta sem testá-la.
```

**Regex sugerida:**

```clojure
#"(?<![\p{L}\p{N}])CH-[0-9]{4}(?![\p{L}\p{N}])"
```

A explicação da IA segue no diretório respostasIA.

## 3. Testes e contraexemplo

Primeira versão do `teste_regex.clj`, com 11 casos. Execução: `clojure -M teste_regex.clj`.

Resultado: **9 casos passaram e 2 falharam**.

| Entrada | Obtido | Esperado |
|---|---|---|
| `CH-2048_` | `["CH-2048"]` | `[]` |
| `_CH-2048` | `["CH-2048"]` | `[]` |

![Primeira execução](teste1.png)

## 4. Diagnóstico e refinamento

**Diagnóstico inicial:** o prompt não definia o que conta como letra ou algarismo, não listava o que continua permitido ao redor do código, e os exemplos não cobriam todos os limites do requisito.

### Iteração 1: contexto e exemplos

```text
Você é um assistente de programação que explica suas decisões. Em clojure, usando as ferramentas necessárias e confiáveis, proponha uma expressão regular para localizar códigos no formato CH- seguido exatamente por quatro algarismos ASCII. Não aceite correspondências parciais quando houver letras ou algarismos imadiatamente antes ou depois do código, use os exemplos válidos e inválidos como base para sua análise. Exemplos válidos separados por vírgula: CH-2048, (CH-0007), Chamado CH-0001 aberto. Exemplos Inválidos sepaqrados por vírgula: XCH-2048, CH-20480, CH-20A8. Explique cada parte da regex, apresente uma versão legível com re.VERBOSE e sugira pelo menos três casos de borda. Teste as soluções antes de afirmar se está correta,mostre o que foi testado e como os testes foram executados, diga o motivo pelo qual é funcional em detalhes e de forma compreensível aponte as ambiguidades encontradas. A saída esperada é do tipo: CH-5896
```

A explicação da IA segue no diretório respostasIA.

### Iteração 2: formato da resposta e ambiguidades

```text
Você é um assistente de programação que explica suas decisões.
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
```

**Código de teste desta iteração (`codigo_test.clj`):**

```clojure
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
```

![Execução do codigo_test.clj](teste2.png)

**Diagnóstico:** a execução foi correta, mas faltavam ajustes em dois pontos.

1. Não havia casos com underscore. Foram acrescentados em `bordas`:

```clojure
["underscore depois" "CH-2048_" nil]
["underscore antes"  "_CH-2048" nil]
```

2. No teste `versoes-equivalentes`, a desestruturação `[_ entrada _]` pegava o resultado esperado, e não a entrada, na lista `exemplos`. Correção:

```clojure
(deftest versoes-equivalentes
  (doseq [entrada (concat (map first exemplos) (map second bordas))]
    (is (= (re-seq codigo-re entrada) (re-seq codigo-re-x entrada)))))
```

### Iteração 3: contraexemplo do underscore

```text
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
```

**Alteração feita:** o `_` foi incluído nas duas fronteiras da regex.

## 5. Versão final

```clojure
(def codigo-re
  #"(?<![\p{L}\p{N}_])CH-[0-9]{4}(?![\p{L}\p{N}_])")

(def codigo-re-verbose
  #"(?x)
    (?<![\p{L}\p{N}_])   # sem letra, numero ou _ antes
    CH-                  # prefixo literal
    [0-9]{4}             # quatro algarismos ASCII
    (?![\p{L}\p{N}_])    # sem letra, numero ou _ depois
  ")
```

| Parte | O que faz |
|---|---|
| `(?<![\p{L}\p{N}_])` | *Lookbehind* negativo: rejeita letra, número ou `_` antes, sem incluí-lo no resultado. |
| `CH-` | Exige o prefixo literal, em maiúsculas. |
| `[0-9]{4}` | Exige quatro algarismos ASCII. |
| `(?![\p{L}\p{N}_])` | *Lookahead* negativo: rejeita letra, número ou `_` depois. |
| `(?x)` | Permite espaços e comentários, como o `re.VERBOSE` do Python. |

### Resultado final

O `teste_regex.clj` testa os 14 casos nas duas versões da regex (28 verificações). Resultado: **0 falhas**.

![Execução final](teste3.png)

### Limitação, alternativa e desempenho

- **Limitação:** um `É` em forma decomposta (`E` seguido de acento combinante, NFD) antes de `CH-` não bloqueia a correspondência, pois o acento não é letra nem número.
- **Alternativa sem regex:** procurar `CH-` com métodos de string e conferir os quatro algarismos e os caracteres vizinhos. Exige mais código e tratamento manual das bordas.
- **Desempenho:** a repetição tem tamanho fixo e não há quantificadores aninhados, portanto o risco de *backtracking* excessivo (ReDoS) é baixo.

## 6. Declaração de uso de IA

Usamos o Claude (Anthropic) para propor e refinar a regex e os testes, revisar o repositório, indicar a correção final do underscore e organizar este relatório. O teste final foi executado por nós no terminal com Clojure. Nenhum dado pessoal real foi usado nos exemplos de teste.