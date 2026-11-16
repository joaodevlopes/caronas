# Histórias de usuário

Formato: Como **<papel>**, quero **<ação>** para **<objetivo>**.

Prioridade: **Alta** entra na proposta e no Sprint 1 e 2, **Média** no Sprint 2 e 3.

## H1. Publicar carona (Alta)

**Como motorista, quero publicar uma viagem com as vagas que sobram para dividir o trajeto com passageiros.**

Critérios de aceitação:

- Informo origem, destino, paradas intermediárias em ordem, data e hora de saída e número de vagas.
- A carona só é aceita se o horário de saída estiver no futuro.
- A carona precisa ter pelo menos 1 vaga.
- Origem e destino precisam ser diferentes.
- A carona publicada começa no estado Aberta, com todas as vagas livres.

## H2. Buscar carona (Alta)

**Como passageiro, quero buscar caronas pela minha origem e meu destino para encontrar uma viagem que me sirva.**

Critérios de aceitação:

- Só aparecem caronas que passam pela minha origem e, depois, pelo meu destino, na ordem das paradas.
- Só aparecem caronas com vaga livre.
- Caronas lotadas, canceladas, em andamento ou concluídas não aparecem.
- Posso ordenar o resultado por horário de saída ou por menor número de paradas.
- Se nenhuma carona servir, o sistema devolve uma mensagem informando que nenhuma carona foi encontrada.

## H3. Solicitar vaga (Alta)

**Como passageiro, quero pedir uma vaga em uma carona para garantir meu lugar na viagem.**

Critérios de aceitação:

- O pedido fica pendente até o motorista responder.
- Não posso pedir vaga em carona que não está aberta.
- O motorista não pode pedir vaga na própria carona.
- Não posso ter dois pedidos ativos na mesma carona. Se fui recusado, posso pedir de novo.

## H4. Aprovar ou recusar solicitação (Alta)

**Como motorista, quero aprovar ou recusar os pedidos de vaga para escolher quem viaja comigo.**

Critérios de aceitação:

- Só o motorista da carona pode responder aos pedidos dela.
- Aprovar ocupa uma vaga. Ao ocupar a última, a carona passa para Lotada.
- Recusar não ocupa vaga.
- Um pedido já respondido não pode ser respondido de novo.
- Não é possível aprovar quando a carona já está lotada.

## H5. Receber avisos (Média)

**Como passageiro, quero ser avisado quando meu pedido for aprovado ou recusado, ou quando a carona for cancelada, para me organizar.**

Critérios de aceitação:

- Aprovar, recusar e cancelar geram um aviso para cada passageiro afetado.
- O aviso informa a carona e o que aconteceu.
- Os avisos ficam salvos ou impressos no console; não há e-mail real.

## H6. Acompanhar o estado da carona (Alta)

**Como motorista, quero que a carona mude de estado conforme a viagem anda para que cada ação só seja possível no momento certo.**

Critérios de aceitação:

- Os estados são Aberta, Lotada, Em andamento, Concluída e Cancelada.
- Só o motorista inicia e conclui a viagem.
- Carona Em andamento não aceita pedido de vaga nem cancelamento.
- Carona Concluída ou Cancelada não muda mais de estado.

## H7. Cancelar carona (Média)

**Como motorista, quero cancelar uma carona que não vou mais fazer para avisar os passageiros a tempo.**

Critérios de aceitação:

- Só posso cancelar até 1 hora e meia antes do horário de saída.
- Só posso cancelar carona Aberta ou Lotada.
- Todos os passageiros aprovados e pendentes recebem aviso.
- A carona cancelada não aparece mais nas buscas.

## H8. Cancelar participação (Média)

**Como passageiro, quero desistir de uma vaga aprovada para liberar o lugar para outra pessoa.**

Critérios de aceitação:

- Só posso cancelar até 45 minutos antes do horário de saída.
- A vaga volta a ficar livre. Se a carona estava Lotada, volta para Aberta.
- O motorista recebe aviso.

## H9. Avaliar participante (Média)

**Como participante de uma viagem, quero avaliar o motorista ou o passageiro para ajudar outras pessoas a escolher com quem viajar.**

Critérios de aceitação:

- Só é possível avaliar depois que a carona está Concluída.
- Só quem participou avalia: o motorista avalia passageiros aprovados, e os passageiros avaliam o motorista.
- A nota vai de 1 a 5, com comentário opcional.
- Cada pessoa avalia a mesma pessoa só uma vez por viagem.
- A média das notas do motorista pode ser usada para ordenar a busca.

# Requisitos não funcionais

- **RNF1. Persistência:** caronas, pedidos e avaliações continuam salvos depois de reiniciar o sistema.
- **RNF2. Desempenho:** a busca responde em menos de 1 segundo com 1.000 caronas cadastradas.
- **RNF3. Testabilidade:** os pacotes `entity` e `service` têm pelo menos 70% das linhas cobertas por testes, conferido pelo CI em cada PR.
- **RNF4. Manutenibilidade:** as regras de negócio ficam nos pacotes `entity` e `service` e não dependem da API nem de um banco específico. Trocar o banco exige mudar só a configuração em `application.properties`.
- **RNF5. Portabilidade:** o sistema roda em qualquer máquina com JDK 21 e Maven, sem instalar banco de dados.
- **RNF6. Clareza de erros:** toda regra quebrada responde com código HTTP adequado (400, 403 ou 404) e uma mensagem em português.
