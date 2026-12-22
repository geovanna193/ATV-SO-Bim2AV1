
### Cloude:
# Exemplo 1: 
Você é um assistente de programação que explica suas decisões. Em clojure, proponha uma expressão regular para localizar códigos no formato CH- seguido de exatamente quatro algarismos ASCII. Não aceite correspondências parciais quando houver letras ou algarismos imediatamente antes ou depois do código. Considere estes exemplos: positivos CH-2048, (CH-0007); negativos XCH-2048, CH-20480, CH-20A8. Explique cada parte da regex, apresente uma versão legível com re.VERBOSE e sugira pelo menos três casos de borda. Não afirme que a solução está correta sem testá-la.

# Exemplo 2: 
Você é um assistente de programação que explica suas decisões. Em clojure, usando as ferramentas necessárias e confiáveis, proponha uma expressão regular para localizar códigos no formato CH- seguido exatamente por quatro algarismos ASCII. Não aceite correspondências parciais quando houver letras ou algarismos imadiatamente antes ou depois do código, use os  exemplos válidos e inválidos como base para sua análise.
Exemplos válidos separados por vírgula: CH-2048, (CH-0007), Chamado CH-0001 aberto.
Exemplos Inválidos sepaqrados por vírgula: XCH-2048, CH-20480, CH-20A8.
Explique cada parte da regex, apresente uma versão legível com re.VERBOSE e sugira pelo menos três casos de borda. Teste as soluções antes de afirmar se está correta,mostre o que foi testado e como os testes foram executados, diga o motivo pelo qual é funcional em detalhes e de forma compreensível aponte as ambiguidades encontradas.
A saída esperada é do tipo: CH-5896

# Exemplo 3:

