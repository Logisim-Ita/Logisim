# Etapa 22 — Cores do túnel, correção do arquivo hex e comparação com o ITA original

## Cores do túnel
- Atributos novos por túnel: Cores (Tema / Personalizadas), Cor de preenchimento, Cor do contorno, Cor do texto.
- Modo Tema: segue 3 slots novos do tema (TUNNEL_FILL, TUNNEL_OUTLINE, TUNNEL_TEXT), grupo "Túneis" no editor.
  Padrões = visual antigo (branco / preto / preto). Com o visual BadVision desligado, o túnel continua branco e preto.
- Arquivos: `std/wiring/Tunnel.java`, `TunnelAttributes.java`, `prefs/ThemeData.java`, `prefs/BadVisionTheme.java`,
  strings em `resources/logisim/{en,pt,it}/circuit.properties` (outros idiomas caem no inglês).
- `.circ`: atributos de cor só são gravados quando personalizados; o Logisim-ITA original abre o arquivo (testado).
- Temas exportados antigos continuam válidos (slots ausentes usam o padrão).

## Correção herdada do ITA
- `gui/hex/HexFile.java`: abrir arquivo de imagem hex VAZIO causava NullPointerException (readLine() == null).
  Agora mostra o erro de formato normal. Cabeçalho com espaço/CRLF no fim também é aceito. Teste: `tests-etapa22/HexCheck.java`.

## Comparação medida com o ITA original (compilados do fonte, mesmas flags, 1 núcleo, circuito sintético do Bench)
- Simulação: BadVision ~1,4–1,8x mais rápido; checksums e trace (com edição durante a simulação) idênticos.
- Desenho com muitas portas (800 portas + 1600 fios): BadVision ~23–27 ms/quadro contra ~13–15 ms no ITA.
  Contradiz a nota da etapa 20. Causa provável (não isolada): preenchimento das formas das portas. Outros casos e túneis: iguais.

## Verificado / não verificado
- Verificado: desenho dos túneis (imagem em tests-etapa22), gravar/recarregar .circ, abrir no ITA original, HexCheck.
- Não verificado: editor de temas com o grupo novo (JRE sem tela), FlatLaf real (stub), uso interativo.
- ThemeCheck: 0 cores diferentes do padrão; o "32 campos" fixo do teste agora é 35 (conta de campos, não regressão).

## Varredura de arquivos
17 pontos que abrem arquivos; os inspecionados (LogisimFile, Loader, AppPreferences, HexFile) fecham em finally. Sem vazamento confirmado.
