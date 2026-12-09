# Correção — Etapa 9

## Inicialização do tema BadVision

Corrigido o valor da cor `MEMORY_FILL` em `BadVisionTheme.java`.

Antes: `new Color(0x3F, 0x354B, 0x50)`
Depois: `new Color(0x3F, 0x4B, 0x50)`

O segundo canal estava fora do intervalo permitido de 0 a 255, provocando `IllegalArgumentException` durante a inicialização estática da classe e impedindo o Logisim de iniciar.

A alteração é exclusivamente visual. Não modifica a lógica dos circuitos nem o formato dos arquivos `.circ`.

Validação realizada nesta etapa: inspeção do valor corrigido e integridade do ZIP. A compilação Maven e a execução precisam ser confirmadas no ambiente do usuário.
