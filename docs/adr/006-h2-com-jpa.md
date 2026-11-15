# ADR 006: H2 com JPA no lugar de SQLite com JDBC

- **Data:** 2026-11-15
- **Status:** aceita. Substitui o [ADR 003](003-sqlite.md).

## Contexto

O ADR 003 escolheu SQLite com SQL escrito à mão. Com Spring Boot (ADR 004), o Spring Data JPA gera o SQL a partir das entidades. O SQLite não tem suporte oficial no Hibernate, e o requisito continua o mesmo: não instalar servidor de banco em nenhuma máquina.

## Decisão

Usar o banco H2 em modo arquivo (`dados/caronas.mv.db`), acessado com Spring Data JPA. As tabelas são criadas a partir das entidades. Nos testes, o H2 roda só na memória.

## Alternativas consideradas

- **Manter SQLite:** exige um dialeto da comunidade no Hibernate e mais configuração.
- **PostgreSQL ou MySQL:** mais próximos de produção, mas exigem servidor instalado em cada máquina e no CI.
- **H2 só em memória:** os dados sumiriam ao reiniciar, e o enunciado pede persistência.

## Consequências

- Nada para instalar: o H2 vem pelo Maven, e o banco é uma pasta ignorada pelo Git.
- Não há SQL escrito à mão: `save`, `findById` e consultas pelo nome do método, como `findByCaronaId`.
- Os testes de integração rodam igual no computador e no CI.
- O H2 não serve para muitos acessos simultâneos, o que não é problema neste trabalho.
