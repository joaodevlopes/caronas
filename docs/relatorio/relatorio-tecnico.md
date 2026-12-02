# Relatório técnico: Plataforma de Caronas

**Instituto Federal de Minas Gerais, Campus Ribeirão das Neves**
**Disciplina:** Engenharia de Software. **Professor:** Adriano Santos
**Repositório:** https://github.com/joaodevlopes/caronas
**Versão entregue:** `v1.0.0`

---

## 1. Introdução

### 1.1 Sistema

A Plataforma de Caronas (sistema 6 da lista do enunciado) liga motoristas que têm lugares livres no carro a passageiros que fazem um trajeto parecido.

- O motorista publica uma carona com as paradas em ordem, o horário de saída e o número de vagas.
- O passageiro busca caronas que passem pela origem dele e, depois, pelo destino, e escolhe como ordenar o resultado.
- O passageiro pede uma vaga, e o motorista aprova ou recusa.
- Os dois podem desistir antes da viagem: o motorista cancela a carona, e o passageiro cancela o pedido.
- O motorista inicia e conclui a viagem. Depois dela, passageiro e motorista se avaliam com notas de 1 a 5.
- Cada ação gera um aviso para a pessoa envolvida.

### 1.2 Escopo

O sistema é uma API web (REST) com documentação Swagger. Não há tela: o foco da avaliação é a qualidade do projeto. Não há cadastro nem login: motorista e passageiro são identificados por um id enviado no JSON. O lugar de uma autenticação está marcado no código e é citado nas conclusões.

Funcionalidades entregues:

| # | Funcionalidade | Regra de negócio não trivial |
|---|---|---|
| 1 | Publicar carona | Horário no futuro, pelo menos origem e destino, sem parada repetida, pelo menos 1 vaga |
| 2 | Buscar carona | A rota precisa passar pela origem **antes** do destino; só caronas abertas; 3 critérios de ordenação |
| 3 | Pedir vaga | O motorista não pede na própria carona; um pedido ativo por passageiro; só em carona aberta |
| 4 | Aprovar ou recusar pedido | Só o motorista da carona; aprovar ocupa vaga e lota a carona na última vaga |
| 5 | Cancelar carona ou pedido | Só antes da viagem; cancelar a carona cancela os pedidos; desistir de pedido aprovado devolve a vaga e reabre a carona |
| 6 | Iniciar e concluir viagem | Ciclo de vida controlado pelo padrão State |
| 7 | Avaliar participante | Só depois da viagem concluída; só quem participou; passageiro avalia o motorista e o motorista avalia passageiros; uma vez por pessoa em cada viagem |
| 8 | Avisos | Gerados por eventos (padrão Observer) e enviados por e-mail simulado (padrão Adapter) |

### 1.3 Equipe e responsabilidades

| Integrante | Papel | Responsabilidades |
|---|---|---|
| João Gabriel Lopes (`@joaodevlopes`) | Scrum Master e líder técnico | Arquitetura, ADRs, código das camadas e dos padrões, testes, CI, diagramas de classes, sequência e pacotes, registros de sprint |
| Kerlon Willian (`@Kerlon-Willian`) | Product Owner | Backlog e quadro, priorização, histórias de usuário, diagramas de casos de uso e de estados, aceite das entregas |

Dois integrantes participaram até o Sprint 2 e deixaram a disciplina: Albert (`@Albert2145`), que escreveu a descrição dos 6 casos de uso e os primeiros diagramas, e João Victor (`@jvcalves2005-sudo`), que fez a primeira versão do diagrama de classes do domínio. As partes que eram deles (busca, avisos, métricas) foram redistribuídas no Sprint 3, como registrado na seção 8.

---

## 2. Requisitos

Os requisitos completos estão em [`docs/requisitos/historias-de-usuario.md`](../requisitos/historias-de-usuario.md).

### 2.1 Histórias de usuário

