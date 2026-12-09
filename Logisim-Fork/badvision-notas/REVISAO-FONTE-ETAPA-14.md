# BadVision Mocha — Etapa 14: revisão tipográfica do circuito

## Objetivo

Corrigir a aplicação inconsistente da Renogare dentro dos circuitos. A integração anterior definia uma fonte-base no `ComponentDrawContext`, mas diversos componentes substituíam essa fonte por famílias genéricas ou fontes próprias durante a pintura.

## Alterações

- `BadVisionTheme`: adicionados resolvedores centralizados para fontes genéricas de desenho de circuito e para fontes padrão de rótulos. Fontes personalizadas escolhidas pelo usuário são preservadas.
- `InstanceTextField`: continua convertendo somente a fonte padrão dos rótulos de instância.
- `Text`: passa a resolver a fonte padrão do componente Texto, mantendo fontes personalizadas.
- `Tunnel`: usa a mesma fonte resolvida tanto no cálculo/medição quanto na pintura do rótulo.
- `SubcircuitFactory`: resolve a fonte padrão do rótulo do subcircuito sem substituir uma fonte personalizada.
- `Slider`, `DigitalOscilloscope`, `Keyboard`, `Pin`, `AbstractFlipFlop`, `PlaRom` e `PlaRomPanel`: fontes Sans Serif genéricas agora passam pelo resolvedor da Renogare.
- `AbstractTtlGate`: nomes dos circuitos integrados e rótulos Vcc/GND passam a usar Renogare.
- `Keyboard`: métricas usadas para calcular o cursor e a área de texto usam a mesma fonte efetivamente desenhada, evitando deslocamentos.

## Fontes mantidas intencionalmente

- `Tty`: mantém fonte monoespaçada, pois é a tela de terminal e o alinhamento de colunas depende da largura fixa.
- `Ttl74165`: mantém DialogInput no visor hexadecimal, por ser uma leitura técnica alinhada em colunas.
- `AbstractTtlGate` não substitui famílias técnicas monoespaçadas fora dos rótulos explicitamente tratados.
- Fontes escolhidas manualmente em atributos de texto, túneis e rótulos de circuito são preservadas.

## Revisão estática

Foram pesquisadas chamadas `new Font(...)` e `setFont(...)` nos pacotes `circuit`, `comp`, `instance` e `std`. As fontes genéricas que afetavam texto visível no circuito foram ligadas ao resolvedor central. As ocorrências restantes foram mantidas por serem fontes herdadas/atributos, fontes técnicas monoespaçadas ou derivação do contexto já configurado.

## Integridade e validação

- O arquivo Renogare foi mantido em `src/main/java/resources/logisim/fonts/Renogare-Regular.otf`.
- A fonte foi carregada em teste Java headless e identificada como `Renogare Regular`.
- Não foi possível executar `mvn clean package` neste ambiente porque Maven não está instalado/disponível.
- A validação visual ainda depende do teste do usuário no Logisim.
- Nenhuma geometria, dimensão, posição de pino ou lógica de circuito foi alterada nesta etapa.
