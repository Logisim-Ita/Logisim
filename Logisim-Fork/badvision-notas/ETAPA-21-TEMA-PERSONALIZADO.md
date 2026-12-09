# Etapa 21 — Tema BadVision personalizável

Preferências → aba "Fork" → botão **Personalizar tema BadVision...**

## O que existe
- 24 cores editáveis (interface, portas, multiplexadores, memória, fios/sinais, grade), com **prévia ao vivo**.
- Predefinições: **BadVision Midnight** (padrão, cores idênticas às da BadVision original), **Grafite**, **Oceano**, **Claro**
  (o "Claro" usa a base clara do FlatLaf).
- **Importar / Exportar** temas (`.logisimtheme`, texto simples `CHAVE=#RRGGBB`, fácil de compartilhar e editar à mão).
  Chaves ausentes usam o padrão; chaves desconhecidas são ignoradas; arquivo sem nenhuma cor válida é recusado.
- **Aplicar** salva nas preferências e atualiza todas as janelas abertas na hora (sem reiniciar). Também ativa o visual BadVision.
- **Restaurar padrão** volta ao BadVision Midnight.

## Como funciona (código)
- `prefs/ThemeData.java`: modelo do tema, predefinições, leitura/gravação de texto.
- `prefs/BadVisionTheme.java`: as cores deixaram de ser `static final` e viram campos preenchidos por `apply(ThemeData)`;
  nenhum arquivo que usa `BadVisionTheme.X` precisou mudar. Novos: `loadFromPreferences`, `saveToPreferences`, `refreshLive`.
- `prefs/AppPreferences.java`: duas preferências novas (`badelineTheme`, `badelineThemeCustom`).
- `gui/prefs/ThemeEditorDialog.java` e botão em `ForkOptions.java`.
- Não foi tocado: leitura/gravação de `.circ`, simulação.

## Verificação feita aqui
`tests-tema/ThemeCheck.java` (rodado sob Xvfb): cores padrão iguais às da BadVision original (32 campos comparados),
ida e volta de todas as predefinições, arquivos parciais/inválidos, nomes com acento e barra invertida, o botão Aplicar do
diálogo real com preferências reais, preferência corrompida cai no padrão. Imagens em `tests-tema/`.
Simulação: mesmo hash de valores a cada tick que a BadVision anterior e que o jar original do ITA (`bench-etapa-20/Bench.java`).

## Limites
- Testado com um stub no lugar do FlatLaf (aparência dos controles Swing reais não foi vista; a prévia e o canvas foram).
  `FlatLightLaf` precisa existir na versão do FlatLaf do seu pom (existe em todas as versões 1.x/2.x/3.x).
- Alguns componentes têm cores fixas que o tema não controla (ex.: caixas claras de Constante e Túnel).
- `iniciar-leve.sh/.bat`: opções de JVM para PCs fracos (ajuste o nome do .jar).
