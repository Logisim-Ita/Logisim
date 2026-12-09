# Etapa 16 — estados dos fios e restauração da fonte padrão

## Fonte
- Removido o carregamento e registro da Renogare no tema.
- FlatLaf continua responsável pelo Look and Feel; a fonte padrão do Logisim/Swing é preservada.
- Rótulos, textos, túneis e subcircuitos deixam de substituir a fonte padrão.
- Fontes explicitamente escolhidas pelo usuário permanecem intactas.

## Fios
- Corrigido um ramo de `CircuitWires.draw()` que usava preto fixo quando a exibição de estados estava desativada; no tema BadVision agora usa `WIRE_IDLE`.
- Cores de estado no tema: TRUE = verde claro, FALSE = azul, UNKNOWN = âmbar, NIL = cinza arroxeado, ERROR = coral. A distinção de estados foi mantida.
- Cinza/NIL não significa um sinal lógico 0 ou 1: normalmente representa ausência de valor/estado ainda não definido. A opção de exibir estados do circuito também precisa estar ativada para ver os valores nos fios.

## Limites da validação
- Não foi executado Maven neste ambiente.
- Não houve validação visual em execução; compilar e testar no Logisim é necessário.
- Nenhuma lógica de propagação, dimensão de componente ou posição de pino foi alterada.
