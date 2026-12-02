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

- **Total:** 138 testes, todos passando.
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

### 7.1 Ferramentas

| Ferramenta | O que faz | Onde |
|---|---|---|
| Checkstyle | Formatação e tamanho: até 120 caracteres por linha, métodos com até 40 linhas, até 6 parâmetros, complexidade ciclomática até 10, sem imports não usados, chaves obrigatórias | `config/checkstyle.xml` |
| PMD | Design, boas práticas e erros comuns (regras `bestpractices`, `design` e `errorprone`) | `config/pmd.xml` |
| CPD (do PMD) | Trechos de código duplicados com 50 tokens ou mais | `pom.xml` |
| JaCoCo | Cobertura de testes por linha | `pom.xml` |
| `.editorconfig` | Mesmo padrão de indentação e fim de linha em todos os editores | raiz do projeto |

As quatro primeiras rodam no `mvn verify`, no computador e no CI, e qualquer violação faz o build falhar. Na versão final: **0 avisos** do Checkstyle, **0** do PMD e **0 trechos duplicados**.

No PMD, 3 regras foram desligadas, cada uma com o motivo no arquivo de configuração:
- `LawOfDemeter`: chamadas encadeadas como `carona.getRota().passaPor(...)` são legíveis em Java.
- `DataClass`: entidades e DTOs têm dados e getters de propósito.
- `LoosePackageCoupling`: a direção das dependências já está no diagrama de pacotes.

O SonarCloud não foi usado. O PMD cobre as mesmas categorias de regras e não exige conta nem token no CI.

### 7.2 Métricas

Medidas com o PMD (complexidade ciclomática e NCSS, que conta só as linhas com comando, sem comentários e linhas em branco) e com o JaCoCo. Só o código de produção (`src/main`). "Antes" é a versão do marco intermediário (`v0.2.0`, 23/11); "depois" é a versão final.

| Métrica | Antes (23/11) | Depois (final) |
|---|---|---|
| Arquivos `.java` | 25 | 64 |
| Linhas (com comentários) | 886 | 2.298 |
| Métodos e construtores | 69 | 182 |
| Complexidade ciclomática média por método | 1,42 | 1,45 |
| Maior complexidade de um método | 7 (`solicitarVaga`) | 7 (`solicitarVaga` e `avaliar`) |
| Métodos com complexidade 5 ou mais | 2 | 7 |
| Tamanho médio de método (NCSS) | 2,8 | 2,8 |
| Maior método (NCSS) | 12 (`solicitarVaga`) | 14 (`avaliar`) |
| Maior classe (NCSS) | `Carona`, 48 | `Carona`, 70 |
| Trechos duplicados (CPD) | 0 | 0 |
| Testes | 65 | 138 |
| Cobertura de linhas em `entity` | 99,1% | 98,1% |
| Cobertura de linhas em `service` | 100% | 100% |

O sistema ficou 2,6 vezes maior, e a complexidade média por método ficou praticamente igual. Os padrões espalharam as regras em métodos pequenos: 151 dos 182 métodos têm complexidade 1. Os 7 métodos com complexidade de 5 a 7 são todos de validação (publicar, pedir vaga, avaliar, escolher o critério de busca), onde cada `if` é uma regra de negócio com mensagem própria.

### 7.3 Code smells encontrados e corrigidos

**Encontrados ao longo do desenvolvimento:**

| Code smell | Onde estava | Correção | Commit |
|---|---|---|---|
| Controller usando o service de outro assunto | `CaronaController` recebia também o `SolicitacaoService` para a rota de pedir vaga | Rota movida para o `SolicitacaoController`; cada controller usa só o próprio service | `fdaca0e` |
| Condicional por tipo (*switch statements*) | `Carona.ocuparVaga` e `liberarVaga` testavam `estado == ABERTA` e `estado == LOTADA`, e cancelar, iniciar e concluir iam repetir o mesmo `if` | Padrão State: uma classe por estado | `9cc93e2` |
| Regra duplicada | `SolicitacaoService` repetia `carona.getEstado() != ABERTA`, a mesma regra que a `Carona` já conferia | `carona.aceitaPedidos()`, decidido pelo estado | `9cc93e2` |
| Teste dependente da data | Testes com saída em 20/11/2026: ao ser criada a regra "horário no futuro", eles passariam a falhar depois dessa data | Relógio (`Clock`) injetado no service; testes com relógio parado e datas em 2030 | `de5a1dc` e `9cc93e2` |

