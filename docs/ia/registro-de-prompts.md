# Registro de uso de IA

Cada uso relevante de IA entra nesta tabela. O enunciado exige ferramenta, versão e o que foi aceito, corrigido ou rejeitado.

**Ferramenta usada em todos os registros:** Claude Code (Anthropic), modelo Claude Opus 5.5, no terminal e no aplicativo para desktop, com acesso ao repositório.

**Cuidados:** nenhuma senha, token ou dado pessoal foi passado à IA. Os usuários do sistema nos exemplos e testes são fictícios ("ana", "bruno", "carla").

| Data | Integrante | Prompt resumido | Resultado | Aceito, corrigido ou rejeitado |
|---|---|---|---|---|
| 04/11 | `@joaodevlopes` | Montar a estrutura inicial do repositório: Maven, pastas, rota de saúde, teste, Checkstyle, CI e modelos do GitHub | Estrutura criada e build verificado | Aceito |
| 12/11 | `@joaodevlopes` | Criar o domínio (carona, rota, vagas, solicitação) com TDD: primeiro os testes, depois o código | Commits `test:` antes de `feat:` | Aceito |
| 12/11 | `@joaodevlopes` | Persistência com SQLite e API com Javalin, em arquitetura hexagonal | Funcionou, com testes de integração | Rejeitado depois: a equipe não conseguia explicar (caso 1) |
| 15/11 | `@joaodevlopes` | Reescrever em Spring Boot com camadas controller, dto, service, entity e repository, mantendo as regras e os testes | 65 testes passando; ADRs 004 a 006 | Aceito, com revisão do SM |
| 15/11 | `@joaodevlopes` | Cada controller deve usar só o próprio service | Rota de pedir vaga movida para o `SolicitacaoController` | Aceito |
| 15/11 | `@joaodevlopes` | Documentar a API com Swagger, organizada por assunto | Página do Swagger com exemplos | Aceito |
| 16/11 | `@joaodevlopes` | Registrar o Sprint 1 com tarefas, reuniões, PRs e retrospectiva, a partir das issues e do histórico | `docs/sprints/sprint-1.md` | Corrigido: datas de reunião conferidas pelo SM |
| 16/11 | `@joaodevlopes` | Explicar o caminho de uma requisição desde o JSON até a resposta, e montar um diagrama para a reunião da equipe | Diagrama com 6 páginas | Rejeitado: informação demais. Refeito numa página só, a pedido do SM |
| 23/11 | `@joaodevlopes` | Conferir se o diagrama de classes do PR #29 bate com o código | 3 diferenças apontadas (construtor, métodos dos repositories, atributos da solicitação) | Aceito; JV corrigiu o diagrama |
| 23/11 | `@joaodevlopes` | Script que instala Java e Maven e sobe a API num computador sem nada instalado, para a demonstração | Script testado num ambiente sem Java | Aceito (fora do repositório) |
| 01/12 | `@joaodevlopes` | Levantar o que falta para a entrega final a partir do enunciado e do repositório | Lista por critério de avaliação e plano de 5 dias | Aceito |
| 01/12 | `@joaodevlopes` | Aplicar State nos estados da carona, Strategy na busca, Observer nos avisos e Adapter no e-mail, cada um num problema real do código, com testes antes | 4 padrões, 117 testes | Corrigido: um teste com expectativa errada sobre o texto do aviso foi ajustado |
| 01/12 | `@joaodevlopes` | Atualizar os diagramas UML para o código e criar os de classes da arquitetura e de sequência | 7 diagramas | Corrigido: o diagrama de estados tinha regras que o código não tem ("falta 1 h ou mais") e foi ajustado ao código |
| 02/12 | `@joaodevlopes` | Implementar a avaliação de participantes (história H9) com TDD | Avaliação e critério de busca por média | Corrigido: participantes buscados pelo id errado (caso 3) |
| 02/12 | `@joaodevlopes` | Medir complexidade, tamanho, duplicação e cobertura antes e depois, e corrigir os code smells do PMD | 12 avisos: 8 corrigidos e 4 justificados | Aceito |
| 02/12 | `@joaodevlopes` | Fazer code review do projeto inteiro | 8 apontamentos (seção abaixo) | Avaliado item a item |
| 02/12 | `@joaodevlopes` | Registrar os Sprints 2 e 3 e escrever as seções do relatório a partir do repositório | Registros e relatório | Em revisão pela equipe |

## Casos em que a IA errou

Detalhados na seção 10.2 do [relatório](../relatorio/relatorio-tecnico.md).

1. **Arquitetura inadequada para a equipe:** Javalin, hexagonal e SQLite funcionavam, mas a equipe não conseguia explicar. Trocado por Spring Boot em camadas (ADRs 004 a 006).
2. **Método com responsabilidades demais:** `AvaliacaoService.avaliar` com 4 textos soltos e complexidade 12. O PMD apontou e o método foi dividido, com o objeto `NovaAvaliacao` (commit `6c676dc`).
3. **Dependência escondida do id do banco:** os participantes eram buscados com `carona.getId()`. 8 dos 11 testes falharam e a correção passou a usar o id recebido.

## Revisão de código feita por IA

A tabela completa, com o que fez sentido, o que foi falso alarme e o que foi implementado, está na seção 10.4 do [relatório](../relatorio/relatorio-tecnico.md). Resumo:

- **Implementado:** trava otimista (`@Version`) contra duas aprovações simultâneas da última vaga; `serialVersionUID` nas exceções.
- **Faz sentido, mas ficou como trabalho futuro:** publicar avisos só depois do commit; busca por parada no banco; consulta agrupada das médias; login.
- **Falso alarme:** Bean Validation nos DTOs (as regras ficam no domínio, RNF4); `Carona` com muitos métodos (raiz do agregado, cada ação com complexidade 1).
