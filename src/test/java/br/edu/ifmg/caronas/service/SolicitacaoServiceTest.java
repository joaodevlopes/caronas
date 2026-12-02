package br.edu.ifmg.caronas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifmg.caronas.entity.Carona;
import br.edu.ifmg.caronas.entity.EstadoCarona;
import br.edu.ifmg.caronas.entity.Solicitacao;
import br.edu.ifmg.caronas.entity.StatusSolicitacao;
import br.edu.ifmg.caronas.exception.AcessoNegadoException;
import br.edu.ifmg.caronas.exception.NaoEncontradoException;
import br.edu.ifmg.caronas.exception.RegraVioladaException;
import br.edu.ifmg.caronas.repository.CaronaRepository;
import br.edu.ifmg.caronas.repository.SolicitacaoRepository;
import br.edu.ifmg.caronas.service.evento.EventoDaCarona;
import br.edu.ifmg.caronas.service.evento.PublicadorDeEventos;
import br.edu.ifmg.caronas.service.evento.TipoDeEvento;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Testa as regras de pedir, aprovar, recusar e desistir de vaga. Os repositórios e o publicador de eventos
 * são mocks: nenhum banco é usado e nenhum aviso é enviado.
 */
@ExtendWith(MockitoExtension.class)
class SolicitacaoServiceTest {

    @Mock
    private CaronaRepository caronas;

    @Mock
    private SolicitacaoRepository solicitacoes;

    @Mock
    private PublicadorDeEventos eventos;

    private SolicitacaoService service;
    private Carona caronaDaAna;

    @BeforeEach
    void preparar() {
        service = new SolicitacaoService(caronas, solicitacoes, eventos);
        caronaDaAna = new Carona("ana", List.of("Neves", "Centro"), LocalDateTime.of(2030, 1, 10, 7, 0), 1);
    }

    // ---------- pedir vaga ----------

    @Test
    void pedirVagaCriaSolicitacaoPendenteESalva() {
        when(caronas.findById("c1")).thenReturn(Optional.of(caronaDaAna));
        when(solicitacoes.findByCaronaId("c1")).thenReturn(List.of());

        Solicitacao solicitacao = service.solicitarVaga("c1", "bruno");

        assertEquals(StatusSolicitacao.PENDENTE, solicitacao.getStatus());
        assertEquals("bruno", solicitacao.getPassageiroId());
        verify(solicitacoes).save(solicitacao);
    }

    @Test
    void naoAchaCaronaInexistente() {
        when(caronas.findById("c9")).thenReturn(Optional.empty());

        assertThrows(NaoEncontradoException.class, () -> service.solicitarVaga("c9", "bruno"));
    }

    @Test
    void motoristaNaoPodePedirVagaNaPropriaCarona() {
        when(caronas.findById("c1")).thenReturn(Optional.of(caronaDaAna));

        assertThrows(RegraVioladaException.class, () -> service.solicitarVaga("c1", "ana"));
        verify(solicitacoes, never()).save(any());
    }

