# ADR 001: Java 21 com Javalin, sem Spring

- **Data:** 2026-11-12
- **Status:** substituída pelo [ADR 004](004-spring-boot.md)

## Contexto

O enunciado pede um sistema orientado a objetos com padrões de projeto, testes e arquitetura visível. A equipe tem 4 pessoas com experiência maior em Java, vista nas disciplinas do curso, e cerca de 30 dias para entregar. Não há tela: o sistema é usado por uma API HTTP.

## Decisão

Usar Java 21 com Maven e a biblioteca Javalin para a API. A ligação entre as peças é feita à mão na classe `Main`, sem framework de injeção de dependência.

## Alternativas consideradas

- **Spring Boot:** resolve muita coisa sozinho, mas esconde a ligação entre as camadas atrás de anotações. Isso dificulta explicar a arquitetura na defesa e aumenta o tempo de aprendizado da equipe.
- **Python com Flask:** menos código, mas a equipe tem menos prática, e interfaces e padrões ficam menos explícitos sem tipagem forte.
- **Java puro com o servidor HTTP do JDK:** sem dependência, mas exige escrever à mão leitura de JSON e roteamento.

## Consequências

- Cada dependência entre camadas aparece no código, o que ajuda a mostrar a arquitetura e os padrões.
- O projeto sobe com `mvn compile exec:java` e não precisa de configuração extra.
- A equipe escreve à mão o que o Spring faria, como a criação dos objetos em `Main`.
- Records e `switch` do Java 21 deixam as classes de dados mais curtas.
