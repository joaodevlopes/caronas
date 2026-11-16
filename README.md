# Plataforma de Caronas

Trabalho final de Engenharia de Software do IFMG Campus Ribeirão das Neves.

O motorista publica uma viagem com vagas livres. O passageiro busca uma carona que passe pela origem e pelo destino dele, pede uma vaga e o motorista aprova ou recusa. Depois da viagem, os participantes se avaliam.

## Equipe

No Scrum existem 3 papéis: Product Owner, Scrum Master e Developers. Os 4 integrantes programam, então todos são Developers. Além disso, um integrante é Product Owner e outro é Scrum Master. O Scrum Master também acumula o papel de líder técnico, que não faz parte do Scrum e está declarado separadamente.

| Integrante | Papel | Código | Documentação | UML | Relatório |
|---|---|---|---|---|---|
| `@joaodevlopes` | Scrum Master e líder técnico | Base do projeto em Spring Boot, persistência com JPA, pedido e aprovação de vaga | ADRs, registros de sprint e retrospectivas, README, code review feito por IA | Pacotes, classes da arquitetura, sequência de solicitar vaga | 4, 8 e 9 |
| `@Kerlon-Willian` | Product Owner | Estados da carona (State) e cancelamento | Backlog e quadro, histórias de usuário com critérios de aceitação, requisitos não funcionais, aceite dos casos de uso | Casos de uso, estados da carona | 2 |
| `@Albert2145` | Developer: Busca | Busca de caronas e critérios de ordenação (Strategy), com TDD, e avaliações | Descrição dos 6 casos de uso, anexo de IA com prompts e 3 erros da IA, relatório de cobertura | Sequência da busca | 1, 6, 10 e 12 |
| `@jvcalves2005-sudo` | Developer: Publicação | Publicação de carona, avisos (Observer) e rotas simuladas (Adapter) | Métricas e code smells, com antes e depois | Classes do domínio, revisão final de todos os diagramas | 3 e 7 |
| Todos | Developers | Testes da própria parte | Conferir o caso de uso da própria parte, registrar prompts no PR | Atualizar o próprio diagrama quando o código mudar | 5 e 11 |

- **Product Owner:** escreve as histórias de usuário com critérios de aceitação, os requisitos não funcionais e o diagrama de casos de uso, aceita a descrição dos casos de uso, define a prioridade do backlog, decide o que entra em cada sprint e aceita ou recusa as entregas na reunião de revisão.
- **Scrum Master:** conduz o planejamento, a revisão e a retrospectiva de cada sprint, mantém o quadro atualizado, ajuda a resolver o que trava a equipe e cobra as regras de commit e de PR.
- **Líder técnico:** cuida da arquitetura, dos ADRs e do CI, e revisa os PRs dos colegas.
- **Revisor:** um colega indicado pela equipe revisa os PRs do líder técnico, porque ninguém aprova o próprio código.

## Entregas

O checklist completo do enunciado, com responsável, local no repositório e data de cada item, está em [`docs/entregas.md`](docs/entregas.md).

| Entrega | Data | O que precisa ter |
|---|---|---|
| Proposta | 16/11 | Histórias de usuário, casos de uso com descrição, arquitetura inicial, ADRs, UML iniciais (casos de uso, classes do domínio, pacotes e estados) e repositório |
| Marco intermediário | 24/11, a confirmar | Primeiras funcionalidades, PRs revisados, testes, primeiros padrões, diagramas de sequência e sprints registrados |
| Entrega final | 02/12, a confirmar | Sistema completo, UML final, ADRs, relatório técnico com 12 seções e registro de uso de IA |
| Defesa oral | a confirmar | Apresentação de 20 minutos e perguntas individuais |

## Tecnologias

- Java 21
- Maven 3.9
- Spring Boot 3 (API web e injeção de dependência)
- Spring Data JPA com H2 (banco de dados em arquivo, sem instalação)
- JUnit 5 e Mockito (testes)
- JaCoCo (cobertura de testes)
- Checkstyle (análise estática)
- PlantUML (diagramas)

## Como rodar

Pré-requisitos: JDK 21 e Maven 3.9 instalados.

```bash
mvn spring-boot:run
```

A API sobe em `http://localhost:7070`. Para conferir, abra `http://localhost:7070/saude`.

