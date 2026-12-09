# Revisão 1 — Etapa 19: otimização da simulação lógica

## Resultado da revisão

A primeira implementação foi reavaliada contra a versão-base da etapa 18, revisão 3. A alteração original trocava um `HashSet<ComponentPoint>` por mapas/conjuntos aninhados (`CircuitState -> Component -> Location`). Embora removesse a alocação de `ComponentPoint` por evento, essa estrutura também criava estruturas adicionais por estado e por componente. Em circuitos com muitos componentes distintos, esse custo poderia reduzir ou anular o benefício esperado.

## Ajuste aplicado

A revisão 1 retorna à estrutura original de `HashMap<CircuitState, HashSet<ComponentPoint>>`, preservando o comportamento e a organização de dados anteriores. A diferença é que `stepInternal()` agora cria um único objeto `ComponentPoint` reutilizável como sonda de consulta durante o passo:

1. Atualiza-se a sonda com a causa e a localização do evento atual.
2. `HashSet.contains()` verifica se o par já foi processado.
3. Se for repetido, o evento é ignorado sem alocar outro objeto.
4. Se for novo, é criado um `ComponentPoint` independente e imutável na prática (não será mais alterado) e inserido no conjunto.

A sonda nunca é inserida no conjunto. Portanto, suas alterações não modificam as chaves armazenadas nem quebram a estrutura de hash.

## Preservação de comportamento

- A comparação continua usando `Component.equals()` e `Location.equals()`, como na classe original.
- O cálculo de `hashCode()` continua idêntico ao da implementação original.
- O conjunto continua separado por `CircuitState` e reiniciado a cada chamada de `stepInternal()`.
- A fila de prioridade, a ordem serial dos eventos, os atrasos, a combinação de valores, a propagação de pontos/componentes sujos e a detecção de oscilação não foram modificados.
- Nenhum componente, porta lógica, clock, splitter, subcircuito ou regra de simulação teve sua lógica alterada.

## Limites da conclusão

Esta mudança evita a criação de `ComponentPoint` para eventos duplicados. Para pares novos, continua sendo necessário criar uma chave estável para o conjunto. O benefício depende da frequência de eventos duplicados; não há benchmark disponível para afirmar um ganho percentual. A implementação também faz uma consulta `contains()` antes de `add()` para evitar a alocação desnecessária em duplicatas.

A revisão foi estática. Não foi possível executar Maven, compilar o projeto completo nem testar circuitos na interface neste ambiente. A validação funcional e a medição de desempenho continuam pendentes no computador de desenvolvimento.

## Testes recomendados

- Portas combinacionais em cascata.
- Vários eventos da mesma causa/localização no mesmo instante lógico.
- Contadores e clocks.
- Latches e flip-flops.
- Subcircuitos aninhados.
- Múltiplas causas dirigindo a mesma localização.
- Circuitos com realimentação e casos de oscilação.
