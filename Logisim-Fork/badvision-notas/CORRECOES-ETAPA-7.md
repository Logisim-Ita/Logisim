# Correções — Etapa 7

- Memórias: os fundos de registradores, contadores, RAM/ROM e componentes relacionados deixam de usar branco fixo quando o tema BadVision está ativo.
- Flip-flops: o preenchimento principal acompanha a paleta; branco usado para texto dentro dos indicadores de estado foi preservado.
- Plexers/seletores: preenchimento mudou para azul-ardósia, com contorno lavanda e textos claros, reduzindo o bloco roxo uniforme.
- NAND: o deslocamento do corpo e da bolinha de inversão foi reduzido no estilo BadVision para eliminar o espaço visual entre ambos.
- Nenhuma alteração intencional na lógica, propagação, portas/pinos ou formato dos arquivos .circ.

Validação pendente: compilar com `mvn clean package` e inspecionar visualmente memórias, seletores e NAND em diferentes orientações/tamanhos.
