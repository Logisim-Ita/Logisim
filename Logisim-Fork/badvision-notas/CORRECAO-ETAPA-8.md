# Correção da Etapa 8

## UniversalRegister.java

Corrigido erro de compilação em `paintInstance`: a rotina usava `g.setColor(...)` sem declarar a variável `g`.

Foi adicionada a obtenção do contexto gráfico por `Graphics g = painter.getGraphics();`, seguindo o padrão já utilizado por outros componentes de memória do projeto.

Nenhuma lógica de propagação, portas, atributos ou formato de arquivos `.circ` foi alterada.
