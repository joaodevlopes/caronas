package br.edu.ifmg.caronas.dto;

import br.edu.ifmg.caronas.entity.Solicitacao;

/**
 * JSON devolvido com os dados de um pedido de vaga.
 */
public record SolicitacaoResponse(String id, String caronaId, String passageiroId, String status) {

    public static SolicitacaoResponse de(Solicitacao solicitacao) {
        return new SolicitacaoResponse(
                solicitacao.getId(),
                solicitacao.getCarona().getId(),
                solicitacao.getPassageiroId(),
                solicitacao.getStatus().name());
    }
}