| Id | História | Prioridade | Situação |
|---|---|---|---|
| H1 | Como motorista, quero publicar uma carona para oferecer minhas vagas | Alta | Entregue |
| H2 | Como passageiro, quero buscar caronas que passem pelo meu trajeto | Alta | Entregue |
| H3 | Como passageiro, quero pedir uma vaga numa carona | Alta | Entregue |
| H4 | Como motorista, quero aprovar ou recusar pedidos | Alta | Entregue |
| H5 | Como usuário, quero receber avisos do que acontece nas minhas caronas | Média | Entregue |
| H6 | Como usuário, quero acompanhar o estado da carona | Alta | Entregue |
| H7 | Como motorista, quero cancelar uma carona | Média | Entregue |
| H8 | Como passageiro, quero cancelar minha participação | Média | Entregue |
| H9 | Como participante, quero avaliar os outros depois da viagem | Média | Entregue |

Cada história tem critérios de aceitação no arquivo de requisitos. Os critérios viraram testes: por exemplo, o critério "não posso pedir vaga em carona lotada" é o teste `naoPermitePedirVagaEmCaronaLotada` em `SolicitacaoServiceTest`.

### 2.2 Requisitos não funcionais

| Id | Requisito | Como é atendido |
|---|---|---|
| RNF1 | Persistência | Banco H2 em arquivo (`dados/caronas.mv.db`) |
| RNF2 | Busca em menos de 1 segundo com 1.000 caronas | Consulta só caronas abertas (`findByEstado`) e filtra em memória. Não foi medido com carga |
| RNF3 | Pelo menos 70% de cobertura de linhas em `entity` e `service` | Regra do JaCoCo no build. Hoje: 98,1% em `entity` e 100% em `service` |
| RNF4 | Regras independentes da API e do banco | Regras nas entidades e services; trocar o banco é mudar `application.properties` |
| RNF5 | Rodar sem instalar banco | H2 embutido; só JDK 21 e Maven |
| RNF6 | Erros claros | `TratamentoDeErros` responde 400, 403 ou 404 com mensagem em português |

---

## 3. Modelagem UML

Todos os diagramas estão em [`docs/uml/`](../uml/), em PlantUML (texto) com a imagem ao lado.

| Diagrama | Arquivo |
|---|---|
| Casos de uso | `casos-de-uso.puml` |
| Classes do domínio | `classes-dominio.puml` |
| Classes da arquitetura, com os padrões | `classes-arquitetura.puml` |
| Sequência: solicitar e aprovar vaga | `sequencia-solicitar-vaga.puml` |
| Sequência: buscar carona | `sequencia-buscar-carona.puml` |
| Pacotes | `pacotes.puml` |
| Estados da carona | `estados-carona.puml` |

A descrição textual dos 6 casos de uso principais está em [`docs/casos-de-uso/`](../casos-de-uso/).

O diagrama de implantação não foi feito: a API e o banco H2 rodam no mesmo processo, num único ambiente, e o enunciado o torna opcional nesse caso.

### 3.1 Casos de uso
![Casos de uso](../uml/casos-de-uso.png)

### 3.2 Classes do domínio
![Classes do domínio](../uml/classes-dominio.png)

### 3.3 Classes da arquitetura
![Classes da arquitetura](../uml/classes-arquitetura.png)

### 3.4 Sequência: solicitar e aprovar vaga
![Sequência solicitar vaga](../uml/sequencia-solicitar-vaga.png)

### 3.5 Sequência: buscar carona
![Sequência buscar carona](../uml/sequencia-buscar-carona.png)

### 3.6 Pacotes
![Pacotes](../uml/pacotes.png)

### 3.7 Estados da carona
![Estados da carona](../uml/estados-carona.png)

O diagrama de estados e o código seguem a mesma estrutura: cada estado do diagrama é uma classe do padrão State (seção 5).

---

## 4. Arquitetura

### 4.1 Estilo adotado: camadas (MVC sem tela)