    @Test
    void naoPermitePedirVagaEmCaronaLotada() {
        caronaDaAna.ocuparVaga();
        when(caronas.findById("c1")).thenReturn(Optional.of(caronaDaAna));

        RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                () -> service.solicitarVaga("c1", "bruno"));
        assertEquals("A carona está lotada.", erro.getMessage());
    }

    @Test
    void naoPermitePedirDuasVezesNaMesmaCarona() {
        when(caronas.findById("c1")).thenReturn(Optional.of(caronaDaAna));
        when(solicitacoes.findByCaronaId("c1")).thenReturn(List.of(new Solicitacao(caronaDaAna, "bruno")));

        assertThrows(RegraVioladaException.class, () -> service.solicitarVaga("c1", "bruno"));
    }

    @Test
    void permitePedirDeNovoDepoisDeRecusado() {
        Solicitacao recusada = new Solicitacao(caronaDaAna, "bruno");
        recusada.recusar();
        when(caronas.findById("c1")).thenReturn(Optional.of(caronaDaAna));
        when(solicitacoes.findByCaronaId("c1")).thenReturn(List.of(recusada));

        Solicitacao nova = service.solicitarVaga("c1", "bruno");

        assertEquals(StatusSolicitacao.PENDENTE, nova.getStatus());
    }

    // ---------- aprovar e recusar ----------

    @Test
    void aprovarOcupaVagaESalvaAsDuasPartes() {
        Solicitacao pedido = new Solicitacao(caronaDaAna, "bruno");
        when(solicitacoes.findById("s1")).thenReturn(Optional.of(pedido));

        service.aprovar("s1", "ana");

        assertEquals(StatusSolicitacao.APROVADA, pedido.getStatus());
        assertEquals(0, caronaDaAna.vagasLivres());
        assertEquals(EstadoCarona.LOTADA, caronaDaAna.getEstado());
        verify(caronas).save(caronaDaAna);
        verify(solicitacoes).save(pedido);
    }

    @Test
    void recusarNaoOcupaVaga() {
        Solicitacao pedido = new Solicitacao(caronaDaAna, "bruno");
        when(solicitacoes.findById("s1")).thenReturn(Optional.of(pedido));

        service.recusar("s1", "ana");

        assertEquals(StatusSolicitacao.RECUSADA, pedido.getStatus());
        assertEquals(1, caronaDaAna.vagasLivres());
        verify(solicitacoes).save(pedido);
    }

    @Test
    void soOMotoristaDaCaronaPodeResponder() {
        when(solicitacoes.findById("s1")).thenReturn(Optional.of(new Solicitacao(caronaDaAna, "bruno")));

        assertThrows(AcessoNegadoException.class, () -> service.aprovar("s1", "carla"));
        verify(caronas, never()).save(any());
    }

    @Test
    void naoAprovaSeACaronaJaLotou() {
        Solicitacao pedido = new Solicitacao(caronaDaAna, "bruno");
        caronaDaAna.ocuparVaga();
        when(solicitacoes.findById("s1")).thenReturn(Optional.of(pedido));

        assertThrows(RegraVioladaException.class, () -> service.aprovar("s1", "ana"));
        assertEquals(StatusSolicitacao.PENDENTE, pedido.getStatus());
    }

    @Test
    void naoAchaSolicitacaoInexistente() {
        when(solicitacoes.findById("s9")).thenReturn(Optional.empty());

        assertThrows(NaoEncontradoException.class, () -> service.aprovar("s9", "ana"));
    }

    // ---------- avisos (Observer) ----------

    @Test
    void aprovarAvisaOPassageiro() {
        when(solicitacoes.findById("s1")).thenReturn(Optional.of(new Solicitacao(caronaDaAna, "bruno")));

        service.aprovar("s1", "ana");

        ArgumentCaptor<EventoDaCarona> aviso = ArgumentCaptor.forClass(EventoDaCarona.class);
        verify(eventos).publicar(aviso.capture());
        assertEquals(TipoDeEvento.PEDIDO_APROVADO, aviso.getValue().tipo());
        assertEquals("bruno", aviso.getValue().destinatarioId());
    }

    @Test
    void pedirVagaAvisaOMotorista() {
        when(caronas.findById("c1")).thenReturn(Optional.of(caronaDaAna));
        when(solicitacoes.findByCaronaId("c1")).thenReturn(List.of());

        service.solicitarVaga("c1", "bruno");

        ArgumentCaptor<EventoDaCarona> aviso = ArgumentCaptor.forClass(EventoDaCarona.class);
        verify(eventos).publicar(aviso.capture());
        assertEquals(TipoDeEvento.PEDIDO_RECEBIDO, aviso.getValue().tipo());
        assertEquals("ana", aviso.getValue().destinatarioId());
    }

    // ---------- passageiro desiste ----------

    @Test
    void desistirDePedidoAprovadoDevolveAVagaEReabreACarona() {
        Solicitacao pedido = new Solicitacao(caronaDaAna, "bruno");
        caronaDaAna.ocuparVaga();
        pedido.aprovar();
        when(solicitacoes.findById("s1")).thenReturn(Optional.of(pedido));

        service.cancelar("s1", "bruno");

        assertEquals(StatusSolicitacao.CANCELADA, pedido.getStatus());
        assertEquals(1, caronaDaAna.vagasLivres());
        assertEquals(EstadoCarona.ABERTA, caronaDaAna.getEstado());
        verify(caronas).save(caronaDaAna);
        verify(solicitacoes).save(pedido);
    }

    @Test
    void desistirDePedidoPendenteNaoMexeNasVagas() {
        Solicitacao pedido = new Solicitacao(caronaDaAna, "bruno");
        when(solicitacoes.findById("s1")).thenReturn(Optional.of(pedido));

        service.cancelar("s1", "bruno");

        assertEquals(StatusSolicitacao.CANCELADA, pedido.getStatus());
        assertEquals(1, caronaDaAna.vagasLivres());
        verify(caronas, never()).save(any());
    }

    @Test
    void soQuemPediuPodeDesistir() {
        when(solicitacoes.findById("s1")).thenReturn(Optional.of(new Solicitacao(caronaDaAna, "bruno")));

        assertThrows(AcessoNegadoException.class, () -> service.cancelar("s1", "carla"));
    }

    @Test
    void naoDesisteDepoisQueAViagemComecou() {
        Solicitacao pedido = new Solicitacao(caronaDaAna, "bruno");
        caronaDaAna.ocuparVaga();
        pedido.aprovar();
        caronaDaAna.iniciar("ana");
        when(solicitacoes.findById("s1")).thenReturn(Optional.of(pedido));

        assertThrows(RegraVioladaException.class, () -> service.cancelar("s1", "bruno"));
        assertEquals(StatusSolicitacao.APROVADA, pedido.getStatus());
    }

    @Test
    void naoPedeVagaEmCaronaCancelada() {
        caronaDaAna.cancelar("ana");
        when(caronas.findById("c1")).thenReturn(Optional.of(caronaDaAna));

        RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                () -> service.solicitarVaga("c1", "bruno"));
        assertEquals("A carona está cancelada.", erro.getMessage());
    }
}