**Antes e depois do primeiro uso do PMD (02/12):** 12 avisos.

| Aviso do PMD | Onde | O que foi feito |
|---|---|---|
| `CyclomaticComplexity` (12) | Construtor de `Avaliacao` | Dividido em `exigirPessoasDiferentes`, `exigirNotaValida` e `guardarComentario`. Complexidade 12 para 3. |
| `NullAssignment` | `Avaliacao`, comentário em branco virava `null` por atribuição | O campo só recebe valor quando há comentário |
| `CyclomaticComplexity` (12) e `UseObjectForClearerAPI` | `AvaliacaoService.avaliar` com 4 textos soltos (fácil trocar avaliador por avaliado) | Objeto de parâmetro `NovaAvaliacao` e regras separadas em `exigirQuePodeSerAvaliado`. Complexidade 12 para 7. |
| `AvoidFieldNameMatchingMethodName` | `EstadoCarona`: campo e método chamados `regras` | Campo renomeado para `comportamento` |
| `MissingSerialVersionUID` (3) | As 3 exceções | `serialVersionUID` declarado |
| `TooManyMethods` | `Carona` | Mantido e justificado no código: é a raiz do agregado, e os métodos de ação só repassam ao State |
| `AbstractClassWithoutAbstractMethod` | `EstadoDaCarona` | Mantido e justificado: o comportamento padrão de toda ação é recusar, por isso os métodos têm corpo |
| `AvoidCatchingGenericException` | `PublicadorDeEventos` | Mantido e justificado: isolar a falha de qualquer ouvinte é o objetivo |
| `UseUtilityClass` | `CaronasApplication` | Mantido e justificado: o Spring precisa criar um objeto dessa classe |

Resultado: 8 avisos corrigidos e 4 mantidos com justificativa escrita no próprio código (`@SuppressWarnings` com comentário). Depois disso, o PMD passou a rodar no build e barra qualquer aviso novo.

**Exemplo de antes e depois (condicional por tipo, corrigido com State):**

```java
// Antes: Carona.java, versão de 23/11
public void ocuparVaga() {
    if (estado != EstadoCarona.ABERTA) {
        throw new RegraVioladaException("A carona está " + estado.getDescricao() + ".");
    }
    vagas = vagas.ocupar();
    if (vagas.cheias()) {
        estado = EstadoCarona.LOTADA;
    }
}
```

```java
// Depois: Carona.java repassa ao estado...
public void ocuparVaga() {
    estado.regras().ocuparVaga(this);
}

// ...e só o EstadoAberta sabe ocupar. Os outros estados recusam pela regra padrão.
final class EstadoAberta extends EstadoDaCarona {
    @Override
    void ocuparVaga(Carona carona) {
        carona.ocuparUmaVaga();
        if (carona.vagasCheias()) {
            carona.mudarPara(EstadoCarona.LOTADA);
        }
    }
}
```

---

## 8. Versionamento e processo

### 8.1 Branches, commits e pull requests

- **Estratégia de branches:** GitHub Flow, descrito no README. Cada tarefa numa branch criada a partir da `main` e integrada por pull request com o CI verde.
- **Commits:** Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, `refactor:`, `chore:`).
- **Pull requests:** 9 integrados, numerados entre #20 e #29.
  - Revisados por outro integrante: #22 e #23 (Albert, aprovados pelo SM) e #28 (SM, aprovado por Albert).
  - Integrados pelo próprio autor, sem revisão: 6 do SM no Sprint 1 e o #29 de JV no Sprint 2.
- **Sprint 3, sem PR:** com 2 integrantes, os commits foram direto na `main`, verificados pelo CI (seção 8.3).
- **Tags:** `v0.1.0` na proposta (16/11), `v0.2.0` no marco intermediário (23/11) e `v1.0.0` na entrega final.

A revisão por pares foi o ponto mais fraco do processo. A regra "ninguém aprova o próprio código" só foi cumprida em 3 dos 9 PRs, e não houve PR no Sprint 3.

### 8.2 Contribuição de cada integrante

