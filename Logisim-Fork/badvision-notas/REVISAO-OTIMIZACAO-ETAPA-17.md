# Logisim-ITA BadVision — Etapa 17: otimização conservadora

## Base
Código-fonte da Etapa 16 (BadVision Midnight / Catppuccin Mocha com identidade BadVision).

## Alterações aplicadas

1. `PlaRomPanel.drawNot()` deixou de criar dois arrays temporários (`int[]`) toda vez que desenha um inversor no painel PLA/ROM. Os mesmos três segmentos do triângulo fechado são desenhados diretamente com `drawLine`, preservando as coordenadas e a geometria, além da bolha de inversão.
2. A fonte fixa dos rótulos do painel PLA/ROM passou a ser uma constante `static final`, evitando criar um novo objeto `Font` a cada pintura.
3. Removida uma atribuição redundante de `Viewport.background` em `BadVisionTheme.applyPalette()`. A atribuição final existente (`PANEL`) permanece, portanto o valor efetivo da interface não muda.

## Auditoria inicial
- 660 arquivos Java no projeto.
- `Canvas.java` e `CircuitWires.java` são áreas centrais para uma próxima análise de renderização; não foram alteradas nesta etapa.
- A lógica de simulação, propagação de sinais, dimensões dos componentes e posições dos pinos não foi modificada.
- Não foram adicionados temporizadores, threads, caches globais ou mudanças de comportamento.

## Limites da validação
Esta etapa foi revisada estaticamente. O ambiente de execução disponível não possui Maven (`mvn`), então não foi possível compilar nem executar testes de interface/simulação aqui. A validação de runtime deve ser feita no computador do usuário, com o projeto aberto a partir do diretório que contém `pom.xml`.

## Próxima etapa recomendada
Medir consumo de RAM, tempo de inicialização e responsividade em um circuito de referência antes de mexer em `Canvas`, `CircuitWires` ou no simulador. Otimizações nesses caminhos precisam de comparação antes/depois e testes de equivalência.
