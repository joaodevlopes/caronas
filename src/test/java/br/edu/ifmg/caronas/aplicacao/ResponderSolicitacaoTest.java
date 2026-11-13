package br.edu.ifmg.caronas.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifmg.caronas.dominio.Carona;
import br.edu.ifmg.caronas.dominio.CaronaRepository;
import br.edu.ifmg.caronas.dominio.EstadoCarona;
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
class ResponderSolicitacaoTest {

    @Mock
    private CaronaRepository caronas;

    @Mock
    private SolicitacaoRepository solicitacoes;

    private ResponderSolicitacao responder;
    private Carona carona;
    private Solicitacao solicitacao;

    @BeforeEach
    void preparar() {
        responder = new ResponderSolicitacao(caronas, solicitacoes);
        carona = Carona.nova("c1", "ana", new Rota(List.of("Neves", "Centro")),
                LocalDateTime.of(2026, 11, 20, 7, 0), 1);
        solicitacao = Solicitacao.nova("s1", "c1", "bruno");
    }

    private void cenarioEncontrado() {
        when(solicitacoes.buscarPorId("s1")).thenReturn(Optional.of(solicitacao));
        when(caronas.buscarPorId("c1")).thenReturn(Optional.of(carona));
    }

    @Test
    void aprovarOcupaVagaESalvaAsDuasPartes() {
        cenarioEncontrado();

        responder.aprovar("s1", "ana");

        assertEquals(StatusSolicitacao.APROVADA, solicitacao.status());
        assertEquals(0, carona.vagasLivres());
        assertEquals(EstadoCarona.LOTADA, carona.estado());
        verify(caronas).salvar(carona);
        verify(solicitacoes).salvar(solicitacao);
    }

    @Test
    void recusarNaoOcupaVaga() {
        cenarioEncontrado();

        responder.recusar("s1", "ana");

        assertEquals(StatusSolicitacao.RECUSADA, solicitacao.status());
        assertEquals(1, carona.vagasLivres());
        verify(solicitacoes).salvar(solicitacao);
    }

    @Test
    void soOMotoristaDaCaronaPodeResponder() {
        cenarioEncontrado();

        assertThrows(AcessoNegadoException.class, () -> responder.aprovar("s1", "carla"));
        verify(caronas, never()).salvar(any());
    }

    @Test
    void naoAprovaSeACaronaJaLotou() {
        cenarioEncontrado();
        carona.ocuparVaga();

        assertThrows(RegraVioladaException.class, () -> responder.aprovar("s1", "ana"));
        assertEquals(StatusSolicitacao.PENDENTE, solicitacao.status());
    }

    @Test
    void recusaSolicitacaoInexistente() {
        when(solicitacoes.buscarPorId("s9")).thenReturn(Optional.empty());

        assertThrows(NaoEncontradoException.class, () -> responder.aprovar("s9", "ana"));
    }
}
