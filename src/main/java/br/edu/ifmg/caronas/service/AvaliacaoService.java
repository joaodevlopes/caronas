package br.edu.ifmg.caronas.service;

import br.edu.ifmg.caronas.entity.Avaliacao;
import br.edu.ifmg.caronas.entity.Carona;
import br.edu.ifmg.caronas.entity.Solicitacao;
import br.edu.ifmg.caronas.exception.AcessoNegadoException;
import br.edu.ifmg.caronas.exception.NaoEncontradoException;
import br.edu.ifmg.caronas.exception.RegraVioladaException;
import br.edu.ifmg.caronas.repository.AvaliacaoRepository;
import br.edu.ifmg.caronas.repository.CaronaRepository;
import br.edu.ifmg.caronas.repository.SolicitacaoRepository;
import br.edu.ifmg.caronas.service.evento.EventoDaCarona;
import br.edu.ifmg.caronas.service.evento.PublicadorDeEventos;
import br.edu.ifmg.caronas.service.evento.TipoDeEvento;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Avaliação entre participantes depois da viagem (história H9) e a reputação de cada pessoa.
 */
@Service
public class AvaliacaoService {

    private final CaronaRepository caronas;
    private final SolicitacaoRepository solicitacoes;
    private final AvaliacaoRepository avaliacoes;
    private final PublicadorDeEventos eventos;

    public AvaliacaoService(CaronaRepository caronas, SolicitacaoRepository solicitacoes,
            AvaliacaoRepository avaliacoes, PublicadorDeEventos eventos) {
        this.caronas = caronas;
        this.solicitacoes = solicitacoes;
        this.avaliacoes = avaliacoes;
        this.eventos = eventos;
    }

    /**
     * Um participante avalia outro. Participantes são o motorista e os passageiros com pedido aprovado.
     * O motorista avalia passageiros, e os passageiros avaliam o motorista.
     */
    @Transactional
    public Avaliacao avaliar(String caronaId, NovaAvaliacao nova) {
        Carona carona = caronas.findById(caronaId)
                .orElseThrow(() -> new NaoEncontradoException("Carona não encontrada."));
        if (!carona.aceitaAvaliacoes()) {
            throw new RegraVioladaException("Só é possível avaliar depois da viagem.");
        }
        Set<String> participantes = participantesDe(caronaId, carona);
        if (!participantes.contains(nova.avaliadorId())) {
            throw new AcessoNegadoException("Só quem participou da viagem pode avaliar.");
        }
        Avaliacao avaliacao = new Avaliacao(carona, nova.avaliadorId(), nova.avaliadoId(), nova.nota(),
                nova.comentario());
        exigirQuePodeSerAvaliado(carona, participantes, nova);
        if (avaliacoes.existsByCaronaIdAndAvaliadorIdAndAvaliadoId(caronaId, nova.avaliadorId(), nova.avaliadoId())) {
            throw new RegraVioladaException("Você já avaliou este participante nesta viagem.");
        }
        avaliacoes.save(avaliacao);
        eventos.publicar(new EventoDaCarona(TipoDeEvento.AVALIACAO_RECEBIDA, nova.avaliadoId(), caronaId,
                nova.avaliadorId() + " deu nota " + nova.nota() + " para você na carona " + carona.resumo() + "."));
        return avaliacao;
    }

    /**
     * Quem é avaliado precisa ter viajado, e um dos dois (avaliador ou avaliado) precisa ser o motorista.
     */
    private void exigirQuePodeSerAvaliado(Carona carona, Set<String> participantes, NovaAvaliacao nova) {
        if (!participantes.contains(nova.avaliadoId())) {
            throw new RegraVioladaException("Esta pessoa não participou da viagem.");
        }
        if (!carona.ehMotorista(nova.avaliadorId()) && !carona.ehMotorista(nova.avaliadoId())) {
            throw new RegraVioladaException("Passageiros avaliam só o motorista.");
        }
    }

    /**
     * Média e avaliações recebidas por uma pessoa. Média com uma casa decimal.
     */
    @Transactional(readOnly = true)
    public Reputacao reputacao(String usuarioId) {
        List<Avaliacao> recebidas = avaliacoes.findByAvaliadoId(usuarioId);
        double media = recebidas.stream().mapToInt(Avaliacao::getNota).average().orElse(0);
        return new Reputacao(usuarioId, Math.round(media * 10) / 10.0, recebidas);
    }

    private Set<String> participantesDe(String caronaId, Carona carona) {
        Set<String> participantes = solicitacoes.findByCaronaId(caronaId).stream()
                .filter(Solicitacao::aprovada)
                .map(Solicitacao::getPassageiroId)
                .collect(Collectors.toSet());
        participantes.add(carona.getMotoristaId());
        return participantes;
    }
}
