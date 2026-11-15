package br.edu.ifmg.caronas.dominio;

import java.util.List;
import java.util.Optional;

/**
 * Onde as solicitações de vaga ficam salvas.
 */
public interface SolicitacaoRepository {

    void salvar(Solicitacao solicitacao);

    Optional<Solicitacao> buscarPorId(String id);

    List<Solicitacao> listarPorCarona(String caronaId);
}
