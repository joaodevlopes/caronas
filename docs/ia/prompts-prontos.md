# Prompts prontos

Prompts para usar com qualquer IA (ChatGPT, Claude, Gemini, Copilot). Eles já explicam o projeto, então o resultado sai no padrão da equipe.

## Como usar

1. Copie o **contexto do projeto** abaixo e cole no início da conversa com a IA.
2. Depois cole o prompt da sua tarefa.
3. Leia o resultado inteiro e corrija o que estiver errado. A IA erra regra de negócio com frequência.
4. Salve o arquivo no lugar indicado e abra um PR.
5. No PR, preencha a parte "Uso de IA": ferramenta, versão, prompt usado e o que você aceitou, corrigiu ou rejeitou.

**Achou um erro da IA?** Anote no PR. O enunciado exige pelo menos 3 casos de erro da IA no relatório, e esses exemplos valem nota.

Nunca cole senha, token ou dado pessoal na IA.

## Contexto do projeto

```text
Estou em uma equipe de 4 pessoas fazendo o trabalho final de Engenharia de Software.

Sistema: Plataforma de Caronas, parecida com o BlaBlaCar (não é como o Uber).
- O motorista publica uma viagem planejada: origem, destino, paradas no caminho, data e hora e número de vagas.
- O passageiro busca caronas por origem e destino. Uma carona serve se passa pela origem do passageiro antes do destino dele, na ordem das paradas, e tem vaga livre.
- O passageiro pede uma vaga. O motorista aprova ou recusa.
- A carona tem estados: Aberta, Lotada, Em andamento, Concluída e Cancelada.
- O cancelamento depende da antecedência em relação ao horário da viagem.
- Depois da viagem concluída, motorista e passageiros se avaliam com nota de 1 a 5, uma vez por viagem.
- Ao aprovar, recusar ou cancelar, o sistema gera avisos (apenas salvos ou impressos, sem e-mail real).
- As paradas da rota vêm de uma API de mapas simulada.

Fora do escopo: login real, telas, mapa real, pagamento e chat. O usuário é identificado por um usuarioId na requisição.

Tecnologia: Java 21, Maven, Spring Boot 3, Spring Data JPA com banco H2, JUnit 5, Mockito, MockMvc, JaCoCo e Checkstyle.
Arquitetura em camadas no estilo MVC, pacote base br.edu.ifmg.caronas:
- controller: recebe a requisição HTTP e devolve a resposta. Sem regra de negócio.
- dto: records com o JSON de entrada e de saída.
- service: ações do sistema, como pedir e aprovar vaga. Usa os repositories e chama as regras das entidades.
- entity: classes JPA com as regras delas, como Carona.ocuparVaga(). Nada de modelo anêmico.
- repository: interfaces que estendem JpaRepository.
- exception: RegraVioladaException (400), NaoEncontradoException (404), AcessoNegadoException (403) e o @RestControllerAdvice.
Padrões usados: Strategy (critérios de ordenação da busca), State (estados da carona), Observer (avisos), Adapter (API de mapas simulada) e Repository (persistência).

Diagramas: somente notação UML, escritos em PlantUML. Nada de fluxograma livre, C4 ou BPMN.
Escreva em português do Brasil, com nomes de classes e métodos em português.
```

## Product Owner

### Histórias de usuário

Arquivo: `docs/requisitos/historias-de-usuario.md`

```text
Escreva as histórias de usuário do sistema no formato "Como <papel>, quero <ação> para <objetivo>".
Cubra: publicar carona, buscar carona, solicitar vaga, aprovar ou recusar solicitação, cancelar carona, cancelar participação, avaliar participante e acompanhar os estados da carona.
Para cada história, liste de 3 a 5 critérios de aceitação objetivos e testáveis, incluindo os casos de erro.
No fim, liste de 4 a 6 requisitos não funcionais mensuráveis, como tempo de resposta da busca, persistência após reinício e cobertura de testes.
Responda em Markdown, com um título de nível 2 para cada história.
```

### Descrição dos casos de uso

Arquivos: um por caso em `docs/casos-de-uso/`, por exemplo `buscar-carona.md`

```text
Escreva a descrição textual do caso de uso "<NOME DO CASO DE USO>" seguindo este modelo:

# Caso de uso: Nome
- Ator principal:
- Pré-condições:
- Pós-condições:
## Fluxo principal
(passos numerados alternando ator e sistema)
## Fluxos alternativos
(cada um ligado ao passo do fluxo principal, por exemplo 3a, 3b)

Inclua todos os casos de erro das regras de negócio. Não invente funcionalidades fora do escopo.
```

