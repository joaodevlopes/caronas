package br.edu.ifmg.caronas.aplicacao;

import br.edu.ifmg.caronas.dominio.Carona;
import br.edu.ifmg.caronas.dominio.CaronaRepository;
import br.edu.ifmg.caronas.dominio.Solicitacao;
import br.edu.ifmg.caronas.dominio.SolicitacaoRepository;

/**
 * Motorista aprova ou recusa um pedido de vaga. Aprovar ocupa uma vaga da carona.
 */
public class ResponderSolicitacao {

    private final CaronaRepository caronas;
    private final SolicitacaoRepository solicitacoes;

    public ResponderSolicitacao(CaronaRepository caronas, SolicitacaoRepository solicitacoes) {
        this.caronas = caronas;
        this.solicitacoes = solicitacoes;
    }

    public Solicitacao aprovar(String solicitacaoId, String motoristaId) {
        Solicitacao solicitacao = buscarSolicitacao(solicitacaoId);
        Carona carona = buscarCaronaDoMotorista(solicitacao, motoristaId);

        carona.ocuparVaga();
        solicitacao.aprovar();

        caronas.salvar(carona);
        solicitacoes.salvar(solicitacao);
        return solicitacao;
    }

    public Solicitacao recusar(String solicitacaoId, String motoristaId) {
        Solicitacao solicitacao = buscarSolicitacao(solicitacaoId);
        buscarCaronaDoMotorista(solicitacao, motoristaId);

        solicitacao.recusar();

        solicitacoes.salvar(solicitacao);
        return solicitacao;
    }

    private Solicitacao buscarSolicitacao(String solicitacaoId) {
        return solicitacoes.buscarPorId(solicitacaoId)
                .orElseThrow(() -> new NaoEncontradoException("Solicitação não encontrada."));
    }

    private Carona buscarCaronaDoMotorista(Solicitacao solicitacao, String motoristaId) {
        Carona carona = caronas.buscarPorId(solicitacao.caronaId())
                .orElseThrow(() -> new NaoEncontradoException("Carona não encontrada."));
        if (!carona.ehMotorista(motoristaId)) {
            throw new AcessoNegadoException("Só o motorista da carona pode responder ao pedido.");
        }
        return carona;
    }
}
