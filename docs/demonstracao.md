# Roteiro de demonstração

Mostra o fluxo principal funcionando pela API: publicar carona, pedir vaga e aprovar.

## Pelo navegador: Swagger

Suba o sistema com `mvn spring-boot:run` e abra `http://localhost:7070/swagger-ui.html`. Cada rota tem uma descrição em português e um exemplo de JSON pronto.

1. Clique na rota, por exemplo **POST /caronas**.
2. Clique em **Try it out** e depois em **Execute**.
3. A resposta aparece logo abaixo, com o código HTTP.

Para seguir o fluxo, copie o `id` da carona criada e use nas rotas de pedido de vaga. No Codespaces, abra a aba **Ports**, clique no endereço da porta 7070 e acrescente `/swagger-ui.html`.

## Sem instalar nada: GitHub Codespaces

Serve para computador sem permissão de instalação, como o da faculdade. Só precisa de navegador e da conta do GitHub com acesso ao repositório.

1. Abra https://github.com/joaodevlopes/caronas
2. Clique em **Code**, aba **Codespaces**, e em **Create codespace on main**.
3. Espere abrir o editor no navegador. Na primeira vez leva alguns minutos, porque ele instala Java e Maven sozinho.
4. No terminal da parte de baixo, rode:

```bash
bash scripts/demonstracao.sh
```

Quando terminar, feche a aba. O codespace desliga sozinho depois de um tempo parado.

## Jeito rápido no Windows: script guiado

Na pasta do projeto:

```bash
powershell -ExecutionPolicy Bypass -File scripts\demonstracao.ps1
```

O script sobe o sistema, faz as requisições abaixo e explica cada passo em português. Entre um passo e outro, ele espera um Enter. No fim, desliga o sistema.

## Jeito manual

## 1. Subir o sistema

```bash
mvn spring-boot:run
```

A API sobe em `http://localhost:7070`. O banco H2 fica na pasta `dados`, dentro do projeto.

## 2. Fazer as requisições

Os comandos usam `curl`. No PowerShell do Windows, escreva `curl.exe` no lugar de `curl`.

**Ana publica uma carona com 1 vaga:**

```bash
curl -X POST http://localhost:7070/caronas -H "Content-Type: application/json" -d "{\"motoristaId\":\"ana\",\"paradas\":[\"Ribeirao das Neves\",\"Venda Nova\",\"Centro\"],\"saida\":\"2026-11-20T07:00\",\"vagas\":1}"
```

Guarde o `id` da resposta. Nos próximos comandos, troque `ID_DA_CARONA` por ele.

**Bruno pede vaga:**

```bash
curl -X POST http://localhost:7070/caronas/ID_DA_CARONA/solicitacoes -H "Content-Type: application/json" -d "{\"passageiroId\":\"bruno\"}"
```

Guarde o `id` da solicitação e troque `ID_DA_SOLICITACAO` por ele.

**Ana aprova:**

```bash
curl -X POST http://localhost:7070/solicitacoes/ID_DA_SOLICITACAO/aprovar -H "Content-Type: application/json" -d "{\"motoristaId\":\"ana\"}"
```

**Conferir a carona:** agora ela está `LOTADA`, com 0 vagas livres.

```bash
curl http://localhost:7070/caronas/ID_DA_CARONA
```

## 3. Mostrar as regras recusando

| Tentativa | Resposta |
|---|---|
| Ana pede vaga na própria carona | 400, "O motorista não pode pedir vaga na própria carona." |
| Carla tenta aprovar o pedido do Bruno | 403, "Só o motorista da carona pode responder ao pedido." |
| Alguém pede vaga na carona lotada | 400, "A carona está lotada." |
| Busca por carona que não existe | 404, "Carona não encontrada." |

## 4. Mostrar que os dados ficam salvos

Pare o sistema com `Ctrl+C`, suba de novo e repita o `GET` da carona. Ela continua lá, porque o H2 grava em arquivo.

## 5. Mostrar os testes

```bash
mvn verify
```

Mostre o total de testes passando e abra `target/site/jacoco/index.html` para a cobertura. No histórico do Git, os commits `test:` aparecem antes dos `feat:` de cada parte.

## Rotas da API

| Método | Rota | O que faz |
|---|---|---|
| GET | `/saude` | Confere se o sistema está no ar |
| POST | `/caronas` | Publica uma carona |
| GET | `/caronas` | Lista as caronas |
| GET | `/caronas/{id}` | Mostra uma carona |
| POST | `/caronas/{id}/solicitacoes` | Passageiro pede vaga |
| GET | `/caronas/{id}/solicitacoes` | Lista os pedidos de vaga da carona |
| POST | `/solicitacoes/{id}/aprovar` | Motorista aprova o pedido |
| POST | `/solicitacoes/{id}/recusar` | Motorista recusa o pedido |
