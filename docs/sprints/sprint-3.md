# Sprint 3

- **Período:** 24/11 a 07/12
- **Objetivo:** entregar o sistema completo, com os 4 padrões de projeto, os diagramas UML finais, o relatório técnico e a defesa oral.
- **Fecha com:** tag `v1.0.0` e defesa oral em 07/12.

## Mudança na equipe

Entre 24/11 e 30/11, Albert (Busca) e JV (Publicação) foram reprovados na disciplina e deixaram o trabalho. A equipe ficou com 2 integrantes: o SM e líder técnico e o PO. Na mesma semana, nenhum commit entrou no repositório.

Em 01/12, o sprint foi replanejado para 2 pessoas e 6 dias:

- O SM assumiu o código das partes de Busca e Publicação, além da própria.
- O PO assumiu estudar e apresentar o padrão State, os requisitos e o processo, e revisar o relatório.
- Com 2 integrantes e prazo curto, a equipe decidiu enviar os commits direto na `main`, usando o CI (build, testes, cobertura, Checkstyle e PMD) como verificação obrigatória em cada envio. Isso descumpre a regra de revisão por pares do enunciado, e a decisão está registrada aqui e no relatório.

## Tarefas

| Issue | Tarefa | Responsável | Quem fez | Situação |
|---|---|---|---|---|
| #3 | Proteger a `main` | SM | | Não feita. Sem revisores, a proteção travaria todos os envios. |
| #16 | Publicar carona com validação | SM (era Publicação) | SM | Feita: horário no futuro, rota sem parada repetida |
| #17 | Busca com TDD e padrão Strategy | SM (era Busca) | SM | Feita: 4 critérios de ordenação |
| #18 | Estados da carona com padrão State | SM; PO apresenta | SM | Feita: uma classe por estado, cancelar, iniciar e concluir |
| | Avisos com Observer e Adapter | SM (era Publicação) | SM | Feita |
| | Avaliação de participantes (história H9) | SM (era Busca) | SM | Feita, com critério de busca pela média do motorista |
| | Diagramas de classes da arquitetura e de sequência | SM | SM | Feita. Os outros diagramas foram atualizados para o código final. |
| | Métricas, code smells e PMD | SM (era Publicação) | SM | Feita |
| | Registros dos Sprints 2 e 3 | SM | SM | Feita |
| | Relatório técnico | SM e PO | SM | Em revisão pelo PO |
| | Ensaio da defesa | SM e PO | | A fazer em 06/12 |

## Commits do sprint

| Data | Commit | O que entrou |
|---|---|---|
| 01/12 | `de5a1dc` test | Testes dos estados, cancelamento, busca ordenada e avisos |
| 01/12 | `9cc93e2` feat | Padrões State, Strategy, Observer e Adapter |
| 01/12 | `28600db` docs | Diagramas UML atualizados e novos |
| 01/12 | `577587a` docs | Primeira versão do relatório técnico |
| 02/12 | `fd1e1e9` test | Testes da avaliação de participantes |
| 02/12 | `bf81706` feat | Avaliação de participantes |
| 02/12 | `6c676dc` refactor | Code smells do PMD corrigidos e trava de edição simultânea |

O CI passou em todos os envios.

## O que o sistema faz no fim do Sprint 3

- Publicar carona com horário no futuro e rota válida.
- Buscar caronas pelo trajeto, ordenando por horário, vagas, número de paradas ou avaliação do motorista.
- Pedir vaga, aprovar, recusar e desistir, com a vaga voltando para a carona.
- Cancelar, iniciar e concluir a viagem, com as regras de cada estado.
- Avaliar participantes depois da viagem e ver a média de cada pessoa.
- Avisos de cada acontecimento, guardados no sistema e enviados por e-mail simulado.
- 138 testes passando; 98% de cobertura em `entity` e 100% em `service`; 0 avisos no Checkstyle e no PMD; nenhum trecho duplicado.

## Retrospectiva

### O que funcionou

- Os padrões entraram resolvendo problemas que já existiam no código: o `if` de estado repetido na `Carona`, a ordenação fixa da busca e o aviso que precisava chegar a pessoas diferentes.
- O Strategy se provou na prática: o critério de busca por avaliação entrou depois e não mudou nenhuma linha do `BuscaService`.
- O TDD continuou visível: os testes foram para o histórico antes do código nas duas entregas grandes do sprint.
- O PMD encontrou 12 problemas, 8 foram corrigidos e os outros 4 ficaram justificados no código. Agora ele roda no build.

### O que não funcionou

- A semana de 24/11 a 30/11 ficou parada, e todo o código do sprint foi feito em 2 dias.
- Com a saída de 2 integrantes, o código ficou concentrado numa só pessoa, e não houve revisão por pares.
- O uso de IA foi muito maior neste sprint do que nos anteriores, por causa do prazo. Isso exige que a equipe estude o código gerado antes da defesa.

### O que faríamos diferente

- Redistribuir as tarefas assim que um integrante para de entregar, e não no fim do sprint.
- Manter sprints curtos de 1 semana, com uma entrega de código pequena em cada um, em vez de acumular para o final.
- Cada integrante escrever pelo menos parte dos testes da própria funcionalidade, para entender o código que a IA ajudou a gerar.
