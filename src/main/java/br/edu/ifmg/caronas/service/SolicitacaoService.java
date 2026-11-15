package br.edu.ifmg.caronas.service;

import br.edu.ifmg.caronas.entity.Carona;
import br.edu.ifmg.caronas.entity.EstadoCarona;
import br.edu.ifmg.caronas.entity.Solicitacao;
import br.edu.ifmg.caronas.exception.AcessoNegadoException;
import br.edu.ifmg.caronas.exception.NaoEncontradoException;
import br.edu.ifmg.caronas.exception.RegraVioladaException;
import br.edu.ifmg.caronas.repository.CaronaRepository;
import br.edu.ifmg.caronas.repository.SolicitacaoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ações de pedido de vaga: o passageiro pede, e o motorista aprova ou recusa.
 */
@Service
public class SolicitacaoService {

    private final CaronaRepository caronas;
    private final SolicitacaoRepository solicitacoes;

    public SolicitacaoService(CaronaRepository caronas, SolicitacaoRepository solicitacoes) {
        this.caronas = caronas;
        this.solicitacoes = solicitacoes;
    }

    /**
     * Passageiro pede uma vaga. O pedido fica pendente até o motorista responder.
     */
    @Transactional
    public Solicitacao solicitarVaga(String caronaId, String passageiroId) {
        Carona carona = caronas.findById(caronaId)
                .orElseThrow(() -> new NaoEncontradoException("Carona não encontrada."));

        if (carona.ehMotorista(passageiroId)) {
            throw new RegraVioladaException("O motorista não pode pedir vaga na própria carona.");
        }
        if (carona.getEstado() != EstadoCarona.ABERTA) {
            throw new RegraVioladaException("A carona está " + carona.getEstado().getDescricao() + ".");
        }
        boolean jaPediu = solicitacoes.findByCaronaId(caronaId).stream()
                .anyMatch(pedido -> pedido.ehDoPassageiro(passageiroId) && pedido.ativa());
        if (jaPediu) {
            throw new RegraVioladaException("Você já pediu vaga nesta carona.");
        }

        Solicitacao solicitacao = new Solicitacao(carona, passageiroId);
        solicitacoes.save(solicitacao);
        return solicitacao;
    }

    /**
     * Motorista aprova o pedido. Aprovar ocupa uma vaga da carona.
     *
     * <p>{@code @Transactional}: a carona e o pedido são salvos juntos. Se um falhar, nenhum dos dois muda.
     */
    @Transactional
    public Solicitacao aprovar(String solicitacaoId, String motoristaId) {
        Solicitacao solicitacao = buscarDoMotorista(solicitacaoId, motoristaId);
        Carona carona = solicitacao.getCarona();

        carona.ocuparVaga();
        solicitacao.aprovar();

        caronas.save(carona);
        solicitacoes.save(solicitacao);
        return solicitacao;
    }

    /**
     * Motorista recusa o pedido. Recusar não mexe nas vagas.
     */
    @Transactional
    public Solicitacao recusar(String solicitacaoId, String motoristaId) {
        Solicitacao solicitacao = buscarDoMotorista(solicitacaoId, motoristaId);

        solicitacao.recusar();

        solicitacoes.save(solicitacao);
        return solicitacao;
    }

    @Transactional(readOnly = true)
    public List<Solicitacao> listarPorCarona(String caronaId) {
        return solicitacoes.findByCaronaId(caronaId);
    }

    private Solicitacao buscarDoMotorista(String solicitacaoId, String motoristaId) {
        Solicitacao solicitacao = solicitacoes.findById(solicitacaoId)
                .orElseThrow(() -> new NaoEncontradoException("Solicitação não encontrada."));
        if (!solicitacao.getCarona().ehMotorista(motoristaId)) {
            throw new AcessoNegadoException("Só o motorista da carona pode responder ao pedido.");
        }
        return solicitacao;
    }
}
