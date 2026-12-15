# Revisão 2 — Etapa 19: otimização da simulação lógica

## Resultado da revisão

A revisão 1 reutilizava uma chave temporária (`ComponentPoint`) para procurar eventos repetidos em um `HashSet`. A abordagem era segura porque a sonda não era inserida no conjunto, mas executava `contains()` e, para eventos inéditos, também `add()`. Isso significava duas consultas à tabela de hash para cada par novo.

## Ajuste aplicado

Nesta revisão, `stepInternal()` volta a organizar os eventos visitados por três níveis:

- `CircuitState` identifica o estado do circuito;
- `Component` identifica a causa do evento;
- `Location` identifica o ponto já processado por aquela causa.

A operação final é um único `HashSet<Location>.add(data.loc)`. O retorno de `add()` informa se a localização já estava registrada, sem precisar executar `contains()` antes. A implementação também elimina completamente a classe auxiliar `ComponentPoint` e suas alocações.

As estruturas internas são criadas sob demanda: um mapa por estado que efetivamente recebe eventos e um conjunto por causa que efetivamente aparece naquele estado durante o instante lógico.

## Equivalência semântica

A chave original `ComponentPoint` considerava dois pares iguais quando `cause.equals()` e `loc.equals()` eram verdadeiros, e calculava o hash como `31 * cause.hashCode() + loc.hashCode()`.

A estrutura aninhada preserva a mesma equivalência: o mapa externo usa `CircuitState.equals()/hashCode()`, o mapa intermediário usa `Component.equals()/hashCode()` e o conjunto interno usa `Location.equals()/hashCode()`. Assim, a decisão de ignorar ou processar um evento continua baseada no mesmo par estado/causa/localização.

Não foram alterados a fila de prioridade, a ordenação serial dos eventos, os atrasos, o cálculo dos valores, a propagação de pontos/componentes sujos, os clocks ou a detecção de oscilação.

## Trade-off e limite da otimização

Esta estrutura remove a alocação de `ComponentPoint` e evita a dupla consulta da revisão 1. Em contrapartida, mantém mapas/conjuntos adicionais por estado e por causa. O custo relativo depende da quantidade de causas distintas e da repetição de eventos em cada circuito; sem benchmark representativo, não é correto afirmar que ela será mais rápida em todos os cenários.

## Validação

Foi feita inspeção estática da alteração e comparação com a implementação anterior. Não foi possível compilar o projeto completo nem executar a interface neste ambiente. Portanto, não há ainda confirmação de equivalência em execução ou ganho medido de desempenho.

## Testes recomendados

- Portas combinacionais em cascata;
- vários eventos da mesma causa/localização no mesmo instante lógico;
- causas distintas dirigindo a mesma localização;
- contadores, clocks, latches e flip-flops;
- subcircuitos aninhados;
- realimentação e casos de oscilação;
- comparação dos valores finais e da sequência de eventos com a versão anterior.
