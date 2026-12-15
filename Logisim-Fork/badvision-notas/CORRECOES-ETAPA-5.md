# Logisim-ITA BadVision — Etapa 5

## Objetivo

Correção localizada do desenho da porta AND no tema BadVision Night.

## Alteração

- `src/main/java/com/cburch/logisim/std/gates/PainterShaped.java`
- A forma preenchida da porta AND foi reconstruída como um único caminho fechado em formato D, com curva Bézier contínua.
- O preenchimento sólido `BadVisionTheme.GATE_FILL` e o contorno `BadVisionTheme.OUTLINE_DEEP` foram mantidos.
- A lógica de propagação, os pinos, atributos e serialização `.circ` não foram alterados.

## Maven

O Maven instalado no sistema não precisa ser editado. A configuração de compilação pertence ao `pom.xml` do projeto. Esta base já declara `maven.compiler.release=8` e usa `maven-compiler-plugin` 3.13.0 com `<release>8</release>`.

Se ainda aparecerem avisos `source/target value 8 is obsolete`, verificar a configuração efetiva com:

```bash
mvn -version
mvn help:effective-pom -Doutput=effective-pom.xml
grep -nE '<source>|<target>|<release>' effective-pom.xml
```

Não suprimir os avisos com `-Xlint:-options` antes de confirmar qual plugin/configuração está invocando `javac` com `source` e `target`.

## Validação pendente

A alteração foi inspecionada no código, mas ainda precisa ser compilada e testada visualmente. Testar AND com 2, 3 e 4 entradas e diferentes tamanhos. Confirmar também que o tema Metal continua com o desenho original.
