# Sprint 2

- **Período:** 17/11 a 23/11
- **Objetivo:** chegar ao marco intermediário (sprint review de 23/11) com o Sprint 1 registrado, o backlog priorizado, o diagrama de classes do domínio de acordo com o código em Spring Boot e o sistema rodando para a demonstração.
- **Fecha com:** apresentação do marco intermediário ao professor, em 23/11.

## Tarefas

| Issue | Tarefa | Responsável | Quem fez | Situação |
|---|---|---|---|---|
| #3 | Proteger a `main` | SM | | Não feita. Vai para o Sprint 3. |
| #4 | Primeiro PR de cada integrante | Kerlon e JV | JV | Parcial. JV abriu o PR #29. Kerlon trabalhou no quadro e não abriu PR. |
| #5 | Montar e priorizar o backlog | PO | Kerlon | Feita. Issues separadas entre o sprint atual ("A fazer") e os próximos ("Backlog") e ordenadas por prioridade no GitHub Projects. |
| #10 | Diagrama de classes do domínio | Publicação | JV | Feita no PR #29, atualizada para as classes do Spring Boot. |
| #16 | Implementar publicar carona | Publicação | | Não começada. Vai para o Sprint 3. |
| #17 | Começar a busca com TDD (Strategy) | Busca | | Não começada. Vai para o Sprint 3. |
| #18 | Implementar os estados da carona (State) | PO | | Não começada. Vai para o Sprint 3. |
| | Revisar e aprovar o registro do Sprint 1 (PR #28) | Albert | Albert | Feita em 22/11 |
| | Preparar a demonstração | SM | SM | Script que instala Java e Maven e sobe a API num computador sem nada instalado |

## Pull requests

| PR | Autor | Revisado por outra pessoa? |
|---|---|---|
| #28 Registro do Sprint 1 | SM | Sim. Aprovado e integrado por Albert em 22/11. |
| #29 Diagrama de classes do domínio | JV | Não. O próprio autor fez o merge em 23/11, sem revisão. |

## O que o sistema faz no fim do Sprint 2

O código não mudou neste sprint: as mesmas funcionalidades do fim do Sprint 1 (publicar, listar, pedir vaga, aprovar e recusar), com 65 testes e o Swagger. O que mudou foi a documentação: o Sprint 1 registrado e o diagrama de classes de acordo com o código.

## Reuniões

| Data | Reunião | Quem | O que foi decidido |
|---|---|---|---|
| 22/11 | Planejamento pelo grupo | Equipe | O SM mandou a tarefa de cada um para o marco do dia seguinte, com prazo até 22h: Albert revisa o PR #28, JV corrige o diagrama de classes, Kerlon organiza o quadro. |
| 23/11 | Sprint review com o professor | Equipe | Demonstração da API no Swagger, dos PRs, do CI e dos testes, e do registro do Sprint 1. |

## Retrospectiva

### O que funcionou

- Pela primeira vez, um PR do SM entrou com a aprovação de outro integrante (#28, por Albert).
- O PO fez a primeira tarefa dele: o backlog ficou priorizado no quadro.
- O diagrama de classes passou a refletir o código depois da troca para Spring Boot.
- O sistema rodou na demonstração sem depender de nada instalado antes.

### O que não funcionou

- O planejamento só aconteceu na véspera do marco (22/11). Até lá, ninguém sabia a própria tarefa do sprint.
- O PR #29 foi integrado pelo próprio autor, sem revisão.
- O diagrama foi renomeado para `classes-dominio v2.puml`, com espaço no nome, e os links da documentação quebraram.
- Nenhuma linha de código nova. A busca (Strategy) e os estados (State), que eram os primeiros padrões esperados no marco, não começaram.
- A `main` continuou sem proteção.

### O que vamos mudar no Sprint 3

- Planejar no primeiro dia do sprint, com tarefa, responsável e prazo para cada um.
- Começar pelo código dos padrões, que tem o maior peso na nota (20%), e só depois os diagramas que dependem dele.
- O diagrama de classes volta para o nome original, e quem muda um arquivo confere os links.

## Pendências levadas para o Sprint 3

| Issue | Tarefa | Responsável |
|---|---|---|
| #3 | Proteger a `main` | SM |
| #16 | Implementar publicar carona | Publicação |
| #17 | Busca com TDD e padrão Strategy | Busca |
| #18 | Estados da carona com padrão State | PO |
| | Avisos com Observer e Adapter | Publicação |
| | Avaliação de participantes | Busca |
| | Diagramas de classes da arquitetura e de sequência | SM e Busca |
| | Métricas, code smells, registro de IA e relatório | Todos |