| Integrante | Commits sem merge | O que fez |
|---|---|---|
| `@joaodevlopes` (SM) | 39 | Código, testes, CI, ADRs, diagramas de classes, sequência e pacotes, sprints e relatório |
| `@Kerlon-Willian` (PO) | 0 | Backlog e quadro (GitHub Projects), estudo e apresentação do State e dos requisitos, revisão do relatório |
| `@Albert2145` (saiu no Sprint 3) | 2 | Histórias de usuário, casos de uso e sua descrição, diagramas de casos de uso e de estados, revisão do PR #28 |
| `@jvcalves2005-sudo` (saiu no Sprint 3) | 3 (2 com o nome "João Victor") | Diagrama de classes do domínio (PR #29) |

### 8.3 Sprints e retrospectivas

| Sprint | Período | Objetivo | Registro |
|---|---|---|---|
| 1 | 02/11 a 16/11 | Proposta: requisitos, casos de uso, arquitetura e base do código | [`sprint-1.md`](../sprints/sprint-1.md) |
| 2 | 17/11 a 23/11 | Marco intermediário: Sprint 1 registrado, backlog priorizado, diagrama de classes | [`sprint-2.md`](../sprints/sprint-2.md) |
| 3 | 24/11 a 07/12 | Entrega final: padrões, busca, cancelamento, avaliações, avisos, UML, qualidade e relatório | [`sprint-3.md`](../sprints/sprint-3.md) |

Cada registro tem as tarefas com responsável e situação, as reuniões e a retrospectiva (o que funcionou, o que não funcionou e o que mudar).

Principais ajustes entre os sprints:
- **Depois do Sprint 1:** PR do SM só com aprovação de outro integrante; nada direto na `main`; prazo em cada tarefa. A primeira regra foi cumprida no PR #28. A segunda foi quebrada no Sprint 3, de forma registrada.
- **Depois do Sprint 2:** planejar no primeiro dia e começar pelo código dos padrões. O código veio primeiro, mas o planejamento só aconteceu em 01/12, depois da saída de 2 integrantes.

O quadro do GitHub Projects ("Caronas - Quadro do time") tem as colunas Backlog, A fazer, Fazendo, Em revisão e Feito, com cada tarefa atribuída a um integrante. O PO priorizou o backlog no Sprint 2.

---

## 9. CI/CD

O GitHub Actions (`.github/workflows/ci.yml`) roda a cada push na `main` e a cada pull request:

1. Baixa o código e instala o Java 21 (Temurin), com cache do Maven.
2. Executa `mvn -B verify`. Ele compila, roda os 138 testes, mede a cobertura com o JaCoCo e aplica Checkstyle, PMD e CPD.
3. Guarda o relatório de cobertura como artefato da execução, para baixar pelo GitHub.

O build falha se algum teste quebrar, se a cobertura de `entity` e `service` ficar abaixo de 70% ou se houver qualquer aviso do Checkstyle, do PMD ou do CPD. Todas as execuções da versão final passaram.

A `main` não foi protegida no GitHub (issue #3). Nos Sprints 1 e 2, por esquecimento. No Sprint 3, com 2 integrantes e sem revisores, exigir PR aprovado travaria todos os envios. Por isso o CI não impede o merge: ele avisa, e a equipe só seguia com o build verde.

---

## 10. Uso de IA

### 10.1 Ferramenta e registro de prompts

- **Ferramenta:** Claude Code (Anthropic), com o modelo Claude Opus 5.5, usado no terminal e no aplicativo para desktop, dentro do repositório.
- **Registro completo:** [`docs/ia/registro-de-prompts.md`](../ia/registro-de-prompts.md), com data, integrante, prompt resumido, resultado e se foi aceito, corrigido ou rejeitado.
- **Cuidados:** nenhuma credencial, senha ou dado pessoal foi passado à IA. Os ids de usuário do sistema são fictícios ("ana", "bruno").

Resumo dos usos:

| Fase | Para que a IA foi usada | Resultado |
|---|---|---|
| Sprint 1 | Estrutura inicial (Maven, CI, Checkstyle) e primeira versão do domínio com TDD | Aceito |
| Sprint 1 | Arquitetura com Javalin, hexagonal e SQLite | Rejeitado depois: trocado por Spring Boot em camadas (caso 1 abaixo) |
| Sprint 1 | Reescrita em Spring Boot, Swagger e scripts de demonstração | Aceito, com revisão do SM |
| Sprint 2 | Explicação do fluxo da requisição para estudo, e diagrama para a reunião | O primeiro diagrama foi rejeitado por ter informação demais; o SM pediu uma versão simples |
| Sprint 2 | Conferir se o diagrama de classes do PR #29 batia com o código | 3 diferenças apontadas; JV corrigiu |
| Sprint 3 | Plano da reta final e implementação dos padrões, da busca, do cancelamento e das avaliações | Aceito depois dos testes; 2 erros corrigidos (casos 2 e 3) |
| Sprint 3 | Diagramas UML, métricas, registros de sprint e primeira versão deste relatório | Aceito, com revisão da equipe |

### 10.2 Casos em que a IA errou

**Caso 1: arquitetura inadequada para a equipe.**
- **O que a IA gerou:** a base do projeto, montada com a IA no início do Sprint 1, usava Javalin sem Spring, arquitetura hexagonal e SQLite com SQL escrito à mão (ADRs 001 a 003). Tecnicamente funcionava e os testes passavam.
- **O problema:** era uma solução inadequada ao contexto. A equipe não conseguia explicar a montagem manual das dependências nem as portas e adaptadores, e o enunciado exige que cada integrante explique e altere o próprio código na defesa.
- **Como a equipe percebeu:** a equipe conhecia Spring Boot, mas tinha dificuldade para explicar e manter a montagem feita à mão (contexto do ADR 004). A troca foi decidida na call de 15/11.
- **Correção:** troca para Spring Boot em camadas e H2 com JPA, registrada nos ADRs 004 a 006, que substituem os anteriores.

**Caso 2: método com responsabilidades demais e regra duplicada.**
- **O que a IA gerou:** `AvaliacaoService.avaliar(caronaId, avaliadorId, avaliadoId, nota, comentario)`, com 4 textos soltos e todas as validações num método só (complexidade ciclomática 12). O construtor da `Avaliacao` tinha o mesmo problema.
- **O problema:** violação do princípio de responsabilidade única e do KISS: um método difícil de ler e de testar. Com 4 textos seguidos, trocar avaliador por avaliado na chamada compilaria sem erro.
- **Como a equipe percebeu:** o PMD apontou `CyclomaticComplexity` e `UseObjectForClearerAPI` na primeira análise.
- **Correção:** objeto de parâmetro `NovaAvaliacao` e validações separadas em métodos menores (commit `6c676dc`).

**Caso 3: dependência escondida do id gerado pelo banco.**
- **O que a IA gerou:** para achar os participantes da viagem, o `AvaliacaoService` buscava os pedidos com `carona.getId()`, e não com o `caronaId` recebido na requisição.
- **O problema:** o método dependia de a carona já ter um id gerado pelo banco. Com uma carona criada em memória, como nos testes unitários, ninguém era considerado participante, e todas as avaliações eram recusadas.
- **Como a equipe percebeu:** 8 dos 11 testes do `AvaliacaoServiceTest` falharam na primeira execução ("Só quem participou da viagem pode avaliar").
- **Correção:** usar o `caronaId` recebido, que é o mesmo valor que a requisição informa, antes do commit `bf81706`.

### 10.3 Testes e responsabilidade

Os testes foram escritos a partir dos critérios de aceitação das histórias de usuário (seção 2), e cada critério virou ao menos um teste com nome em português que descreve a regra, como `soDepoisQueAViagemTermina` e `passageiroNaoAvaliaOutroPassageiro`.

> **A completar pela equipe:** quais testes cada integrante escreveu ou reescreveu à mão e como conferiu os testes gerados com a IA. O enunciado exige que os testes que validam código gerado por IA sejam elaborados e compreendidos pela equipe.

### 10.4 IA como revisora

Ao final do Sprint 3, a IA fez um code review do projeto inteiro. Avaliação de cada apontamento:

| Apontamento da IA | Avaliação da equipe | O que foi feito |
|---|---|---|
| Duas aprovações ao mesmo tempo da última vaga podem passar do número de vagas, porque nada impede duas gravações simultâneas da mesma carona | Faz sentido | Implementado: `@Version` na `Carona` (trava otimista); o conflito responde HTTP 409 |
| As exceções não declaram `serialVersionUID` | Faz sentido, impacto baixo | Implementado |
| Os avisos são publicados dentro da transação: se ela falhar depois, o e-mail já terá saído | Faz sentido | Não implementado. A publicação é o último passo de cada método, então o risco é pequeno. A solução seria publicar só depois do commit (`@TransactionalEventListener`). Fica como trabalho futuro. |
| A busca carrega todas as caronas abertas e filtra a rota em memória | Faz sentido em escala | Não implementado. Para o volume do trabalho (RNF2), basta. Com muitas caronas, a busca pela parada deveria ir para o banco. |
| O critério `avaliacao` faz uma consulta de média por motorista | Faz sentido | Atenuado: a média de cada motorista é calculada uma vez por busca e guardada. Uma consulta agrupada seria melhor. |
| Qualquer pessoa pode agir em nome de outra, porque o id vai no JSON | Faz sentido | Fora do escopo: o sistema não tem login. Está nas conclusões como trabalho futuro. |
| Validar as entradas com Bean Validation (`@NotBlank`, `@Min`) nos DTOs | Falso alarme para este projeto | Não implementado. As regras ficam no domínio (RNF4) e valem para qualquer entrada, não só para a API. Repetir nos DTOs duplicaria as regras. |
| A `Carona` tem métodos demais (*God class*) | Falso alarme | Mantido: é a raiz do agregado, e cada método de ação tem complexidade 1, porque só repassa ao State. |

A revisão acertou nos riscos de concorrência e de escala, que a equipe não tinha considerado. Errou ao tratar decisões de projeto (regras no domínio, agregado com muitos métodos pequenos) como defeitos, porque não levou em conta os requisitos não funcionais.

---

## 11. Conclusões e lições aprendidas

O sistema final cumpre os requisitos mínimos do enunciado:
- 8 funcionalidades, sendo 6 com regra de negócio não trivial.
- Persistência isolada por Repository.
- 4 padrões GoF de 2 categorias, cada um aplicado a um problema concreto do código.
- 3 ADRs em vigor.
- Os diagramas UML exigidos, de acordo com o código.
- 138 testes, com 98% de cobertura no domínio.
- CI com build, testes, cobertura, Checkstyle, PMD e detecção de duplicação.

**Lições aprendidas:**
- **Padrão vem do problema.** O State e o Strategy foram fáceis de justificar porque o problema já estava no código (o `if` de estado repetido e a ordenação fixa). O Strategy se pagou na prática: o critério por avaliação entrou depois e não mudou o `BuscaService`.
- **Ferramenta de análise ensina.** O PMD apontou um método de complexidade 12 que parecia normal na leitura. A métrica tornou o problema visível e a correção, objetiva.
- **Escolha técnica tem que caber na equipe.** A arquitetura hexagonal era mais elegante, mas uma equipe que não explica o próprio código não cumpre o objetivo do trabalho. Trocar no meio do Sprint 1 custou tempo e foi a decisão certa.
- **Processo depende de redistribuir cedo.** Tarefas paradas só foram redistribuídas no fim dos sprints, e a saída de 2 integrantes concentrou o código numa pessoa e eliminou a revisão por pares.
- **IA acelera, mas a responsabilidade é da equipe.** A IA errou nos 3 casos da seção 10; os 3 foram pegos por reunião, ferramenta de análise e teste. Sem testes e sem PMD, os casos 2 e 3 teriam passado.

**Trabalho futuro:**
- Login com token no lugar do id no JSON.
- Publicar os avisos só depois do commit da transação.
- Busca por parada direto no banco.
- E-mail real no lugar do simulado: só o `EmailAdapter` muda.

> **A completar pela equipe:** lições pessoais de cada integrante, se quiserem.

---

## 12. Referências

- GAMMA, E.; HELM, R.; JOHNSON, R.; VLISSIDES, J. *Padrões de Projeto: soluções reutilizáveis de software orientado a objetos*. Porto Alegre: Bookman, 2000.
- MARTIN, R. C. *Arquitetura Limpa: o guia do artesão para estrutura e design de software*. Rio de Janeiro: Alta Books, 2019.
- FOWLER, M. *Patterns of Enterprise Application Architecture*. Boston: Addison-Wesley, 2002.
- SOMMERVILLE, I. *Engenharia de Software*. 10. ed. São Paulo: Pearson, 2019.
- Spring Boot Reference Documentation. https://docs.spring.io/spring-boot/
- Conventional Commits 1.0.0. https://www.conventionalcommits.org/pt-br/v1.0.0/
- NYGARD, M. *Documenting Architecture Decisions*, 2011. https://cognitect.com/blog/2011/11/15/documenting-architecture-decisions