| Pacote | Responsabilidade |
|---|---|
| `controller` | Recebe HTTP e devolve JSON. Não tem regra de negócio |
| `dto` | Formato do JSON de entrada e saída. A entidade não aparece direto na API |
| `service` | Ações do sistema. Busca nos repositories, pede às entidades que apliquem as regras e salva |
| `service.busca` | Critérios de ordenação da busca (Strategy) |
| `service.evento` | Publicador de eventos e ouvintes (Observer) e a interface `Notificador` (Adapter) |
| `entity` | Classes salvas no banco, com as regras delas, incluindo os estados da carona (State) |
| `repository` | Interfaces do Spring Data JPA (Repository) |
| `externo` | Serviço de e-mail simulado e o adaptador dele |
| `exception` | Exceções de regra e o tratamento que as transforma em resposta HTTP |
| `config` | Swagger e relógio do sistema |

A dependência segue uma direção: `controller` usa `service`, que usa `entity` e `repository`. O pacote `externo` depende de `service.evento` (implementa `Notificador`), e não o contrário. Assim, as regras não dependem do serviço de e-mail.

**Caminho de uma requisição** (aprovar vaga):
1. O Spring escolhe o método do `SolicitacaoController` pela rota e converte o JSON no DTO.
2. O controller chama `SolicitacaoService.aprovar(id, motoristaId)`.
3. O service busca o pedido no repository, pede à `Carona` que ocupe a vaga (o estado decide se pode), aprova o pedido e salva os dois numa transação.
4. O service publica o evento `PEDIDO_APROVADO`, e os ouvintes guardam o aviso e mandam o e-mail.
5. O controller converte o resultado em `SolicitacaoResponse`, e o Spring devolve JSON.

### 4.2 ADRs

As decisões estão em [`docs/adr/`](../adr/). Os 3 primeiros ADRs foram substituídos na metade do Sprint 1, e a troca está registrada nos ADRs que os substituem.

| ADR | Decisão | Status |
|---|---|---|
| 001 | Java com Javalin, sem Spring | Substituído pelo 004 |
| 002 | Arquitetura hexagonal | Substituído pelo 005 |
| 003 | SQLite com JDBC | Substituído pelo 006 |
| 004 | Spring Boot 3 com Java 21 e Maven | Aceito |
| 005 | Arquitetura em camadas no estilo MVC | Aceito |
| 006 | H2 em arquivo com Spring Data JPA | Aceito |

**Por que a troca:** a equipe conhecia Spring Boot e tinha dificuldade para explicar a montagem manual do Javalin e a hexagonal. Como cada integrante precisa explicar e alterar o próprio código na defesa, a familiaridade pesou mais. O custo foi refazer a base no fim do Sprint 1. O ganho foi um código que todos conseguem ler.

---

## 5. Princípios e padrões aplicados

### 5.1 Padrões de projeto

São 4 padrões GoF de 2 categorias (3 comportamentais e 1 estrutural), mais o Repository.

