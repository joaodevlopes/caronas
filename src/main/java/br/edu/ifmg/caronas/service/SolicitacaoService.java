package br.edu.ifmg.caronas.service;

import br.edu.ifmg.caronas.entity.Carona;
import br.edu.ifmg.caronas.entity.Solicitacao;
import br.edu.ifmg.caronas.exception.AcessoNegadoException;
import br.edu.ifmg.caronas.exception.NaoEncontradoException;
import br.edu.ifmg.caronas.exception.RegraVioladaException;
import br.edu.ifmg.caronas.repository.CaronaRepository;
import br.edu.ifmg.caronas.repository.SolicitacaoRepository;
import br.edu.ifmg.caronas.service.evento.EventoDaCarona;
import br.edu.ifmg.caronas.service.evento.PublicadorDeEventos;
import br.edu.ifmg.caronas.service.evento.TipoDeEvento;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ações de pedido de vaga: o passageiro pede ou desiste, e o motorista aprova ou recusa.
 *
 * <p>Depois de cada ação, publica um evento. Quem avisa as pessoas são os ouvintes (padrão Observer),
 * e este service não sabe se o aviso vai por e-mail, pela caixa de avisos ou pelos dois.
 */
@Service
public class SolicitacaoService {

    private final CaronaRepository caronas;
    private final SolicitacaoRepository solicitacoes;
    private final PublicadorDeEventos eventos;

    public SolicitacaoService(CaronaRepository caronas, SolicitacaoRepository solicitacoes,
            PublicadorDeEventos eventos) {
        this.caronas = caronas;
        this.solicitacoes = solicitacoes;
        this.eventos = eventos;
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
        if (!carona.aceitaPedidos()) {
            throw new RegraVioladaException("A carona está " + carona.getEstado().getDescricao() + ".");
        }
        boolean jaPediu = solicitacoes.findByCaronaId(caronaId).stream()
                .anyMatch(pedido -> pedido.ehDoPassageiro(passageiroId) && pedido.ativa());
        if (jaPediu) {
            throw new RegraVioladaException("Você já pediu vaga nesta carona.");
        }
        Solicitacao solicitacao = new Solicitacao(carona, passageiroId);
        solicitacoes.save(solicitacao);
        avisar(TipoDeEvento.PEDIDO_RECEBIDO, carona.getMotoristaId(), carona,
                passageiroId + " pediu vaga na sua carona " + carona.resumo() + ".");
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
        avisar(TipoDeEvento.PEDIDO_APROVADO, solicitacao.getPassageiroId(), carona,
                "Seu pedido de vaga na carona " + carona.resumo() + " foi aprovado.");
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
        Carona carona = solicitacao.getCarona();
        avisar(TipoDeEvento.PEDIDO_RECUSADO, solicitacao.getPassageiroId(), carona,
                "Seu pedido de vaga na carona " + carona.resumo() + " foi recusado.");
        return solicitacao;
    }

    /**
     * Passageiro desiste do pedido. Se já estava aprovado, a vaga volta para a carona.
     * Depois que a viagem começa, não dá para desistir de um pedido aprovado.
     */
    @Transactional
    public Solicitacao cancelar(String solicitacaoId, String passageiroId) {
        Solicitacao solicitacao = solicitacoes.findById(solicitacaoId)
                .orElseThrow(() -> new NaoEncontradoException("Solicitação não encontrada."));
        if (!solicitacao.ehDoPassageiro(passageiroId)) {
            throw new AcessoNegadoException("Só o passageiro que fez o pedido pode cancelar.");
        }
        Carona carona = solicitacao.getCarona();
        if (solicitacao.aprovada()) {
            carona.liberarVaga();
            caronas.save(carona);
        }
        solicitacao.cancelar();
        solicitacoes.save(solicitacao);
        avisar(TipoDeEvento.PEDIDO_CANCELADO, carona.getMotoristaId(), carona,
                passageiroId + " desistiu da vaga na sua carona " + carona.resumo() + ".");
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

    private void avisar(TipoDeEvento tipo, String destinatarioId, Carona carona, String mensagem) {
        eventos.publicar(new EventoDaCarona(tipo, destinatarioId, carona.getId(), mensagem));
    }
}
