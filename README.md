# Plataforma de Caronas

Trabalho final de Engenharia de Software do IFMG Campus Ribeirão das Neves.

O motorista publica uma viagem com vagas livres. O passageiro busca uma carona que passe pela origem e pelo destino dele, pede uma vaga e o motorista aprova ou recusa. Depois da viagem, os participantes se avaliam.

## Equipe

| Integrante | Papel | Responsável por |
|---|---|---|
| `@joaodevlopes` | Scrum Master | Base do projeto, banco de dados e aprovação de vaga |
| _a definir_ | Busca | Busca de caronas e testes |
| _a definir_ | Product Owner | Estados da carona, cancelamento e avaliações |
| _a definir_ | Publicação | Publicação, avisos e rotas simuladas |

## Tecnologias

- Java 21
- Maven 3.9
- Javalin (API web)
- SQLite com JDBC (banco de dados)
- JUnit 5 e Mockito (testes)
- JaCoCo (cobertura de testes)
- Checkstyle (análise estática)
- PlantUML (diagramas)

## Como rodar

Pré-requisitos: JDK 21 e Maven 3.9 instalados.

```bash
mvn compile exec:java
```

A API sobe em `http://localhost:7070`. Para conferir, abra `http://localhost:7070/saude`.

## Como testar

```bash
mvn test
```

## Como analisar o código

Roda testes, gera o relatório de cobertura e aplica o Checkstyle:

```bash
mvn verify
```

- Cobertura: `target/site/jacoco/index.html`
- Regras do Checkstyle: `config/checkstyle.xml`

O GitHub Actions roda esse mesmo comando a cada push na `main` e a cada pull request.

## Estrutura do projeto

O projeto segue a arquitetura hexagonal. As regras de negócio ficam no centro e não dependem de banco nem de API.

```text
src/main/java/br/edu/ifmg/caronas/
├── dominio/       regras de negócio e interfaces de repositório
├── aplicacao/     ações do sistema, como solicitar vaga
├── adaptadores/   API web, SQLite, rotas simuladas e avisos
└── Main.java      cria as peças e liga umas às outras
docs/
├── adr/           decisões de arquitetura
├── casos-de-uso/  descrição dos casos de uso
├── ia/            registro de uso de IA
├── requisitos/    histórias de usuário e requisitos não funcionais
├── sprints/       planejamento e retrospectivas
└── uml/           diagramas UML em PlantUML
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

- PRs dos colegas são aprovados pelo Scrum Master.
- PRs do Scrum Master são aprovados pelo Product Owner. Ninguém aprova o próprio código.
- Cada PR resolve uma tarefa só e explica o que foi feito.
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
