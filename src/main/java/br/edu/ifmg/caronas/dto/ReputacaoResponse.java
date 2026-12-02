package br.edu.ifmg.caronas.dto;

import br.edu.ifmg.caronas.service.Reputacao;
import java.util.List;

/**
 * JSON devolvido com a média e as avaliações recebidas por uma pessoa.
 */
public record ReputacaoResponse(String usuarioId, double media, int quantidade, List<AvaliacaoResponse> avaliacoes) {

    public static ReputacaoResponse de(Reputacao reputacao) {
        List<AvaliacaoResponse> lista = reputacao.avaliacoes().stream().map(AvaliacaoResponse::de).toList();
        return new ReputacaoResponse(reputacao.usuarioId(), reputacao.media(), lista.size(), lista);
    }
}