Com o sistema no ar, a documentação da API fica em `http://localhost:7070/swagger-ui.html`. Nela dá para ver todas as rotas e testar cada uma pelo navegador, com o botão **Try it out**.

As rotas da API e um roteiro com exemplos de requisição estão em [`docs/demonstracao.md`](docs/demonstracao.md).

## Como testar

```bash
mvn test
```

Quem faz a funcionalidade escreve os testes dela. Modelo para copiar, uso de mock e passo a passo do TDD estão em [`docs/testes.md`](docs/testes.md).

## Como analisar o código

Roda testes, gera o relatório de cobertura e aplica o Checkstyle:

```bash
mvn verify
```

- Cobertura: `target/site/jacoco/index.html`
- Regras do Checkstyle: `config/checkstyle.xml`
- O build falha se a cobertura de linhas dos pacotes `entity` e `service` ficar abaixo de 70%.

O GitHub Actions roda esse mesmo comando a cada push na `main` e a cada pull request.

## Estrutura do projeto

O projeto segue a arquitetura em camadas no estilo MVC, com Spring Boot. Cada camada tem uma responsabilidade, e as regras de cada objeto ficam na entidade dele. A decisão está no [ADR 005](docs/adr/005-arquitetura-em-camadas.md).

```text
src/main/java/br/edu/ifmg/caronas/
├── controller/    recebe a requisição HTTP e devolve a resposta
├── dto/           formato do JSON de entrada e de saída
├── service/       ações do sistema, como pedir e aprovar vaga
├── entity/        classes salvas no banco, com as regras delas
├── repository/    interfaces do Spring Data JPA para salvar e buscar
├── exception/     exceções de regra e tratamento de erros da API
└── CaronasApplication.java   ponto de entrada do Spring Boot
docs/
├── adr/           decisões de arquitetura
├── casos-de-uso/  descrição dos casos de uso
├── ia/            registro de uso de IA
├── requisitos/    histórias de usuário e requisitos não funcionais
├── sprints/       planejamento e retrospectivas
├── uml/           diagramas UML em PlantUML
├── entregas.md    checklist do enunciado
└── testes.md      como escrever testes
```

## Estratégia de branches

Usamos GitHub Flow simplificado:

- `main` é a versão oficial e só recebe código por pull request aprovado.
- Cada tarefa é feita em uma branch própria, criada a partir da `main`:
  - `feature/<nome>` para funcionalidade
  - `fix/<nome>` para correção
  - `docs/<nome>` para documentação
- Cada entrega recebe uma tag de versão: `v0.1.0`, `v0.2.0` e `v1.0.0`.

### Aprovação de pull requests

- PRs dos colegas são aprovados pelo líder técnico.
- PRs do líder técnico são aprovados pelo revisor. Ninguém aprova o próprio código.
- O aprovador responde em até 1 dia.
- Cada PR resolve uma tarefa só, traz os testes da parte e explica o que foi feito.
- PR com o CI falhando não entra na `main`.
- Se o autor não souber explicar o código, o PR volta para ajuste.

### Mensagens de commit

Seguimos [Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/):

| Tipo | Uso |
|---|---|
| `feat` | nova funcionalidade |
| `fix` | correção |
| `test` | testes |
| `docs` | documentação |
| `refactor` | melhoria sem mudar o comportamento |
| `chore` | configuração |

Exemplo: `feat: adiciona publicação de carona`

## Primeiro PR de cada integrante

1. Aceite o convite do repositório no GitHub.
2. Baixe o projeto:

   ```bash
   git clone https://github.com/joaodevlopes/caronas.git
   cd caronas
   ```

3. Rode os testes com `mvn test`. Todos devem passar.
4. Crie sua branch:

   ```bash
   git checkout -b docs/meu-nome
   ```

5. Coloque seu nome na tabela de equipe deste README.
6. Envie a mudança:

   ```bash
   git add README.md
   git commit -m "docs: adiciona meu nome na equipe"
   git push -u origin docs/meu-nome
   ```

7. Abra o pull request no GitHub e preencha o modelo.

## Uso de IA

O uso de IA é permitido e deve ser declarado. Cada PR informa ferramenta, prompts e o que foi aceito, corrigido ou rejeitado. O registro completo fica em `docs/ia/registro-de-prompts.md`.

Prompts prontos para cada tarefa, já com o contexto do projeto, estão em [`docs/ia/prompts-prontos.md`](docs/ia/prompts-prontos.md).
