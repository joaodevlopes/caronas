# Caso de uso: Avaliar participante

- **Ator principal:** motorista ou passageiro que participou da viagem
- **Pré-condições:** a carona está Concluída.
- **Pós-condições:** a avaliação está salva e entra na média de quem foi avaliado.

## Fluxo principal

1. O participante escolhe quem avaliar, dá uma nota de 1 a 5 e, se quiser, escreve um comentário.
2. O sistema confere se a carona está Concluída.
3. O sistema confere se quem avalia e quem é avaliado participaram da viagem: o motorista e os passageiros com pedido Aprovado.
4. O sistema confere se a nota está entre 1 e 5.
5. O sistema confere se quem avalia ainda não avaliou essa pessoa nessa viagem.
6. O sistema salva a avaliação.

## Fluxos alternativos

- 2a. A carona não está Concluída: o sistema recusa com "Só é possível avaliar depois da viagem."
- 3a. Alguém não participou: o sistema recusa.
- 3b. A pessoa tenta avaliar a si mesma: o sistema recusa.
- 4a. Nota fora de 1 a 5: o sistema recusa e informa o intervalo.
- 5a. Já avaliou essa pessoa nessa viagem: o sistema recusa com "Você já avaliou este participante nesta viagem."
