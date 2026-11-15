# Caso de uso: Publicar carona

- **Ator principal:** motorista
- **Pré-condições:** o motorista está identificado pelo `usuarioId`.
- **Pós-condições:** a carona está salva, no estado Aberta, com todas as vagas livres.

## Fluxo principal

1. O motorista informa origem, paradas intermediárias em ordem, destino, data e hora de saída e número de vagas.
2. O sistema confere se a rota tem pelo menos origem e destino, sem parada em branco.
3. O sistema confere se o horário de saída está no futuro.
4. O sistema confere se há pelo menos 1 vaga.
5. O sistema confere se a origem é diferente do destino.
6. O sistema pede as paradas da rota à API de mapas simulada e completa a rota.
7. O sistema salva a carona no estado Aberta e devolve os dados dela, com o identificador.

## Fluxos alternativos

- 2a. A rota tem menos de 2 pontos ou parada em branco: o sistema recusa com a mensagem "A rota precisa de pelo menos origem e destino."
- 3a. O horário está no passado ou em formato inválido: o sistema recusa e informa o formato esperado.
- 4a. O número de vagas é 0 ou negativo: o sistema recusa com a mensagem "A carona precisa ter pelo menos 1 vaga."
- 5a. Origem igual ao destino: o sistema recusa e pede pontos diferentes.
- 6a. A API de mapas não responde: o sistema usa só as paradas informadas pelo motorista.
