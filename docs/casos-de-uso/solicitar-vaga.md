# Caso de uso: Solicitar vaga

- **Ator principal:** passageiro
- **Pré-condições:** a carona existe.
- **Pós-condições:** existe um pedido de vaga Pendente do passageiro nessa carona.

## Fluxo principal

1. O passageiro escolhe uma carona e pede uma vaga.
2. O sistema confere se o passageiro não é o motorista da carona.
3. O sistema confere se a carona está Aberta.
4. O sistema confere se o passageiro não tem outro pedido ativo (Pendente ou Aprovado) nessa carona.
5. O sistema cria o pedido como Pendente, salva e devolve os dados dele.

## Fluxos alternativos

- 1a. A carona não existe: o sistema responde "Carona não encontrada."
- 2a. O passageiro é o motorista: o sistema recusa com "O motorista não pode pedir vaga na própria carona."
- 3a. A carona está Lotada, Em andamento, Concluída ou Cancelada: o sistema recusa informando o status atual da carona EX: "A carona está lotada."
- 4a. Já existe pedido ativo: o sistema recusa com "Você já pediu vaga nesta carona."
- 4b. O pedido anterior foi recusado: o sistema permite um novo pedido.
