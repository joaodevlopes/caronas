package br.edu.ifmg.caronas.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifmg.caronas.dominio.Carona;
import br.edu.ifmg.caronas.dominio.CaronaRepository;
import br.edu.ifmg.caronas.dominio.RegraVioladaException;
import br.edu.ifmg.caronas.dominio.Rota;
import br.edu.ifmg.caronas.dominio.Solicitacao;
import br.edu.ifmg.caronas.dominio.SolicitacaoRepository;
import br.edu.ifmg.caronas.dominio.StatusSolicitacao;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SolicitarVagaTest {

    @Mock
    private CaronaRepository caronas;

    @Mock
    private SolicitacaoRepository solicitacoes;

    private SolicitarVaga solicitarVaga;

    @BeforeEach
    void preparar() {
        solicitarVaga = new SolicitarVaga(caronas, solicitacoes);
    }

    private Carona caronaDaAna(int vagas) {
        return Carona.nova("c1", "ana", new Rota(List.of("Neves", "Centro")),
                LocalDateTime.of(2026, 11, 20, 7, 0), vagas);
    }

    @Test
    void criaSolicitacaoPendenteESalva() {
        when(caronas.buscarPorId("c1")).thenReturn(Optional.of(caronaDaAna(2)));
        when(solicitacoes.listarPorCarona("c1")).thenReturn(List.of());

        Solicitacao solicitacao = solicitarVaga.executar("c1", "bruno");

        assertEquals(StatusSolicitacao.PENDENTE, solicitacao.status());
        assertEquals("bruno", solicitacao.passageiroId());
        verify(solicitacoes).salvar(solicitacao);
    }

    @Test
    void recusaCaronaInexistente() {
        when(caronas.buscarPorId("c9")).thenReturn(Optional.empty());

        assertThrows(NaoEncontradoException.class, () -> solicitarVaga.executar("c9", "bruno"));
    }

    @Test
    void motoristaNaoPodePedirVagaNaPropriaCarona() {
        when(caronas.buscarPorId("c1")).thenReturn(Optional.of(caronaDaAna(2)));

        assertThrows(RegraVioladaException.class, () -> solicitarVaga.executar("c1", "ana"));
        verify(solicitacoes, never()).salvar(any());
    }

    @Test
    void naoPermitePedirVagaEmCaronaLotada() {
        Carona lotada = caronaDaAna(1);
        lotada.ocuparVaga();
        when(caronas.buscarPorId("c1")).thenReturn(Optional.of(lotada));

        RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                () -> solicitarVaga.executar("c1", "bruno"));
        assertEquals("A carona está lotada.", erro.getMessage());
    }

    @Test
    void naoPermitePedirDuasVezesNaMesmaCarona() {
        when(caronas.buscarPorId("c1")).thenReturn(Optional.of(caronaDaAna(2)));
        when(solicitacoes.listarPorCarona("c1")).thenReturn(List.of(Solicitacao.nova("s1", "c1", "bruno")));

        assertThrows(RegraVioladaException.class, () -> solicitarVaga.executar("c1", "bruno"));
    }

    @Test
    void permitePedirDeNovoDepoisDeRecusado() {
        Solicitacao recusada = Solicitacao.nova("s1", "c1", "bruno");
        recusada.recusar();
        when(caronas.buscarPorId("c1")).thenReturn(Optional.of(caronaDaAna(2)));
        when(solicitacoes.listarPorCarona("c1")).thenReturn(List.of(recusada));

        Solicitacao nova = solicitarVaga.executar("c1", "bruno");

        assertEquals(StatusSolicitacao.PENDENTE, nova.status());
    }
}
