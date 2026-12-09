# Logisim BadVision

Fork do [Logisim-ITA](https://github.com/Logisim-Ita/Logisim) que atualiza a interface (com cores personalizáveis) e otimiza pontos da simulação e do desenho dos circuitos.

> **Aviso:** este fork foi feito com auxílio de IA. Eu idealizei as mudanças, mas, por falta de conhecimento técnico, a implementação foi feita com ajuda de IA. Não seria justo receber o crédito por todo o trabalho. O crédito do Logisim e do Logisim-ITA continua sendo dos autores originais.

## Principais mudanças

### Interface
- **Tema BadVision** (escuro, em tons de roxo e lavanda), com fundo, painéis, grade, portas, fios e tabelas de propriedades padronizados.
- **Tema personalizável**: em *Preferências → aba "Fork" → Personalizar tema BadVision...* dá para editar 24 cores com prévia ao vivo.
  - Predefinições: BadVision Midnight (padrão), Grafite, Oceano e Claro.
  - Importar e exportar temas (`.logisimtheme`), em texto simples, fáceis de compartilhar.
  - Aplicar atualiza todas as janelas na hora, sem reiniciar.
- **Cores do túnel** configuráveis (preenchimento, contorno e texto), seguindo o tema ou personalizadas por túnel.
- Os temas originais (Metal, Nimbus, System) continuam disponíveis.

### Desempenho
- **Simulação**: a propagação deixa de visitar subcircuitos sem alterações. No benchmark sintético, ficou cerca de 1,4–1,8x mais rápida que o ITA original (resultado idêntico, conferido por hash dos valores a cada tick).
- **Desenho dos circuitos**: o corpo das portas, os fios, as junções e os pinos passam por um cache de imagens. Em circuitos com muitas portas, o desenho ficou cerca de 1,8x mais rápido que o do ITA original, com diferença visual de no máximo 2/255 por canal.
- **Repintura adaptativa**: o desenho lento não sufoca mais a simulação.
- **Memória**: scripts de inicialização leve (`iniciar-leve.sh` e `iniciar-leve.bat`) usam o GC serial da JVM e reduziram o uso de memória de cerca de 238 MB para 128 MB no teste.

### Correções
- Abrir um arquivo de imagem hex **vazio** não causa mais `NullPointerException` (herdado do ITA), e agora mostra o erro de formato normal.
- Os arquivos `.circ` salvos continuam abrindo no Logisim-ITA original.

## Como executar

**Direto:** `java -jar Logisim-BadVision.jar`

**Modo leve (PCs mais fracos):** use o script do seu sistema.
- Linux e macOS: `./iniciar-leve.sh`
- Windows: `iniciar-leve.bat`

**Compilar:** na raiz do projeto, `mvn clean package`. O JAR é gerado em `target/Logisim-jar-with-dependencies.jar`.

## Notas e limitações
- Os números de desempenho vêm de testes com circuitos sintéticos num PC de 2 núcleos. Os resultados em circuitos reais podem variar.
- Parte dos testes foi feita sem a interface gráfica real (com um substituto do FlatLaf), então ainda precisa de mais testes de uso.
- Alguns componentes têm cores fixas que o tema não controla (como as caixas claras de Constante).
- O histórico detalhado, os benchmarks e as notas de cada etapa estão em [`Logisim-Fork/badvision-notas`](Logisim-Fork/badvision-notas).
