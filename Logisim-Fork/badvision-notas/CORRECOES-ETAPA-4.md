# Etapa 4 — Compatibilidade Java 8

Correções baseadas no log de compilação fornecido:

- Substituído `Toolkit.getMenuShortcutKeyMaskEx()` por `getMenuShortcutKeyMask()`, API disponível no Java 8.
- Substituído `JTextComponent.viewToModel2D(Point)` por `viewToModel(Point)`, API disponível no Java 8.
- Nenhuma alteração foi feita na serialização `.circ`, na simulação ou nos algoritmos lógicos.

Observação: `getMenuShortcutKeyMask()` pode gerar aviso de API depreciada em JDKs recentes, mas é mantido intencionalmente para compatibilidade binária/de compilação com Java 8.
