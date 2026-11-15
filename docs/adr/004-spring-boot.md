# ADR 004: Spring Boot no lugar do Javalin

- **Data:** 2026-11-15
- **Status:** aceita. Substitui o [ADR 001](001-java-com-javalin.md).

## Contexto

O ADR 001 escolheu Javalin sem Spring, para deixar visível a ligação entre as camadas. Na prática, a equipe conhece Spring Boot e tem dificuldade para explicar e manter a montagem feita à mão. Na defesa, cada integrante precisa explicar e alterar o próprio código, então a familiaridade da equipe pesa mais do que a visibilidade da montagem.

## Decisão

Usar Spring Boot 3 com Java 21 e Maven. O Spring cria os objetos e liga uns aos outros por injeção de dependência pelo construtor. A API usa `@RestController`, e os erros são tratados num só lugar com `@RestControllerAdvice`.

## Alternativas consideradas

- **Manter Javalin:** já estava pronto, mas a equipe não domina a montagem manual nem a biblioteca.
- **Quarkus ou Micronaut:** parecidos com o Spring, mas ninguém da equipe conhece.
- **Python com Flask:** mais simples de ler, mas exigiria reescrever tudo e trocar todas as ferramentas de teste e análise.

## Consequências

- A estrutura segue o padrão que a equipe já conhece e que aparece na maioria dos materiais de estudo.
- A injeção de dependência pelo construtor continua explícita: cada service recebe os repositories que usa.
- O projeto fica maior em dependências, e a primeira compilação demora mais.
- Os testes de integração usam `@SpringBootTest` e MockMvc, que sobem o sistema inteiro.
