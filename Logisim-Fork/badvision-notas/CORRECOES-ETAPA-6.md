# Logisim-ITA BadVision — Etapa 6

## Objetivo

Continuar a revisão visual com correções localizadas, ampliar a paleta sem perder a identidade BadVision e manter a lógica dos circuitos intacta.

## Varredura estática

Foi feita uma busca por cores fixas em componentes de memória, entrada/saída e ligação. As ocorrências encontradas não são automaticamente defeitos: várias representam cores funcionais (LEDs, estados, sinais e valores). A revisão deve distinguir cores decorativas de cores semânticas antes de substituí-las.

## Alterações desta etapa

- `BadVisionTheme.java`: adicionadas cores complementares menta, azul e âmbar; definidos tons próprios para trilho, controle e contorno do slider.
- `PainterShaped.java`: a porta NOT, no tema BadVision, agora usa triângulo preenchido e contorno profundo; a bolha de inversão permanece separada e vazada. O desenho original é preservado fora do tema.
- `Slider.java`: trilho e controle deslizante passam a usar cores complementares; o valor numérico usa texto lavanda no tema. Fora do tema, as cores originais permanecem.
- `BitExtender.java`: os textos internos passam a usar lavanda no tema, evitando letras escuras sobre o preenchimento escuro. O fundo é tratado pelo desenho centralizado de limites em `ComponentDrawContext`.

## Pontos ainda pendentes

- Comparar visualmente a dimensão da AND com a NAND/AND com bolha e ajustar somente após confirmar os parâmetros geométricos recebidos pelo método de pintura.
- Revisar preenchimento/contraste de componentes de memória e outros componentes com `Color.WHITE`/`Color.BLACK`, preservando cores funcionais.
- Aplicar e validar a cor complementar nos fios em repouso sem substituir cores que representam estados lógicos.
- Revisar os demais componentes da biblioteca visualmente.

## Integridade

Nenhuma lógica de propagação, portas/pinos, atributos, formato `.circ` ou comportamento de interação foi intencionalmente alterado.

## Validação

Alterações inspecionadas estaticamente. Não foi possível compilar ou executar o projeto neste ambiente; a compilação e validação visual continuam pendentes no ambiente do usuário. Testar NOT estreita/larga, slider em diferentes valores e Bit Extender com os quatro modos (zero, one, sign e input).
