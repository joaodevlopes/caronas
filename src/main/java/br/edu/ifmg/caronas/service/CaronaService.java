package br.edu.ifmg.caronas.service;

import br.edu.ifmg.caronas.entity.Carona;
import br.edu.ifmg.caronas.entity.Solicitacao;
import br.edu.ifmg.caronas.exception.NaoEncontradoException;
import br.edu.ifmg.caronas.exception.RegraVioladaException;
import br.edu.ifmg.caronas.repository.CaronaRepository;
import br.edu.ifmg.caronas.repository.SolicitacaoRepository;
import br.edu.ifmg.caronas.service.evento.EventoDaCarona;
import br.edu.ifmg.caronas.service.evento.PublicadorDeEventos;
import br.edu.ifmg.caronas.service.evento.TipoDeEvento;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ações do motorista sobre a carona: publicar, cancelar, iniciar e concluir. Também consulta caronas.
 *
 * <p>As regras de cada estado (o que pode ser feito quando) ficam na própria carona, com o padrão State.
 * Aqui ficam as regras que precisam de mais de um objeto ou do relógio.
 */
@Service
public class CaronaService {

    private final CaronaRepository caronas;
    private final SolicitacaoRepository solicitacoes;
    private final PublicadorDeEventos eventos;
    private final Clock relogio;

    public CaronaService(CaronaRepository caronas, SolicitacaoRepository solicitacoes,
            PublicadorDeEventos eventos, Clock relogio) {
        this.caronas = caronas;
        this.solicitacoes = solicitacoes;
        this.eventos = eventos;
        this.relogio = relogio;
    }

    /**
     * Publica uma carona nova. O horário de saída precisa estar no futuro.
     * As outras regras (rota, vagas, motorista) são conferidas pela própria carona ao ser criada.
     */
    @Transactional
    public Carona publicar(String motoristaId, List<String> paradas, LocalDateTime saida, int vagas) {
        if (saida != null && !saida.isAfter(LocalDateTime.now(relogio))) {
            throw new RegraVioladaException("O horário de saída precisa ser no futuro.");
        }
        Carona carona = new Carona(motoristaId, paradas, saida, vagas);
        caronas.save(carona);
        return carona;
    }

    @Transactional(readOnly = true)
    public Carona buscarPorId(String id) {
        return caronas.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Carona não encontrada."));
    }

    @Transactional(readOnly = true)
    public List<Carona> listarTodas() {
        return caronas.findAll();
    }

    /**
     * Motorista cancela a carona. Os pedidos pendentes e aprovados são cancelados e cada passageiro é avisado.
     *
     * <p>{@code @Transactional}: a carona e os pedidos mudam juntos. Se algo falhar, nada muda.
     */
    @Transactional
    public Carona cancelar(String caronaId, String motoristaId) {
        Carona carona = buscarPorId(caronaId);
        carona.cancelar(motoristaId);
        caronas.save(carona);
        for (Solicitacao pedido : solicitacoes.findByCaronaId(caronaId)) {
            if (pedido.ativa()) {
                pedido.cancelar();
                solicitacoes.save(pedido);
                eventos.publicar(new EventoDaCarona(TipoDeEvento.CARONA_CANCELADA, pedido.getPassageiroId(),
                        caronaId, "O motorista cancelou a carona " + carona.resumo() + "."));
            }
        }
        return carona;
    }

    /**
     * Motorista começa a viagem. A carona fica EM_ANDAMENTO.
     */
    @Transactional
    public Carona iniciar(String caronaId, String motoristaId) {
        Carona carona = buscarPorId(caronaId);
        carona.iniciar(motoristaId);
        caronas.save(carona);
        return carona;
    }

    /**
     * Motorista termina a viagem. A carona fica CONCLUIDA.
     */
    @Transactional
    public Carona concluir(String caronaId, String motoristaId) {
        Carona carona = buscarPorId(caronaId);
        carona.concluir(motoristaId);
        caronas.save(carona);
        return carona;
    }
}
