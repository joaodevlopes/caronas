# Sprint 1

- **Período:** 02/11 a 16/11
- **Objetivo:** entregar a proposta (histórias de usuário, casos de uso, arquitetura inicial e UML iniciais), com a base do projeto e as primeiras funcionalidades.
- **Fecha com:** tag `v0.1.0`.

## Tarefas

Os números são as issues do milestone Sprint 1 no GitHub.

| Issue | Tarefa | Responsável | Quem fez | Situação |
|---|---|---|---|---|
| #1 | Convidar colegas e professor no GitHub | SM | SM | Feita. O convite do professor ainda não foi aceito. |
| #2 | Registrar sistema e equipe com o professor | SM | SM | Feita |
| #3 | Proteger a `main` | SM | | Não feita. Vai para o Sprint 2. |
| #4 | Primeiro PR de cada integrante | Todos | Albert | Parcial. Veja a seção "Pull requests". |
| #5 | Montar e priorizar o backlog | PO | | Não feita. Vai para o Sprint 2. |
| #6 | Histórias de usuário e requisitos não funcionais | PO | Albert | Feita: 9 histórias e 6 requisitos não funcionais |
| #7 | Diagrama de casos de uso | PO | Albert | Feita |
| #8 | Descrever os 6 casos de uso principais | Busca | Albert | Feita: 6 casos de uso |
| #9 | Diagrama de estados da carona | PO | Albert | Feita |
| #10 | Diagrama de classes do domínio | Publicação | | Não feita até 15/11. Vai para o Sprint 2. |
| #11 | Classes do domínio com TDD | SM | SM | Feita |
| #12 | Repository com SQLite | SM | SM | Feita e depois trocada por JPA com H2 (ADR 006) |
| #13 | API de carona e de vaga | SM | SM | Feita |
| #14 | Escrever 3 ADRs | SM | SM | Feita: ADRs 001 a 003, substituídos pelos ADRs 004 a 006 |
| #15 | Diagrama de pacotes | SM | SM | Feita |
| #16 | Implementar publicar carona | Publicação | | Não começada. Vai para o Sprint 2. |
| #17 | Começar a busca com TDD | Busca | | Não começada. Vai para o Sprint 2. |
| #18 | Implementar os estados da carona | PO | | Não começada. Vai para o Sprint 2. |
| #19 | Fechar o Sprint 1 | SM | SM | Este registro e a tag `v0.1.0` |

Resultado: 11 de 19 issues fechadas.

### Feito fora das issues

- Troca de Javalin para Spring Boot e de SQLite para H2 com JPA, com o código em camadas `controller`, `dto`, `service`, `entity`, `repository` e `exception` (PRs #25 e #26, ADRs 004 a 006).
- Documentação da API com Swagger (PR #27).
- Script de demonstração para Windows e Linux e configuração do GitHub Codespaces, para rodar no computador da faculdade sem instalar nada (PRs #24 e #25).

## O que o sistema faz no fim do Sprint 1

- Publicar carona, listar caronas e ver uma carona.
- Passageiro pedir vaga, motorista aprovar ou recusar.
- Quando a última vaga é ocupada, a carona fica `LOTADA`.
- Regras recusadas com 400, 403 ou 404 e mensagem em português.
- Dados salvos no H2 em arquivo, que continuam depois de reiniciar.
- 65 testes passando. O build exige 70% de cobertura de linhas em `entity` e `service`.

## Reuniões

| Data | Reunião | Quem | O que foi decidido |
|---|---|---|---|
| 14/11 | Call de redistribuição | SM e Albert | Albert assume a descrição dos 6 casos de uso, as avaliações e as seções 1 e 12 do relatório (PR #21). |
| 15/11 | Call sobre a arquitetura | SM e Albert | O SM sugeriu trocar para Spring Boot em camadas no estilo MVC, porque a equipe conhece Spring Boot e consegue explicar o código. Albert concordou. |
| 16/11, 20h | Reunião de explicação e retrospectiva | Equipe | Explicação do código novo e das camadas, e retrospectiva do Sprint 1. |

## Pull requests

| PR | Autor | Revisado por outra pessoa? |
|---|---|---|
| #20, #21, #24, #25, #26, #27 | SM | Não. O próprio autor fez o merge. |
| #22, #23 | Albert | Sim, aprovados pelo SM |

Além disso, 1 commit de `@jvcalves2005-sudo` no README entrou direto na `main`, pelo site do GitHub, sem PR. `@Kerlon-Willian` não tem commit nem PR no Sprint 1.

## Retrospectiva

Pontos levantados pelo Scrum Master para discutir na reunião de 16/11.

### O que funcionou

- TDD visível no histórico: 6 vezes um commit `test:` veio antes do `feat:` ou do `fix:` correspondente.
- O CI rodou em todos os 8 PRs, com build, testes, cobertura e Checkstyle.
- Albert entregou as tarefas dele e assumiu as do PO: 9 histórias, 6 requisitos não funcionais, 6 casos de uso e 2 diagramas.
- O sistema roda no navegador pelo Codespaces, sem depender de instalação no laboratório.

### O que não funcionou

- 6 PRs do SM entraram sem revisão de outra pessoa. Isso quebra a regra do enunciado de que ninguém aprova o próprio código.
- 1 commit entrou direto na `main`, sem PR.
- As tarefas do PO (#5, #6, #7, #9) não foram feitas por ele, e o backlog não foi priorizado.
- O diagrama de classes do domínio (#10) não ficou pronto para a proposta.
- A troca de tecnologia no fim do sprint obrigou a refazer ADRs, diagramas e scripts.
- O trabalho ficou concentrado em 2 pessoas.

### O que vamos mudar no Sprint 2

- Albert revisa os PRs #25, #26 e #27 depois da reunião e deixa comentários. A partir de agora, PR do SM só entra com aprovação do Albert.
- Proteger a `main` (#3) ou, se o GitHub não permitir no plano gratuito, seguir a regra acima sem exceção.
- Nada entra direto na `main`. Tudo passa por branch e PR.
- Cada tarefa tem prazo. Se não sair até o prazo, o SM avisa no grupo e redistribui.
- Cada integrante tem pelo menos 1 PR de código no Sprint 2.

## Pendências levadas para o Sprint 2

Marco intermediário: 24/11, a confirmar.

| Issue | Tarefa | Responsável |
|---|---|---|
| #3 | Proteger a `main` | SM |
| #4 | Primeiro PR de cada integrante | Kerlon e JV |
| #5 | Montar e priorizar o backlog | PO |
| #10 | Diagrama de classes do domínio | Publicação |
| #16 | Implementar publicar carona | Publicação |
| #17 | Começar a busca com TDD (Strategy) | Busca |
| #18 | Implementar os estados da carona (State) | PO |
