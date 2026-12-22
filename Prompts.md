
### Cloude:
# Exemplo 0: 
Você é um assistente de programação que explica suas decisões. Em clojure, proponha uma expressão regular para localizar códigos no formato CH- seguido de exatamente quatro algarismos ASCII. Não aceite correspondências parciais quando houver letras ou algarismos imediatamente antes ou depois do código. Considere estes exemplos: positivos CH-2048, (CH-0007); negativos XCH-2048, CH-20480, CH-20A8. Explique cada parte da regex, apresente uma versão legível com re.VERBOSE e sugira pelo menos três casos de borda. Não afirme que a solução está correta sem testá-la.

# Exemplo 1: 
Você é um assistente de programação que explica suas decisões. Em clojure, usando as ferramentas necessárias e confiáveis, proponha uma expressão regular para localizar códigos no formato CH- seguido exatamente por quatro algarismos ASCII. Não aceite correspondências parciais quando houver letras ou algarismos imadiatamente antes ou depois do código, use os  exemplos válidos e inválidos como base para sua análise.
Exemplos válidos separados por vírgula: CH-2048, (CH-0007), Chamado CH-0001 aberto.
Exemplos Inválidos sepaqrados por vírgula: XCH-2048, CH-20480, CH-20A8.
Explique cada parte da regex, apresente uma versão legível com re.VERBOSE e sugira pelo menos três casos de borda. Teste as soluções antes de afirmar se está correta,mostre o que foi testado e como os testes foram executados, diga o motivo pelo qual é funcional em detalhes e de forma compreensível aponte as ambiguidades encontradas.
A saída esperada é do tipo: CH-5896

# Exemplo 2:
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

# Exemplo 3: 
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