# ADR 002: Arquitetura hexagonal com 3 pacotes

- **Data:** 2026-11-12
- **Status:** substituída pelo [ADR 005](005-arquitetura-em-camadas.md)

## Contexto

As regras da carona (vagas, ordem das paradas, estados, cancelamento) são o centro do trabalho e precisam ser testadas sem subir banco nem servidor. O sistema também conversa com partes de fora: banco, API web, API de mapas simulada e avisos. Quatro pessoas mexem no código ao mesmo tempo.

## Decisão

Separar o código em 3 pacotes, com dependência só de fora para dentro:

- `dominio`: regras de negócio e interfaces de repositório. Não importa Javalin, JDBC nem nada de `adaptadores`.
- `aplicacao`: ações do sistema, como `SolicitarVaga` e `ResponderSolicitacao`. Usa o domínio e as interfaces.
- `adaptadores`: API web, SQLite, mapas simulados e avisos. Implementa as interfaces do domínio.

A classe `Main` cria as peças e liga umas às outras.

## Alternativas consideradas

- **Camadas tradicionais (controller, service, DAO):** familiar, mas o service costuma depender direto do DAO concreto, e a regra acaba presa ao banco.
- **Tudo em um pacote:** mais rápido no começo, mas mistura regra com HTTP e SQL, e impede testar a regra isolada.
- **Clean Architecture completa:** mais camadas e mais classes do que um sistema deste tamanho precisa.

## Consequências

- O domínio é testado com JUnit puro, e a aplicação com mocks dos repositórios.
- Trocar SQLite por outro banco exige mexer só em `adaptadores`.
- Há mais classes e interfaces do que em uma versão sem separação.
- Cada integrante trabalha em uma fatia sem conflitar com as outras, porque as fronteiras são as interfaces.
