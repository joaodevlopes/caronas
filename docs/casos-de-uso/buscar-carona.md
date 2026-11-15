# Caso de uso: Buscar carona

- **Ator principal:** passageiro
- **Pré-condições:** nenhuma. 
- **Pós-condições:** o passageiro recebe a lista de caronas que servem, na ordem escolhida. Nada é alterado.

## Fluxo principal

1. O passageiro informa sua origem, seu destino e, se quiser, o critério de ordenação.
2. O sistema seleciona as caronas no estado Aberta.
3. O sistema mantém só as caronas cuja rota passa pela origem do passageiro e, depois, pelo destino dele.
4. O sistema mantém só as caronas com vaga livre.
5. O sistema ordena o resultado pelo critério escolhido: horário de saída (padrão), menor número de paradas ou reputação do motorista.
6. O sistema devolve a lista.

## Fluxos alternativos

- 1a. Origem ou destino não informados: o sistema recusa e pede os dois pontos.
- 1b. Critério de ordenação desconhecido: o sistema usa horário de saída.
- 3a. Nenhuma carona passa pelos dois pontos na ordem certa: O sistema devolve a mensagem "Nenhuma carona encontrada" e a lista vazia.
