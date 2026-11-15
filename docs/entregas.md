# Entregas do trabalho

Checklist de tudo que o enunciado exige, com onde cada item fica no repositório, quem é responsável e em qual entrega ele precisa existir. Marque `[x]` quando o item estiver na `main`.

**Responsáveis:** SM = Scrum Master e líder técnico; PO = Product Owner; Busca e Publicação = Developers dessas partes; Todos = cada integrante faz a própria parte.

**Entregas:** E1 = Proposta (16/11); E2 = Marco intermediário (24/11, a confirmar); E3 = Entrega final (02/12, a confirmar).

## Até a proposta (16/11): o que cada um sobe

Prazo para estar na `main`: **domingo, 15/11, às 18h**. Tudo entra por branch e PR.

| Quem | O que sobe | Issue |
|---|---|---|
| `@joaodevlopes` (SM) | Entidades, pedido e aprovação de vaga, banco H2 com JPA, API em Spring Boot, ADRs e diagrama de pacotes | #11 a #15 |
| `@joaodevlopes` (SM) | Registro do Sprint 1 com retrospectiva e tag `v0.1.0` | #19 |
| `@Kerlon-Willian` (PO) | Histórias de usuário e requisitos não funcionais | #6 |
| `@Kerlon-Willian` (PO) | Diagramas de casos de uso e de estados, com as imagens | #7 e #9 |
| `@Albert2145` (Busca) | Descrição dos 6 casos de uso | #8 |
| `@jvcalves2005-sudo` (Publicação) | Diagrama de classes do domínio, com a imagem | #10 |

Fica para depois da proposta: código da busca, regras de publicar carona, estados com o padrão State e avisos.

## 1. Proposta (E1)

O enunciado pede: equipe, sistema escolhido, histórias de usuário, casos de uso, arquitetura inicial, diagramas UML iniciais e repositório criado.

| Feito | Item | Onde fica | Responsável |
|---|---|---|---|
| [x] | Repositório criado com base do projeto e CI | GitHub | SM |
| [ ] | Sistema e equipe registrados com o professor | fora do repositório | SM |
| [ ] | Professor adicionado como colaborador | GitHub | SM |
| [ ] | Backlog priorizado no quadro, com responsável em cada tarefa | GitHub Projects | PO |
| [ ] | Histórias de usuário com critérios de aceitação | `docs/requisitos/historias-de-usuario.md` | PO |
| [ ] | Requisitos não funcionais | `docs/requisitos/historias-de-usuario.md` | PO |
| [ ] | Diagrama de casos de uso | `docs/uml/casos-de-uso.puml` | PO |
| [ ] | Descrição textual dos casos de uso principais | `docs/casos-de-uso/` | Busca, com aceite do PO |
| [ ] | Diagrama de classes do domínio, versão inicial | `docs/uml/classes-dominio.puml` | Publicação |
| [ ] | Diagrama de estados da carona | `docs/uml/estados-carona.puml` | PO |
| [ ] | Diagrama de pacotes | `docs/uml/pacotes.puml` | SM |
| [x] | ADRs: Spring Boot, arquitetura em camadas e H2 com JPA (substituem os 3 primeiros) | `docs/adr/` | SM |
| [ ] | Sprint 1 planejado | `docs/sprints/sprint-1.md` | SM |

### Casos de uso principais

O Developer da Busca escreve a descrição de todos, usando o modelo de `docs/casos-de-uso/README.md`. O PO aceita, e quem programa cada parte confere se as regras estão certas.

| Feito | Caso de uso | Arquivo | Confere as regras |
|---|---|---|---|
| [ ] | Publicar carona | `docs/casos-de-uso/publicar-carona.md` | Publicação |
| [ ] | Buscar carona | `docs/casos-de-uso/buscar-carona.md` | Busca |
| [ ] | Solicitar vaga | `docs/casos-de-uso/solicitar-vaga.md` | SM |
| [ ] | Aprovar ou recusar solicitação | `docs/casos-de-uso/aprovar-ou-recusar-solicitacao.md` | SM |
| [ ] | Cancelar carona ou participação | `docs/casos-de-uso/cancelar-carona-ou-participacao.md` | PO |
| [ ] | Avaliar participante | `docs/casos-de-uso/avaliar-participante.md` | Busca |

## 2. Diagramas UML

Só notação UML. Fluxograma livre, C4 e BPMN não são aceitos. Todos ficam em `docs/uml/` como arquivo `.puml` e também entram no relatório.

| Feito | Diagrama | Arquivo | Responsável | Entrega |
|---|---|---|---|---|
| [ ] | Casos de uso | `casos-de-uso.puml` | PO | E1 |
| [ ] | Classes do domínio | `classes-dominio.puml` | Publicação | E1, revisado na E3 |
| [ ] | Classes da arquitetura, destacando os padrões | `classes-arquitetura.puml` | SM | E3 |
| [ ] | Sequência: buscar carona | `sequencia-buscar-carona.puml` | Busca | E2 |
| [ ] | Sequência: solicitar e aprovar vaga | `sequencia-solicitar-vaga.puml` | SM | E2 |
| [ ] | Pacotes | `pacotes.puml` | SM | E1 |
| [ ] | Estados da carona | `estados-carona.puml` | PO | E1 |
| [ ] | Implantação | não se aplica | | |

