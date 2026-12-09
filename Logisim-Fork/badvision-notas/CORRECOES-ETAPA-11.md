# BadVision Mocha — Etapa 11

## Objetivo
Adotar a paleta Catppuccin Mocha indicada pelo usuário e revisar formas de portas lógicas que eram desenhadas somente com contorno.

## Paleta
- Canvas: `#1E1E2E`
- Painéis: `#313244`
- Superfície/grade: `#45475A`
- Roxo escuro: `#58427C`
- Lilás de destaque: `#CBA6F7`
- Texto claro: `#CDD6F4`
- Azul: `#89B4FA`
- Ciano: `#94E2D5`
- Coral de erro: `#F38BA8`

## Pintura revisada
- NOT: preenchimento da área triangular, preservando coordenadas estreitas/largas e a bolha.
- OR/NOR: preenchimento do corpo original e da extensão usada para várias entradas; os contornos originais continuam desenhados.
- XOR/XNOR: preenchimento do corpo e da extensão deslocada, mantendo o deslocamento de 10 unidades do desenho original.
- Buffer: preenchimento do triângulo, mantendo os pontos originais (0,0), (-19,-7), (-19,7).
- Controlled Buffer: usa a mesma pintura do Buffer; Controlled Inverter continua usando a forma NOT.
- AND/NAND: mantém o método e dimensões já existentes nesta base; sem alteração de bounds ou pinos nesta etapa.

## Comparação com o Logisim-ITA oficial
Foram consultadas as implementações oficiais de `PainterShaped.java`, `NotGate.java`, `Buffer.java`, `ControlledBuffer.java`, `AndGate.java`, `NandGate.java`, `NorGate.java` e `XnorGate.java` no repositório `Logisim-Ita/Logisim`.

As mudanças desta etapa limitam-se à pintura/cores. Não foram alterados `getOffsetBounds`, configuração de portas, offsets de pinos, atributos, propagação ou serialização dos circuitos.

## Validação
- Inspeção estática dos arquivos modificados concluída.
- Nenhuma compilação Maven ou validação visual foi executada neste ambiente.
- Teste necessário no sistema do usuário: portas estreitas/largas, 2+ entradas, facing nas quatro direções, AND/NAND, OR/NOR, XOR/XNOR, Buffer e Controlled Buffer/Inverter.
