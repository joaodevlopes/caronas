package br.edu.ifmg.caronas.dto;

import br.edu.ifmg.caronas.entity.Avaliacao;

/**
 * JSON devolvido com uma avaliação.
 */
public record AvaliacaoResponse(String id, String caronaId, String avaliadorId, String avaliadoId, int nota,
        String comentario) {

    public static AvaliacaoResponse de(Avaliacao avaliacao) {
        return new AvaliacaoResponse(avaliacao.getId(), avaliacao.getCarona().getId(), avaliacao.getAvaliadorId(),
                avaliacao.getAvaliadoId(), avaliacao.getNota(), avaliacao.getComentario());
    }
}