O diagrama de implantação é opcional quando o sistema roda em um só ambiente. Aqui a API e o banco H2 rodam no mesmo processo, então ele não é necessário. Isso deve ser justificado no relatório.

Diagramas de classes e de sequência precisam bater com o código, porque o professor avalia a coerência. Por isso quem programa a parte desenha o diagrama dela.

## 3. Código

| Feito | Item | Responsável | Entrega |
|---|---|---|---|
| [ ] | Publicar carona, com validação de entradas | Publicação | E1 |
| [ ] | Buscar carona por rota, com TDD | Busca | E1 e E2 |
| [ ] | Solicitar, aprovar e recusar vaga | SM | E2 |
| [ ] | Estados da carona e cancelamento | PO | E1 e E2 |
| [ ] | Avaliar participante | Busca | E3 |
| [x] | Persistência isolada por Repository, com Spring Data JPA e H2 | SM | E1 |
| [ ] | API web com tratamento de erros | Todos | E1 a E3 |

Pelo menos 3 das 5 funcionalidades precisam de regra de negócio não trivial. Busca, vaga e estados cumprem isso.

## 4. Princípios e padrões

Para cada padrão, documentar: problema, por que foi escolhido, alternativas, consequências e onde está no código.

| Feito | Padrão | Categoria | Onde | Responsável |
|---|---|---|---|---|
| [ ] | Strategy | comportamental | critérios de ordenação da busca | Busca |
| [ ] | State | comportamental | ciclo de vida da carona | PO |
| [ ] | Observer | comportamental | avisos de aprovação, recusa e cancelamento | Publicação |
| [ ] | Adapter | estrutural | API de mapas simulada | Publicação |
| [ ] | Repository | extra | persistência | SM |
| [ ] | 3 princípios SOLID com trecho real, problema evitado e benefício | relatório | Todos |

## 5. Testes

| Feito | Item | Responsável |
|---|---|---|
| [x] | Regra de 70% de cobertura do domínio no build | SM |
| [ ] | Testes unitários de cada regra | Todos |
| [ ] | Testes de integração dos fluxos principais | Todos |
| [ ] | Uso de mocks | Todos |
| [ ] | TDD com commits `test:` antes de `feat:` | SM e Busca |
| [ ] | Relatório do JaCoCo incluído na entrega | Busca |

## 6. Versionamento e processo

| Feito | Item | Responsável |
|---|---|---|
| [x] | `.gitignore` sem credenciais | SM |
| [x] | Estratégia de branches no README | SM |
| [x] | Conventional Commits no README | SM |
| [ ] | Proteção da `main` com PR aprovado e CI verde | SM |
| [ ] | Todo código entra por PR revisado por outra pessoa | Todos |
| [ ] | Tags `v0.1.0`, `v0.2.0` e `v1.0.0` | SM |
| [ ] | Quadro com tarefas atribuídas | PO |
| [ ] | 3 sprints registrados | SM |
| [ ] | Retrospectiva de cada sprint | SM |

## 7. Qualidade de código

| Feito | Item | Responsável |
|---|---|---|
| [x] | Linter (Checkstyle) no build | SM |
| [ ] | SonarCloud, se possível | Publicação |
| [ ] | Métricas iniciais: complexidade, tamanho, duplicação e cobertura | Publicação |
| [ ] | Code smells corrigidos, com antes e depois | Publicação |

## 8. CI/CD (bônus de até 5%)

| Feito | Item | Responsável |
|---|---|---|
| [x] | GitHub Actions com build, testes, cobertura e Checkstyle a cada push e PR | SM |
| [ ] | Proteção da `main` impedindo merge com CI falhando | SM |

## 9. Uso de IA

| Feito | Item | Onde fica | Responsável |
|---|---|---|---|
| [ ] | Prompts registrados em cada PR | PRs | Todos |
| [ ] | Anexo com prompts, ferramenta e versão | `docs/ia/registro-de-prompts.md` | Busca |
| [ ] | 3 casos em que a IA errou e como a equipe corrigiu | `docs/ia/registro-de-prompts.md` | Busca |
| [ ] | Code review feito por IA e avaliação dele | `docs/ia/` | SM |

## 10. Relatório técnico

| Feito | Seção | Responsável |
|---|---|---|
| [ ] | 1. Introdução, com divisão de responsabilidades | Busca |
| [ ] | 2. Requisitos | PO |
| [ ] | 3. Modelagem UML | Publicação |
| [ ] | 4. Arquitetura e ADRs | SM |
| [ ] | 5. Princípios e padrões | Todos |
| [ ] | 6. Testes | Busca |
| [ ] | 7. Qualidade de código | Publicação |
| [ ] | 8. Versionamento e processo | SM |
| [ ] | 9. CI/CD | SM |
| [ ] | 10. Uso de IA | Busca |
| [ ] | 11. Conclusões e lições aprendidas | Todos |
| [ ] | 12. Referências | Busca |

## 11. Defesa oral

- [ ] Ensaio dos 20 minutos de apresentação.
- [ ] Cada integrante explica a própria parte e os próprios testes.
- [ ] Cada integrante treina uma mudança ao vivo sem IA, como um novo critério de busca.
