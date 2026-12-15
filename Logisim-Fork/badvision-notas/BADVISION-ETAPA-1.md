# Logisim-ITA — BadVision Theme (Etapa 1)

## Escopo desta etapa

Esta etapa padroniza as superfícies da interface e a área de trabalho, sem alterar ainda a identidade visual dos componentes lógicos.

### Alterações

- `BadVisionTheme.java`: paleta centralizada e chaves adicionais para tabelas, seleções e áreas de rolagem.
- `AttrTable.java`: remove o fundo branco hardcoded do painel de propriedades quando BadVision está ativo; define cores explícitas para título, células alternadas, texto, seleção e viewport. Outros temas preservam o comportamento anterior.
- `Canvas.java`: define o fundo e a opacidade de acordo com o tema.
- `CanvasPane.java`: define o fundo da viewport e a borda da área de circuito para evitar faixas claras fora do canvas.
- `CanvasPainter.java` e `GridPainter.java` já contêm a pintura do fundo escuro e da grade lavanda nesta base de trabalho.

## Decisões visuais desta etapa

- Fundo da área de circuito: Dracula charcoal (`#282A36`).
- Painéis: roxo profundo (`#362D40`).
- Cabeçalhos e superfícies elevadas: roxo acinzentado (`#453552`).
- Texto principal: lavanda clara (`#E7DEEA`).
- Grade: lavanda discreta (`#A088B2`).

Os preenchimentos de portas, fios e cores de estados lógicos não são redesenhados nesta etapa. Eles serão avaliados separadamente com capturas reais, para não misturar decisões visuais e não prejudicar a leitura dos circuitos.

## Compilação

Na raiz do projeto, execute:

```bash
mvn clean package
```

O JAR com dependências deve ser gerado em `target/Logisim-jar-with-dependencies.jar`.

## Validação pendente

O código-fonte foi revisado estaticamente nesta etapa, mas não foi possível executar uma compilação Maven neste ambiente. Antes de considerar esta etapa validada, testar no aplicativo:

1. fundo da área de circuito e grade;
2. painel de propriedades (título e células da tabela);
3. viewport e bordas ao redor da área de circuito;
4. mudança para Metal/Nimbus/System, garantindo que o tema original continue utilizável.
