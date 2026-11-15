# ADR 003: SQLite com JDBC para persistência

- **Data:** 2026-11-12
- **Status:** substituída pelo [ADR 006](006-h2-com-jpa.md)

## Contexto

O sistema precisa manter caronas e solicitações depois de reiniciar. São 4 computadores diferentes, o CI roda no GitHub Actions, e a equipe não quer gastar tempo instalando e configurando servidor de banco.

## Decisão

Usar SQLite, que guarda o banco em um único arquivo, acessado por JDBC puro. Cada repositório (`CaronaRepositorySqlite`, `SolicitacaoRepositorySqlite`) implementa a interface do domínio. As tabelas são criadas automaticamente na primeira execução.

## Alternativas consideradas

- **PostgreSQL ou MySQL:** mais próximos de produção, mas exigem servidor instalado em cada máquina e no CI.
- **Guardar em memória:** mais simples, mas os dados somem ao reiniciar, e o enunciado pede persistência.
- **JPA com Hibernate:** menos SQL escrito à mão, mas acrescenta configuração e esconde o que acontece no banco.

## Consequências

- Nada para instalar: o driver vem pelo Maven e o banco é o arquivo `caronas.db`, ignorado pelo Git.
- Os testes de integração usam um arquivo temporário e rodam igual no CI.
- O SQL é escrito à mão, então mudanças de tabela exigem cuidado nos repositórios.
- O SQLite não serve para muitos acessos simultâneos, o que não é problema neste trabalho.
