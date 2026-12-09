# Logisim-ITA — BadVision Theme / Etapa 2

## Paleta escolhida

- Tema: BadVision Night (Paleta A)
- Contornos: roxo profundo `#211829`
- Preenchimento: sólido
- Fundo principal: `#282431`
- Painéis: `#392C46`
- Superfície secundária: `#553E68`
- Destaque: `#674B7B`
- Roxo de seleção: `#8A59B3`
- Texto lavanda: `#D0C5D2`

## Alterações desta etapa

- Atualizada a paleta central em `BadVisionTheme.java`.
- Refeito o preenchimento da porta AND como um único caminho fechado, evitando regiões triangulares vazias/sobrepostas observadas na captura.
- Aplicado contorno roxo profundo às portas AND/OR/XOR no tema BadVision.
- Aplicado preenchimento sólido e contorno profundo aos corpos trapezoidais compartilhados por multiplexadores, demultiplexadores, decodificadores e seletores de bits.
- Ajustadas as cores do marcador de seleção e dos rótulos do multiplexador.

## Compatibilidade

Nenhuma alteração foi feita no formato `.circ`, nos atributos persistidos ou na lógica de propagação dos componentes. As alterações desta etapa são de apresentação gráfica. Ainda assim, a compatibilidade precisa ser confirmada com testes de abrir, executar, salvar e reabrir projetos `.circ` reais.

## Validação pendente

O código-fonte foi revisado estaticamente. O ambiente de edição não possui Maven instalado, portanto esta cópia ainda não foi compilada nem executada aqui. Compilar com `mvn clean package` e testar AND, OR, XOR, MUX, DEMUX, Decoder e BitSelector antes de considerar a etapa concluída.
