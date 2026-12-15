# Logisim-ITA — correções de build / etapa 3

## O que mudou

- A dependência local FontChooser deixou de usar a versão dinâmica `latest`; agora usa o identificador interno `1.0-local`. Isso não afirma uma versão oficial do fornecedor: a versão original do JAR não estava documentada.
- Foi adicionado o POM local do FontChooser.
- Foi adicionado o POM local do ColorPicker 1.3.1, cujo JAR já estava incluído no repositório local `libs`.
- O Maven Compiler Plugin foi fixado em 3.13.0 e a compilação usa `--release 8`, preservando a compatibilidade de API/bytecode Java 8 quando compilado com JDK moderno.
- O Maven JAR Plugin foi atualizado para 3.4.2 e o Assembly Plugin para 3.7.1.
- O Launch4j foi mantido sem alteração para evitar ampliar o escopo da correção.

## Compilar

Na pasta que contém este `pom.xml`:

```bash
mvn clean package
```

O JAR com dependências continua sendo gerado em `target/Logisim-jar-with-dependencies.jar`.

## Validação pendente

Esta revisão foi verificada estruturalmente (XML, coordenadas Maven e presença dos JARs locais), mas ainda precisa ser compilada em um ambiente Maven e executada. Confirmar também abertura, execução, salvamento e reabertura de projetos `.circ`.