| Padrão | Categoria | Problema | Solução | Onde está | Consequências |
|---|---|---|---|---|---|
| **State** | Comportamental | O que a carona pode fazer depende do estado. Com 5 estados e 5 ações, a `Carona` teria um `if (estado == ...)` em cada método, e cada estado novo exigiria mexer em todos. | Cada estado é uma classe que sobrescreve só as ações permitidas. A `Carona` repassa a ação para `estado.regras()`. | `entity/EstadoDaCarona` e subclasses `EstadoAberta`, `EstadoLotada`, `EstadoEmAndamento`, `EstadoConcluida`, `EstadoCancelada`; `EstadoCarona.regras()` | Regras de cada estado num lugar só e testadas separadamente (`EstadosDaCaronaTest`). A avaliação entrou depois: bastou o `EstadoConcluida` dizer que aceita avaliações. Custo: 6 classes a mais. |
| **Strategy** | Comportamental | A busca ordena de jeitos diferentes. Com `switch` no service, cada critério novo obrigaria a mudar o `BuscaService`. | Interface `CriterioDeOrdenacao` com um comparador. Cada critério é um `@Component`, e o service escolhe pelo nome. | `service/busca/`: `PorHorario`, `PorVagasLivres`, `PorMenosParadas`, `PorMelhorAvaliado`; `BuscaService` | Critério novo = classe nova, sem tocar no service nem no controller. Foi assim com `PorMelhorAvaliado`, criado depois da busca pronta. A lista de critérios aceitos aparece sozinha na mensagem de erro. |
| **Observer** | Comportamental | Cada ação precisa avisar alguém (motorista ou passageiro). Chamar o e-mail direto nos services amarraria as regras ao meio de aviso. | Os services só publicam um `EventoDaCarona`. O `PublicadorDeEventos` repassa a todos os `OuvinteDeEventos`. | `service/evento/`: `PublicadorDeEventos`, `OuvinteDeEventos`, `CaixaDeAvisos`, `AvisoPorEmail` | Um aviso novo (SMS) é um ouvinte novo. Se um ouvinte falha, os outros continuam e a ação não é desfeita. Custo: o fluxo fica menos visível ao ler só o service. |
| **Adapter** | Estrutural | O serviço de e-mail tem outra interface: pede endereço em vez de id, HTML em vez de texto e responde com código numérico. | `EmailAdapter` implementa o nosso `Notificador` e traduz para `ServicoDeEmailSimulado`. | `externo/EmailAdapter`, `externo/ServicoDeEmailSimulado`, `service/evento/Notificador` | Trocar o provedor de e-mail muda só o adaptador. O código de erro vira exceção, que é como o resto do sistema trata falhas. |
| **Repository** | Extra (persistência) | As regras não podem depender do SQL nem do banco escolhido. | Interfaces `JpaRepository`; o Spring Data gera o SQL. | `repository/` | Testes de service usam mocks dos repositories, sem banco. |

**Alternativas consideradas:**
- **State:** um `switch` no enum `EstadoCarona` com as regras. É mais curto, mas junta todas as regras num método só. Mantivemos o enum para o banco, e cada valor aponta para a sua classe de regras.
- **Strategy:** um parâmetro `ordenarPor` com `if`s no service, ou ordenar no banco com `Sort`. Os dois deixam a lista de critérios fechada.
- **Observer:** os eventos do próprio Spring (`ApplicationEventPublisher`). Funcionariam, mas escondem o padrão atrás do framework, e a equipe preferiu mostrar a estrutura.
- **Adapter:** chamar o serviço de e-mail direto no ouvinte. Funciona, mas amarra o ouvinte ao formato daquele serviço.

### 5.2 Princípios SOLID com exemplos do código

**S: responsabilidade única.** Cada controller só traduz HTTP:

```java
// controller/BuscaController.java
public List<CaronaResponse> buscar(String origem, String destino, String ordenarPor) {
    return buscaService.buscar(origem, destino, ordenarPor).stream().map(CaronaResponse::de).toList();
}
```

- **Problema evitado:** regra de negócio espalhada entre controller e service, testável só subindo o servidor.
- **Benefício:** as regras são testadas com testes unitários rápidos. Os erros viram HTTP num lugar só (`TratamentoDeErros`).

**O: aberto para extensão, fechado para modificação.** A busca aceita critérios novos sem mudar o service:

```java
// service/BuscaService.java
public BuscaService(CaronaRepository caronas, List<CriterioDeOrdenacao> criterios) {
    for (CriterioDeOrdenacao criterio : criterios) {
        this.criterios.put(criterio.nome(), criterio);
    }
}
```

- **Problema evitado:** um `switch` que cresce e quebra quando alguém esquece um caso.
- **Benefício:** o critério `avaliacao` (`PorMelhorAvaliado`) foi criado depois da busca pronta, e o `BuscaService` não mudou nenhuma linha.

**L: substituição de Liskov.** A `Carona` não sabe qual estado está usando:

```java
// entity/Carona.java
public void ocuparVaga() {
    estado.regras().ocuparVaga(this);
}
```

- **Problema evitado:** código que testa o tipo do estado antes de chamar.
- **Benefício:** qualquer subclasse de `EstadoDaCarona` funciona no lugar de outra. `EstadoCancelada` não sobrescreve nenhum método e mesmo assim cumpre o contrato: recusa tudo com a mensagem certa.

