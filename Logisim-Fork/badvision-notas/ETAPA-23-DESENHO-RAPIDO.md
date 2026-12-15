# Etapa 23 — Desenho das portas: corrigido e mais rápido que o ITA original

## O problema (confirmado por medição, não só suspeita)
Na etapa 22 o BadVision desenhava circuitos com muitas portas ~70% mais devagar que o ITA. Isolei a causa:

| Build (800 portas + 1600 fios, 1 quadro) | Tempo |
|---|---|
| ITA original | 15,5–16,5 ms |
| BadVision etapa 22, **tema desligado** | 15,4 ms (igual ao ITA) |
| BadVision etapa 22, tema ligado | 18,9 ms |
| BadVision etapa 22, tema ligado, **sem os preenchimentos** das formas | 15,7 ms (igual ao ITA) |

Ou seja: o recorte por componente (etapa 18), os traços e a troca de cores **não** eram o problema; o custo extra vinha só do
`fill()` antialiased das formas curvas (OR/XOR/AND/NOT/Buffer), feito além do contorno que o ITA já desenhava.
(O BadVision vem com o tema ligado por padrão — por isso o benchmark "normal" já pegava o caso lento.)
Em máquinas sem aceleração de GPU a diferença é maior (o relato de ~70%).

## A correção
Em vez de só "reduzir" o custo do preenchimento, o corpo das portas (preenchimento + contorno) agora é desenhado **uma vez** numa
imagem pequena e depois só copiado (blit). O corpo não depende do valor do sinal; só as linhas de entrada e os pinos dependem.
O mesmo cache cobre fios, junções, pinos e bolinhas de negação, que eram o resto do custo.

- `util/SpriteCache.java` (novo): o cache. Limite de 16 MB, LRU. A imagem é renderizada com a **mesma transformação** (zoom,
  rotação, deslocamento fracionário) e as mesmas dicas de renderização do desenho direto, então o resultado é o mesmo pixel a pixel
  (diferença máxima medida: 2 de 255 por canal, de arredondamento de composição).
- `std/gates/PainterShaped.java`: AND, OR, XOR, NOT e Buffer passam pelo cache. Geometria e cores inalteradas.
- `circuit/CircuitWires.java`, `comp/ComponentDrawContext.java`: fios, junções, pinos e bolinhas usam o cache.
- `util/GraphicsUtil.java`: `BasicStroke` reaproveitado (antes um objeto novo a cada chamada).
- `circuit/Circuit.java`: o teste de visibilidade tenta primeiro `getBounds()` (barato) e só calcula os limites com texto
  (`getBounds(Graphics)`, que aloca) quando o componente parece fora da tela. Mesmo resultado, menos trabalho. (Ganho pequeno.)
- `prefs/BadVisionTheme.java`: contador `epoch()`; trocar o tema invalida o cache (testado trocando de tema em execução).

Salvaguardas — nestes casos o desenho cai no caminho direto original, então o pior caso é o comportamento antigo:
impressora/exportação vetorial (só alvos raster), antialiasing desligado, composição com transparência, pintura não-`Color`,
imagens > 480 px, e um desvio automático se o cache não couber (taxa de acerto < 50%).
Para comparar: `-Dlogisim.gateSprites=false` desliga o cache.

## Resultado (mesmo benchmark, 1 quadro, tempo de CPU da thread, execução intercalada no mesmo processo)
| | Zoom 100% | Zoom 150% |
|---|---|---|
| ITA original | 17,9 ms | 35,6 ms |
| BadVision etapa 22 | 20,7 ms | 44,0 ms |
| **BadVision etapa 23** | **9,8 ms** | **18,5 ms** |

≈1,8–1,9x mais rápido que o ITA e ≈2,1–2,4x mais rápido que a etapa 22. Com o tema desligado também ganha (~1,6–2x), porque o cache
vale para qualquer tema.

## Como verifiquei
- `bench-etapa-23/Verify.java` desenha 576 portas (12 tipos × 4 direções × 3 tamanhos × 2 nº de entradas × com/sem entrada negada)
  + 60 fios/constantes/junções, com cache e sem cache, e `cmp.py` compara pixel a pixel. Zooms 0,5 / 0,75 / 1,0 / 1,25 / 1,5 / 2,0,
  com deslocamentos fracionários, tema ligado e desligado, antialiasing ligado e desligado, e troca de tema em execução:
  diferença máxima de 2/255; com antialiasing desligado, 0.
- `bench-etapa-23/Interleave.java` mede os três builds intercalados quadro a quadro no mesmo processo (reduz o ruído da máquina).
- Compila com `--release 8`. `HexCheck` passa; a imagem do `TunnelCheck` é idêntica à da etapa 22.

## Não verificado
- Interface real: o JRE daqui não tem tela. Não testei com GPU (Direct3D/Metal/XRender), nem tela HiDPI, nem em um circuito seu.
  Em GPU o ganho tende a ser menor em tempo absoluto, mas copiar imagem é barato nesses pipelines.
- FlatLaf real (usei um stub só para compilar); compile normalmente com Maven.
- Os números são de uma máquina de 2 núcleos com circuito sintético. Vale conferir num circuito seu (zoom 100% e outros).
- Memória: até 16 MB de imagens em cache no pior caso (normalmente bem menos).