Casos de uso: publicar carona, buscar carona, solicitar vaga, aprovar ou recusar solicitação, cancelar carona ou participação, avaliar participante. Depois de escrever cada um, peça para quem programa aquela parte conferir as regras.

### Diagrama de casos de uso

Arquivo: `docs/uml/casos-de-uso.puml`

```text
Gere um diagrama de casos de uso UML em PlantUML para o sistema.
Atores: Motorista e Passageiro. Se fizer sentido, use um ator Usuário generalizando os dois.
Casos de uso: publicar carona, buscar carona, solicitar vaga, aprovar ou recusar solicitação, cancelar carona, cancelar participação e avaliar participante.
Use <<include>> ou <<extend>> só quando a relação for real, e explique cada uma em um comentário.
Coloque tudo dentro de um retângulo com o nome do sistema.
```

### Diagrama de estados

Arquivo: `docs/uml/estados-carona.puml`

```text
Gere um diagrama de estados UML em PlantUML para a Carona.
Estados: Aberta, Lotada, Em andamento, Concluída e Cancelada.
Cada transição deve mostrar o evento que a causa, por exemplo "vaga aprovada [última vaga]" ou "motorista cancela".
Indique o estado inicial e os estados finais.
Liste também, em um comentário, quais ações são proibidas em cada estado.
```

## Publicação

### Diagrama de classes do domínio

Arquivo: `docs/uml/classes-dominio.puml`

```text
Gere um diagrama de classes UML em PlantUML com as classes do domínio: Usuario, Carona, Parada, Solicitacao e Avaliacao.
Mostre atributos principais com tipos, métodos que representam regras de negócio, multiplicidades e o tipo de cada relação (associação, agregação ou composição).
Não inclua classes de banco, API ou framework.
Depois do diagrama, explique em uma frase cada relação escolhida.
```

Combine os nomes das classes com o líder técnico antes de abrir o PR, porque ele cria essas classes no código.

### Publicar carona

```text
Vou implementar a funcionalidade "publicar carona" com TDD.
Regras: o horário precisa estar no futuro, deve haver pelo menos 1 vaga e origem e destino precisam ser diferentes.
Primeiro, escreva apenas os testes JUnit 5 dessas regras, um teste do caminho certo e um teste para cada regra quebrada.
Não escreva o código de produção ainda. Explique o que cada teste confere.
```

Faça o commit `test:` com os testes e só então peça o código, em outra mensagem.

## Busca

### Busca com TDD

```text
Vou implementar a busca de caronas com TDD.
Regra: uma carona serve para o passageiro se a origem dele aparece antes do destino na lista ordenada de paradas da carona e se ela tem vaga livre. Caronas canceladas ou concluídas não aparecem.
Primeiro, escreva apenas os testes JUnit 5: rota que serve, origem e destino na ordem errada, ponto que não está na rota, carona sem vaga e carona cancelada.
Não escreva o código de produção ainda. Explique o que cada teste confere.
```

### Critérios de ordenação com Strategy

```text
Quero ordenar o resultado da busca por critérios diferentes: horário de saída e menor número de paradas. Depois virá um critério por reputação do motorista.
Proponha uma interface Strategy para isso, em Java 21, no pacote service, e uma classe para cada critério.
Explique por que Strategy resolve o problema melhor do que um if ou switch dentro da busca, e quais alternativas existiam.
```

## Todos

### Entender código antes de enviar

```text
Explique este código linha por linha, como se eu fosse apresentar para o professor amanhã.
Depois, me faça 5 perguntas que um professor faria sobre ele, incluindo uma pedindo para mudar uma regra.
<COLE O CÓDIGO>
```

Se você não souber responder às perguntas, ainda não está pronto para abrir o PR.

### Revisar antes do PR

```text
Revise este código como um professor de Engenharia de Software.
Aponte violações de SOLID, nomes ruins, métodos grandes demais, regras de negócio no controller, entidades sem comportamento e testes faltando.
Para cada problema, diga se é grave ou apenas sugestão.
<COLE O CÓDIGO>
```

Anote o que a IA apontou e o que você corrigiu. Isso serve para a seção de IA do relatório.
