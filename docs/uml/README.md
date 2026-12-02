# Diagramas UML

Todos os diagramas usam apenas a notação UML e são escritos em PlantUML (`.puml`), para ficarem versionados como texto. Fluxograma livre, C4 e BPMN não são aceitos.

Para visualizar, use a extensão PlantUML do VS Code ou do IntelliJ, ou o site https://www.plantuml.com/plantuml.

## Diagramas exigidos

| Diagrama | Arquivo | O que mostra |
|---|---|---|
| Casos de uso | `casos-de-uso.puml` | Atores (motorista e passageiro) e o que cada um faz |
| Classes do domínio | `classes-dominio.puml` | Carona, Solicitacao, Avaliacao, Aviso, valores (Rota, Vagas) e as classes do padrão State |
| Classes da arquitetura | `classes-arquitetura.puml` | Camadas e os padrões Strategy, Observer, Adapter, State e Repository |
| Sequência: solicitar e aprovar vaga | `sequencia-solicitar-vaga.puml` | Pedido do passageiro e aprovação do motorista, com os avisos |
| Sequência: buscar carona | `sequencia-buscar-carona.puml` | Busca por trajeto com o critério de ordenação escolhido |
| Pacotes | `pacotes.puml` | Organização em camadas do código |
| Estados da carona | `estados-carona.puml` | Ciclo de vida da carona, igual às classes do padrão State |

O diagrama de implantação é opcional, porque o sistema roda em um só ambiente.

Cada `.puml` tem a imagem `.png` ao lado, gerada com o PlantUML. Os diagramas de classes e de sequência batem com o código da versão `v1.0.0`.

O checklist completo do trabalho está em [`../entregas.md`](../entregas.md).
