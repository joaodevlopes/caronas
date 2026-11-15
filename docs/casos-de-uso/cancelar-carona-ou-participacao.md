# Caso de uso: Cancelar carona ou participação

- **Ator principal:** motorista (cancelar carona) ou passageiro (cancelar participação)
- **Pré-condições:** a carona está Aberta ou Lotada.
- **Pós-condições:** a carona está Cancelada, ou a vaga do passageiro foi liberada.

## Fluxo principal: motorista cancela a carona

1. O motorista pede para cancelar a carona.
2. O sistema confere se quem pede é o motorista da carona.
3. O sistema confere se a carona está Aberta ou Lotada.
4. O sistema confere se falta pelo menos 1 hora para a saída.
5. O sistema muda a carona para Cancelada e salva.
6. O sistema gera aviso para todos os passageiros com pedido Pendente ou Aprovado.

## Fluxos alternativos

- 2a. Quem pede não é o motorista: o sistema recusa.
- 3a. A carona está Em andamento, Concluída ou já Cancelada: o sistema recusa e informa o estado atual.
- 4a. Falta menos de 1 hora para a saída: o sistema recusa com "Cancelamento permitido até 1 hora antes da saída."

## Fluxo alternativo: passageiro cancela a participação

- 1b. O passageiro pede para cancelar a própria vaga aprovada.
- 1b.1. O sistema confere se falta pelo menos 30 minutos para a saída. Se faltar menos, recusa.
- 1b.2. O sistema libera a vaga. Se a carona estava Lotada, ela volta para Aberta.
- 1b.3. O sistema marca o pedido do passageiro como cancelado e gera aviso para o motorista.
