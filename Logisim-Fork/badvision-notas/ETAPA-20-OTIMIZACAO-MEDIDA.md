# Etapa 20 — Otimização medida (simulação, memória, interface)

Base: BadVision Stage19 Revision3. Tudo aqui foi compilado (javac, Java 8) e medido com um circuito de teste
(subcircuitos aninhados + registradores + somadores). FlatLaf foi substituído por um stub só para conferir a compilação;
compile normalmente com Maven.

## Descoberta importante
A mudança da etapa 19 em `Propagator.java` (mapas aninhados + cache) ficou ~12% MAIS LENTA que o `Propagator.java`
original do Logisim-ITA no benchmark. Ela foi revertida para a versão original.

## Mudanças
1. `CircuitState.java` (simulação) — o gargalo real.
   - Antes: a cada passo da propagação, TODOS os subcircuitos eram visitados, alocando arrays e `HashSet` em cada um.
   - Agora: cada estado tem flags "pode haver pontos/componentes sujos neste ramo"; ramos limpos são pulados.
   - `CopyOnWriteArrayList` (copiava o array inteiro a cada `add`) trocado por `ArrayList` protegida por monitor.
   - `tick()` não entra mais em subcircuitos folha sem clock/gerador.
   - Qualquer evento de edição do circuito marca o estado como pendente (conservador).
2. `Propagator.java` — revertido ao original (mais rápido).
3. `Value.getColor()` / `BadVisionTheme` — cores de sinal viram constantes (antes `new Color` por fio por pintura).
4. `PainterShaped.java` — corpo da porta AND e triângulo da NOT em cache (antes um `GeneralPath` por porta por pintura).
5. `Canvas.java` + `CanvasPaintThread.java` — repintura adaptativa: após um quadro que levou P ms, espera pelo menos
   1,5×P ms antes do próximo (além do período do "refresh rate"). Evita que o desenho lento sufoque a simulação.

## Resultados (2 núcleos, SerialGC)
| Circuito | Antes | Depois |
|---|---|---|
| 16 unidades (~2000 subcircuitos) | ~620 ciclos/s | ~1200 ciclos/s |
| 48 unidades (~6200 subcircuitos) | ~165 ciclos/s | ~265 ciclos/s |

Equivalência: hash dos valores de todos os pontos, de todos os estados, a cada tick, incluindo edição do circuito
durante a simulação (adicionar porta, remover flip-flop) — idêntico antes/depois (`TRACE 6f8708a97f8a31a7`).
Desenho (portas+fios): diferença dentro do ruído no teste headless; o custo é dominado pelo antialiasing do Java2D.

## Memória / JVM
Heap do modelo é pequeno (~12 MB para 2000 subcircuitos). O que pesa é a JVM: `-XX:+UseSerialGC` reduziu o RSS de
~238 MB para ~128 MB sem perder velocidade. Sugestão de execução:
`java -XX:+UseSerialGC -Xms64m -Xmx512m -jar Logisim-ITA.jar`

## Não testado
Interface gráfica real (não há tela aqui): a repintura adaptativa e as portas em cache precisam de teste visual.
Reprodução do benchmark: `bench-etapa-20/Bench.java` (ver comentários; roda headless).
