# ADR 005: Arquitetura em camadas no estilo MVC

- **Data:** 2026-11-15
- **Status:** aceita. Substitui o [ADR 002](002-arquitetura-hexagonal.md).

## Contexto

O ADR 002 adotou a arquitetura hexagonal. Com a troca para Spring Boot (ADR 004), a equipe prefere a organização em camadas que já conhece e consegue explicar. O sistema não tem tela: a resposta da API em JSON faz o papel da View.

## Decisão

Organizar o código em camadas, cada uma em um pacote:

- `controller`: recebe a requisição HTTP e devolve a resposta. Não tem regra de negócio.
- `dto`: formato do JSON de entrada e de saída. A entidade não aparece direto na API.
- `service`: ações do sistema, como pedir e aprovar vaga. Busca nos repositories, chama as regras e salva.
- `entity`: classes salvas no banco, com as regras delas, como `Carona.ocuparVaga()`.
- `repository`: interfaces do Spring Data JPA para salvar e buscar.
- `exception`: exceções de regra e o tratamento que as transforma em resposta HTTP.

A dependência segue uma direção: controller usa service, service usa entity e repository.

## Alternativas consideradas

- **Manter a hexagonal:** separa ainda mais regra e tecnologia, mas a equipe não consegue explicar com segurança.
- **Colocar as regras nos services e deixar as entidades só com dados:** é comum, mas gera o modelo anêmico. As regras ficariam espalhadas e as entidades sem comportamento.

## Consequências

- Estrutura conhecida por toda a equipe e fácil de explicar.
- As regras de cada objeto ficam na entidade, e os services só coordenam. Isso mantém a orientação a objetos e facilita os testes unitários.
- As entidades dependem de anotações do JPA. Trocar a forma de persistência exigiria mexer nelas, ao contrário do que a hexagonal permitia.
- Os services dependem das interfaces de repository, então os testes usam mocks e não precisam de banco.
