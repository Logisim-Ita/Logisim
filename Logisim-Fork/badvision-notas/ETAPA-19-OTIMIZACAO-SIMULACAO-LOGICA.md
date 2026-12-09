ETAPA 19 — OTIMIZAÇÃO DA SIMULAÇÃO LÓGICA

Base
- Continuação da etapa 18, revisão 3.
- Escopo desta etapa: reduzir alocações temporárias no processamento de eventos de propagação, sem mudar as regras lógicas ou a ordem dos eventos.

Alteração realizada

1. Propagator.java — controle de eventos já processados no mesmo instante
- Antes, cada evento retirado da fila criava um objeto ComponentPoint temporário para consultar o conjunto de eventos já tratados naquele clock.
- Agora, os eventos tratados são organizados em mapas aninhados: CircuitState -> Component -> conjunto de Location.
- A verificação continua identificando o mesmo par causa/local dentro do mesmo estado e do mesmo clock.
- A classe ComponentPoint foi removida porque não é mais necessária.
- O processamento da fila, a comparação de horários, a serialização dos eventos, os valores propagados e a chamada de processamento dos pontos/componentes sujos permanecem inalterados.

Por que essa mudança é conservadora
- A implementação anterior considerava dois eventos repetidos quando Component.equals() e Location.equals() retornavam igualdade.
- A nova estrutura usa mapas e conjuntos que aplicam essas mesmas regras de igualdade e hash aos mesmos objetos-chave.
- O escopo de visited continua sendo um único stepInternal(), portanto o controle é reiniciado no mesmo limite em que era reiniciado antes.
- Nenhuma porta lógica, componente, atraso, regra de resolução de sinais, limite de oscilação ou comportamento de clock foi alterado.

Impacto esperado
- Evita criar um ComponentPoint novo para cada evento de propagação processado.
- O benefício tende a ser maior quando muitos eventos repetem a mesma combinação de componente e localização durante um mesmo clock.
- A nova estrutura mantém mapas/conjuntos por estado e causa; não há benchmark neste ambiente e não é possível afirmar uma porcentagem de ganho.

O que não foi alterado
- CircuitState.java e o armazenamento de valores/causas.
- PriorityQueue de eventos e SetData.compareTo().
- Cálculo de Value.combine(), delays, ruído aleatório e detecção de oscilação.
- Processamento de fios, splitters, subcircuitos, clocks e geradores programáveis.
- Geometria, desenho e posições dos pinos.

Validação
- Inspeção estática do método stepInternal() antes/depois.
- Conferência de que ComponentPoint não possui outros usos ativos no código.
- Conferência de compatibilidade da sintaxe com Java 8 (tipos genéricos explícitos; sem APIs recentes).
- Não foi possível executar Maven/compilação completa ou abrir o simulador neste ambiente; as dependências Gson e FlatLaf não estão disponíveis no classpath local.
- Não houve teste funcional com circuitos nem benchmark. A validação de equivalência e desempenho em execução ainda depende de testes no computador do usuário.

Testes recomendados
1. Circuito combinacional simples: portas AND, OR e NOT em cascata.
2. Circuito com realimentação e latch/flip-flop, observando estabilidade e temporização.
3. Contadores e circuitos com clock.
4. Subcircuitos aninhados.
5. Circuitos com múltiplas saídas dirigindo o mesmo ponto, para conferir resolução de valores.
6. Circuitos que oscilam, verificando se a detecção continua interrompendo a simulação como antes.

Status
- Primeira implementação da etapa 19 preparada.
- Ainda não é uma etapa aprovada: requer compilação e testes funcionais antes de novas otimizações na simulação.
