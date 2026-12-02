package br.edu.ifmg.caronas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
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
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Testa publicar, cancelar, iniciar e concluir carona. Repositórios e publicador de eventos são mocks,
 * e o relógio fica parado em 01/11/2026 às 08:00.
 */
@ExtendWith(MockitoExtension.class)
class CaronaServiceTest {

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 1, 8, 0);
    private static final List<String> PARADAS = List.of("Neves", "Venda Nova", "Centro");

    @Mock
    private CaronaRepository caronas;

    @Mock
    private SolicitacaoRepository solicitacoes;

    @Mock
    private PublicadorDeEventos eventos;

    private CaronaService service;
    private Carona caronaDaAna;

    @BeforeEach
    void preparar() {
        Clock relogioParado = Clock.fixed(AGORA.atZone(FUSO).toInstant(), FUSO);
        service = new CaronaService(caronas, solicitacoes, eventos, relogioParado);
        caronaDaAna = new Carona("ana", PARADAS, AGORA.plusDays(1), 2);
    }

    // ---------- publicar ----------

    @Test
    void publicarSalvaCaronaAbertaComAsVagasInformadas() {
        Carona carona = service.publicar("ana", PARADAS, AGORA.plusHours(2), 3);

        assertEquals(EstadoCarona.ABERTA, carona.getEstado());
        assertEquals(3, carona.vagasLivres());
        verify(caronas).save(carona);
    }

    @Test
    void naoPublicaComHorarioNoPassado() {
        RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                () -> service.publicar("ana", PARADAS, AGORA.minusMinutes(1), 3));

        assertEquals("O horário de saída precisa ser no futuro.", erro.getMessage());
        verify(caronas, never()).save(any());
    }

    @Test
    void naoPublicaComOrigemIgualAoDestino() {
        assertThrows(RegraVioladaException.class,
                () -> service.publicar("ana", List.of("Centro", "centro"), AGORA.plusHours(2), 3));
    }

    @Test
    void buscarCaronaInexistenteDaErro() {
        when(caronas.findById("c9")).thenReturn(Optional.empty());

        assertThrows(NaoEncontradoException.class, () -> service.buscarPorId("c9"));
    }

    // ---------- cancelar ----------

    @Test
    void cancelarEncerraOsPedidosAtivosEAvisaCadaPassageiro() {
        Solicitacao aprovado = new Solicitacao(caronaDaAna, "bruno");
        caronaDaAna.ocuparVaga();
        aprovado.aprovar();
        Solicitacao pendente = new Solicitacao(caronaDaAna, "carla");
        Solicitacao recusado = new Solicitacao(caronaDaAna, "davi");
        recusado.recusar();
        when(caronas.findById("c1")).thenReturn(Optional.of(caronaDaAna));
        when(solicitacoes.findByCaronaId("c1")).thenReturn(List.of(aprovado, pendente, recusado));

        service.cancelar("c1", "ana");

        assertEquals(EstadoCarona.CANCELADA, caronaDaAna.getEstado());
        assertEquals(StatusSolicitacao.CANCELADA, aprovado.getStatus());
        assertEquals(StatusSolicitacao.CANCELADA, pendente.getStatus());
        assertEquals(StatusSolicitacao.RECUSADA, recusado.getStatus());
        ArgumentCaptor<EventoDaCarona> avisos = ArgumentCaptor.forClass(EventoDaCarona.class);
        verify(eventos, times(2)).publicar(avisos.capture());
        assertEquals(List.of("bruno", "carla"),
                avisos.getAllValues().stream().map(EventoDaCarona::destinatarioId).toList());
        assertEquals(TipoDeEvento.CARONA_CANCELADA, avisos.getValue().tipo());
    }

    @Test
    void soOMotoristaPodeCancelar() {
        when(caronas.findById("c1")).thenReturn(Optional.of(caronaDaAna));

        assertThrows(AcessoNegadoException.class, () -> service.cancelar("c1", "bruno"));
        assertEquals(EstadoCarona.ABERTA, caronaDaAna.getEstado());
        verify(caronas, never()).save(any());
    }

    @Test
    void naoCancelaDepoisQueAViagemComecou() {
        caronaDaAna.iniciar("ana");
        when(caronas.findById("c1")).thenReturn(Optional.of(caronaDaAna));

        assertThrows(RegraVioladaException.class, () -> service.cancelar("c1", "ana"));
        verify(eventos, never()).publicar(any());
    }

    // ---------- iniciar e concluir ----------

    @Test
    void iniciarEConcluirAViagem() {
        when(caronas.findById("c1")).thenReturn(Optional.of(caronaDaAna));

        service.iniciar("c1", "ana");
        assertEquals(EstadoCarona.EM_ANDAMENTO, caronaDaAna.getEstado());

        service.concluir("c1", "ana");
        assertEquals(EstadoCarona.CONCLUIDA, caronaDaAna.getEstado());
        verify(caronas, times(2)).save(caronaDaAna);
    }

    @Test
    void naoConcluiViagemQueNaoComecou() {
        when(caronas.findById("c1")).thenReturn(Optional.of(caronaDaAna));

        assertThrows(RegraVioladaException.class, () -> service.concluir("c1", "ana"));
    }
}
