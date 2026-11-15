# Caso de uso: Aprovar ou recusar solicitação

- **Ator principal:** motorista
- **Pré-condições:** existe um pedido de vaga Pendente em uma carona do motorista.
- **Pós-condições:** o pedido está Aprovado ou Recusado. Se aprovado, uma vaga foi ocupada.

## Fluxo principal

1. O motorista escolhe um pedido pendente e decide aprovar.
2. O sistema confere se quem responde é o motorista da carona.
3. O sistema confere se o pedido ainda está Pendente.
4. O sistema ocupa uma vaga da carona. Se era a última, a carona passa para Lotada.
5. O sistema marca o pedido como Aprovado e salva a carona e o pedido.
6. O sistema gera um aviso para o passageiro.

## Fluxos alternativos

- 1a. O motorista decide recusar: o sistema marca o pedido como Recusado, não ocupa vaga, salva e gera aviso para o passageiro.
- 1b. O pedido não existe: o sistema responde "Solicitação não encontrada."
- 2a. Quem responde não é o motorista da carona: o sistema recusa com "Só o motorista da carona pode responder ao pedido."
- 3a. O pedido já foi respondido: o sistema recusa com "Esta solicitação já foi respondida."
- 4a. A carona já está Lotada ou não está Aberta: o sistema recusa a aprovação e o pedido continua Pendente.
