# Etapa 10 — BadVision Midnight e geometria de referência

## Base de comparação

Foi consultado o repositório público oficial do Logisim-ITA:
https://github.com/Logisim-Ita/Logisim

Arquivos de referência consultados: `PainterShaped.java`, `AbstractGate.java`,
`AndGate.java`, `NandGate.java`, `NotGate.java`, `UniversalRegister.java`,
`BitExtender.java`, `Slider.java` e `Plexers.java`.

## Alterações

- Paleta substituída por uma base neutra carvão/cinza frio, com violeta moderado
  reservado à identidade BadVision e acentos azul, verde mineral e âmbar.
- Cores de estado lógico continuam distintas: TRUE, FALSE, UNKNOWN, ERROR e
  barramentos multi-bit não compartilham a mesma cor.
- `AbstractGate`: restaurados os deslocamentos oficiais `10` e `5` para o corpo
  e a bolha de inversão. O tema não deve alterar dimensões nem alinhamento dos pinos.
- `PainterShaped.paintAnd`: preenchimento acompanha as coordenadas do desenho
  oficial do Logisim-ITA. O contorno original e a extensão vertical para portas
  com muitas entradas permanecem com os mesmos valores e chamadas geométricas.

## Limites desta etapa

Esta é uma revisão direcionada, não uma declaração de que todos os 660 arquivos
Java foram visualmente validados. A pintura dos componentes de memória, splitter,
plexers e demais componentes ainda precisa de inspeção visual no aplicativo.
Nenhuma lógica de propagação, atributo, porta, bounds, posição de pino ou formato
`.circ` foi intencionalmente alterado.

## Validação

- Verificação estática dos valores RGB: todos entre 0 e 255.
- Comparação geométrica de AND/NAND com o repositório oficial Logisim-ITA.
- Compilação Maven e teste visual ainda precisam ser executados no ambiente local.
- Nenhuma alteração foi enviada ao GitHub.