**D: inversão de dependência.** O ouvinte de e-mail depende de uma interface nossa, e não do serviço de e-mail:

```java
// service/evento/AvisoPorEmail.java
public AvisoPorEmail(Notificador notificador) {
    this.notificador = notificador;
}
```

- **Problema evitado:** as regras dependendo de uma biblioteca externa.
- **Benefício:** nos testes, o `Notificador` é um mock. O mesmo vale para o relógio (`Clock`), injetado para os testes fixarem a data.

### 5.3 Outras boas práticas

- **Encapsulamento:** os métodos que mudam o estado da carona (`mudarPara`, `ocuparUmaVaga`) são visíveis só dentro do pacote `entity`. Service e controller não conseguem pular as regras.
- **Composição em vez de herança:** a `Carona` tem um `Vagas` e uma `Rota`, que são objetos de valor imutáveis com as próprias regras.
- **DRY:** a mensagem "a carona está X" vem do estado; ninguém repete a lista de estados.
- **KISS:** sem cadastro de usuário nem fila de mensagens. O e-mail é simulado e só registra no log.

---

## 6. Testes

| Tipo | Classes | O que cobre |
|---|---|---|
| Unitário de entidade | `CaronaTest`, `EstadosDaCaronaTest`, `RotaTest`, `VagasTest`, `SolicitacaoTest`, `AvaliacaoTest` | Regras de cada objeto e cada estado |
| Unitário de service, com mocks | `CaronaServiceTest`, `SolicitacaoServiceTest`, `BuscaServiceTest`, `AvaliacaoServiceTest`, `EventosTest` | Regras com mais de um objeto, com repositories e eventos simulados |
| Integração com banco | `RepositoriosTest` | Gravar e ler no H2 com JPA |
| Integração da API | `CaronaControllerTest`, `DocumentacaoApiTest` | Fluxos completos por HTTP: publicar, buscar, pedir, aprovar, desistir, cancelar, iniciar, concluir, avaliar e avisos |

- **Total:** 137 testes, todos passando.
- **Cobertura de linhas (JaCoCo):** 97,8% em `entity` e 100% em `service`, contra 70% exigidos. O build falha se ficar abaixo disso. O relatório fica em `target/site/jacoco/index.html` e é guardado pelo CI a cada execução.
- **Mocks:** Mockito nos repositories, no `PublicadorDeEventos`, no `Notificador` e no `ServicoDeEmailSimulado`. O `Clock` fixo serve de stub para a regra "horário no futuro".
- **TDD:** no histórico, o commit `test:` vem antes do `feat:` em cada módulo. Exemplos:

| Teste | Implementação |
|---|---|
| `0990ddc` test: regras de rota, vagas, carona e solicitacao | `b6ba2f2` feat: adiciona domínio de carona, rota, vagas e solicitação |
| `55aab06` test: pedir vaga, aprovar ou recusar e publicar carona | `28bb607` feat: adiciona pedido de vaga, aprovação, recusa e publicação inicial |
| `409ceb7` test: regras e fluxo da API nas camadas do Spring Boot | `29420de` feat: reescreve o sistema em Spring Boot |
| `de5a1dc` test: estados da carona, cancelamento, busca ordenada e avisos | `9cc93e2` feat: padrões State, Strategy, Observer e Adapter |
| `fd1e1e9` test: avaliação de participante e busca pelo motorista mais bem avaliado | `bf81706` feat: avaliação de participantes |

> **A completar:** imagem da página do JaCoCo no anexo.

---

## 7. Qualidade de código

- **Análise estática:** Checkstyle no build (`config/checkstyle.xml`). Regras: até 120 caracteres por linha, métodos com até 40 linhas, até 6 parâmetros, complexidade ciclomática até 10, sem imports não usados e chaves obrigatórias. A versão final tem 0 avisos.
- **Formatação:** `.editorconfig` com o mesmo padrão para todos.

