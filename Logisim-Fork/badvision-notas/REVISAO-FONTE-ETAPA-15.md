# BadVision Mocha — Etapa 15: correção da integração da Renogare

## Diagnóstico

A revisão da Stage 14 mostrou que a Renogare estava sendo aplicada de forma ampla demais: o `ComponentDrawContext` substituía a fonte do `Graphics` inteiro por Renogare. Como muitos componentes herdam essa fonte para desenhar identificadores técnicos, valores, nomes de pinos e pequenas marcações, a mudança afetava praticamente todo o circuito, mesmo quando esses textos não são rótulos do usuário.

Além disso, a Stage 14 trocou algumas fontes técnicas específicas (por exemplo, `DialogInput` em identificadores TTL) por Sans Serif/Renogare. Isso alterava largura, alinhamento e métricas em desenhos com coordenadas fixas.

## Correções

- Removida a troca global de fonte no construtor e em `setGraphics()` de `ComponentDrawContext`.
- Renogare passa a ser aplicada somente aos rótulos editáveis que usam a fonte padrão do Logisim: rótulos de instância, textos, túneis e nomes de subcircuitos.
- Fontes personalizadas configuradas pelo usuário continuam preservadas.
- Criado `getCircuitLabelFont()`, com escala de 90% do tamanho nominal para aproximar a largura dos rótulos ao espaço original do Logisim.
- `InstanceTextField`, `Text`, `Tunnel` e `SubcircuitFactory` usam o mesmo resolvedor para que pintura e medição permaneçam coerentes.
- Restauradas fontes técnicas originais em teclado, slider, osciloscópio, PLA ROM, pinos, identificadores TTL e painel de programação.
- Valores e identificadores internos de flip-flops voltam a usar Sans Serif técnico, em vez de Renogare.

## O que deliberadamente NÃO recebe Renogare

- Nomes de pinos internos como `sel`, `ld`, `clk` quando são marcações técnicas próprias do componente (o rótulo de usuário `clk` em túnel/instância continua podendo usar Renogare).
- Valores binários/hexadecimais e números dentro dos componentes.
- Identificadores TTL, texto de terminal e campos de alinhamento fixo.
- Fontes personalizadas escolhidas nas propriedades.

Essa separação é intencional: a fonte decorativa deve identificar os rótulos do usuário, sem comprometer a leitura técnica nem a geometria interna dos símbolos.

## Verificações

- Revisado o uso de `setFont()` em `ComponentDrawContext`: não há mais substituição global da fonte do circuito.
- Confirmado que `InstanceTextField`, `Text`, `Tunnel` e `SubcircuitFactory` usam o mesmo resolvedor de fonte para desenho/medição.
- Confirmado que os usos de `resolveCircuitFont()` foram removidos dos componentes internos do pacote `std`.
- A Renogare foi inspecionada: contém ASCII, números e caracteres portugueses acentuados necessários para os rótulos.
- Não foi possível executar `mvn clean package` neste ambiente porque Maven não está instalado/disponível. A compilação e a validação visual continuam pendentes no ambiente do usuário.
- Nenhuma dimensão, coordenada, posição de pino, serialização `.circ` ou lógica de circuito foi alterada intencionalmente.
