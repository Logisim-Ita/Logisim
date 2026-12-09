# Revisão 3 — Etapa 19: otimização da simulação lógica

## Escopo da revisão

Esta revisão reexaminou a alteração de `Propagator.stepInternal()` em relação à implementação-base da etapa 18, revisão 3. O objetivo foi conferir a equivalência da identificação de eventos repetidos e reduzir parte do custo de consultas da estrutura aninhada introduzida na revisão 2.

## Ajuste aplicado

Foi acrescentado um pequeno cache local para o último par de referências `CircuitState`/`Component` processado e seu respectivo `HashSet<Location>`.

- Quando eventos consecutivos usam exatamente as mesmas instâncias de estado e componente, o código reutiliza diretamente o conjunto de localizações, evitando duas consultas a mapas.
- Quando qualquer uma das referências muda, a busca normal nos mapas é executada.
- O cache usa identidade (`==`) apenas como atalho. A recuperação principal continua sendo feita por `HashMap`, que preserva as regras `equals()`/`hashCode()` para chaves iguais que sejam objetos diferentes.
- O conjunto continua sendo atualizado por `HashSet.add()`, em uma única operação de verificação/inserção.

## Conferência de equivalência

A implementação original considera um evento repetido quando `ComponentPoint.equals()` retorna verdadeiro. Esse método compara `cause.equals()` e `loc.equals()`. A estrutura aninhada faz a mesma comparação em duas etapas: `HashMap` para `Component` e `HashSet` para `Location`.

A estrutura externa continua usando `CircuitState` como chave de `HashMap`, tal como antes. Portanto, para objetos que respeitam o contrato Java de `equals()` e `hashCode()`, a classificação de duplicatas é equivalente. O cache por identidade não altera essa regra: ele só reutiliza um conjunto já localizado quando as duas referências são literalmente as mesmas; nos demais casos, a busca por igualdade continua acontecendo.

## O que não foi alterado

- Fila de prioridade e ordenação dos eventos (`time` e `serialNumber`).
- A quantidade de ciclos de propagação e o limite de oscilação.
- A combinação dos valores em `computeValue()`.
- A atualização de `causes`, pontos sujos e componentes sujos.
- Atrasos, ruído aleatório, clocks, portas, latches, flip-flops, splitters e subcircuitos.

## Limites e validação

A revisão é estática e inclui um teste isolado de equivalência da classificação de eventos com chaves iguais e diferentes. Esse teste não substitui a compilação integral nem a execução do Logisim.

Não há benchmark confiável nesta revisão. O cache pode ajudar quando eventos consecutivos compartilham estado e componente; quando isso não ocorre, há uma comparação de referências adicional. O ganho real depende do padrão de eventos dos circuitos e precisa ser medido no ambiente de execução.

A estrutura aninhada pode ter custo de memória maior em circuitos com muitos componentes que geram eventos em poucos pontos cada. A revisão não afirma que essa abordagem será sempre mais rápida ou usará menos memória que a estrutura original.

## Testes recomendados no aplicativo

- Circuitos combinacionais em cascata.
- Muitos eventos do mesmo componente e estado no mesmo instante lógico.
- Eventos alternados entre componentes e estados diferentes.
- Múltiplas causas dirigindo a mesma localização.
- Contadores, clocks, latches e flip-flops.
- Subcircuitos aninhados.
- Circuitos com realimentação e detecção de oscilação.