> **A completar:** tabela de métricas (complexidade ciclomática, tamanho de métodos e classes, duplicação, cobertura) e os code smells encontrados e corrigidos, com antes e depois.

---

## 8. Versionamento e processo

### 8.1 Branches e commits

- **Estratégia:** GitHub Flow, descrito no README. Cada tarefa numa branch a partir da `main`, integrada por pull request com o CI verde.
- **Commits:** Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, `refactor:`, `chore:`).
- **Pull requests:** 9 PRs integrados, numerados entre #20 e #29.
- **Tags:** `v0.1.0` (proposta). A `v1.0.0` marca a entrega final.

> **A completar:** tag `v0.2.0`. Registrar com honestidade que parte dos PRs foi integrada sem revisão de outro integrante e que, na reta final, com 2 integrantes, os commits foram direto na `main` com o CI como verificação.

### 8.2 Sprints

| Sprint | Período | Objetivo | Registro |
|---|---|---|---|
| 1 | 02/11 a 16/11 | Proposta: requisitos, casos de uso, arquitetura, base do código | [`sprint-1.md`](../sprints/sprint-1.md) |
| 2 | 17/11 a 23/11 | Marco intermediário: Swagger, diagrama de classes, quadro organizado | A completar |
| 3 | 24/11 a 07/12 | Entrega final: padrões, busca, cancelamento, avaliações, avisos, UML e relatório | A completar |

O quadro do GitHub Projects ("Caronas - Quadro do time") tem as colunas Backlog, A fazer, Fazendo, Em revisão e Feito, com cada tarefa atribuída a um integrante.

---

## 9. CI/CD

O GitHub Actions (`.github/workflows/`) roda a cada push na `main` e a cada pull request:

1. Baixa o código e instala o Java 21 (Temurin), com cache do Maven.
2. Executa `mvn -B verify`, que compila, roda os 137 testes, mede a cobertura com o JaCoCo (o build falha abaixo de 70%) e aplica o Checkstyle.
3. Guarda o relatório de cobertura como artefato da execução.

> **A completar:** proteção da `main` exigindo CI verde antes do merge.

---

## 10. Uso de IA

> **A completar:** registro de prompts (ferramenta e versão), 3 casos em que a IA errou e como a equipe corrigiu, e a avaliação do code review feito por IA. Base: [`docs/ia/registro-de-prompts.md`](../ia/registro-de-prompts.md).

---

## 11. Conclusões e lições aprendidas

> **A completar** pela equipe. Pontos já identificados:
> - A troca de tecnologia no meio do Sprint 1 custou tempo, mas deixou o código explicável para todos.
> - A saída de 2 integrantes no Sprint 2 concentrou o trabalho. Teria sido melhor redistribuir as tarefas mais cedo.
> - Padrões aplicados a problemas concretos (estados, critérios, avisos) foram mais fáceis de justificar do que padrões escolhidos antes do problema aparecer.
> - Trabalho futuro: login com token no lugar do id no JSON e e-mail real no lugar do simulado.

---

## 12. Referências

- GAMMA, E.; HELM, R.; JOHNSON, R.; VLISSIDES, J. *Padrões de Projeto: soluções reutilizáveis de software orientado a objetos*. Porto Alegre: Bookman, 2000.
- MARTIN, R. C. *Arquitetura Limpa: o guia do artesão para estrutura e design de software*. Rio de Janeiro: Alta Books, 2019.
- FOWLER, M. *Patterns of Enterprise Application Architecture*. Boston: Addison-Wesley, 2002.
- SOMMERVILLE, I. *Engenharia de Software*. 10. ed. São Paulo: Pearson, 2019.
- Spring Boot Reference Documentation. https://docs.spring.io/spring-boot/
- Conventional Commits 1.0.0. https://www.conventionalcommits.org/pt-br/v1.0.0/
- NYGARD, M. *Documenting Architecture Decisions*, 2011. https://cognitect.com/blog/2011/11/15/documenting-architecture-decisions
