# Diagramas UML

Todos os diagramas usam apenas a notação UML e são escritos em PlantUML (`.puml`), para ficarem versionados como texto. Fluxograma livre, C4 e BPMN não são aceitos.

Para visualizar, use a extensão PlantUML do VS Code ou do IntelliJ, ou o site https://www.plantuml.com/plantuml.

## Diagramas exigidos

| Diagrama | Arquivo | Responsável | Entrega |
|---|---|---|---|
| Casos de uso | `casos-de-uso.puml` | Product Owner | Proposta |
| Classes do domínio | `classes-dominio.puml` | Publicação | Proposta, revisado na final |
| Classes da arquitetura, destacando os padrões | `classes-arquitetura.puml` | Líder técnico | Final |
| Sequência: buscar carona | `sequencia-buscar-carona.puml` | Busca | Marco intermediário |
| Sequência: solicitar e aprovar vaga | `sequencia-solicitar-vaga.puml` | Líder técnico | Marco intermediário |
| Pacotes | `pacotes.puml` | Líder técnico | Proposta |
| Estados da carona | `estados-carona.puml` | Product Owner | Proposta |

O diagrama de implantação é opcional, porque o sistema roda em um só ambiente.

Diagramas de classes e de sequência precisam bater com o código. Quem muda o código atualiza o diagrama no mesmo PR.

O checklist completo do trabalho está em [`../entregas.md`](../entregas.md).
