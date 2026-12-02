package br.edu.ifmg.caronas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
 * Testa as regras de avaliar participante (história H9). Repositórios e publicador de eventos são mocks.
 *
 * <p>Na carona da Ana, Bruno e Carla foram aprovados, e Davi foi recusado.
 */
@ExtendWith(MockitoExtension.class)
class AvaliacaoServiceTest {

    @Mock
    private CaronaRepository caronas;

    @Mock
    private SolicitacaoRepository solicitacoes;

    @Mock
    private AvaliacaoRepository avaliacoes;

    @Mock
    private PublicadorDeEventos eventos;

    private AvaliacaoService service;
    private Carona caronaDaAna;

    @BeforeEach
    void preparar() {
        service = new AvaliacaoService(caronas, solicitacoes, avaliacoes, eventos);
        caronaDaAna = new Carona("ana", List.of("Neves", "Centro"), LocalDateTime.of(2030, 1, 10, 7, 0), 3);
        Solicitacao bruno = aprovado("bruno");
        Solicitacao carla = aprovado("carla");
        Solicitacao davi = new Solicitacao(caronaDaAna, "davi");
        davi.recusar();
        lenient().when(caronas.findById("c1")).thenReturn(Optional.of(caronaDaAna));
        lenient().when(solicitacoes.findByCaronaId("c1")).thenReturn(List.of(bruno, carla, davi));
    }

    private Solicitacao aprovado(String passageiroId) {
        Solicitacao pedido = new Solicitacao(caronaDaAna, passageiroId);
        caronaDaAna.ocuparVaga();
        pedido.aprovar();
        return pedido;
    }

    private void viagemConcluida() {
        caronaDaAna.iniciar("ana");
        caronaDaAna.concluir("ana");
    }

    @Test
    void passageiroAvaliaOMotoristaDepoisDaViagem() {
        viagemConcluida();

        Avaliacao avaliacao = service.avaliar("c1", new NovaAvaliacao("bruno", "ana", 5, "Ótima viagem."));

        assertEquals(5, avaliacao.getNota());
        verify(avaliacoes).save(avaliacao);
    }

    @Test
    void motoristaAvaliaPassageiroAprovado() {
        viagemConcluida();

        Avaliacao avaliacao = service.avaliar("c1", new NovaAvaliacao("ana", "carla", 4, null));

        assertEquals("carla", avaliacao.getAvaliadoId());
    }

    @Test
    void avaliadoRecebeUmAviso() {
        viagemConcluida();

        service.avaliar("c1", new NovaAvaliacao("bruno", "ana", 5, null));

        ArgumentCaptor<EventoDaCarona> aviso = ArgumentCaptor.forClass(EventoDaCarona.class);
        verify(eventos).publicar(aviso.capture());
        assertEquals(TipoDeEvento.AVALIACAO_RECEBIDA, aviso.getValue().tipo());
        assertEquals("ana", aviso.getValue().destinatarioId());
    }

    @Test
    void soDepoisQueAViagemTermina() {
        RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                () -> service.avaliar("c1", new NovaAvaliacao("bruno", "ana", 5, null)));

        assertEquals("Só é possível avaliar depois da viagem.", erro.getMessage());
        verify(avaliacoes, never()).save(any());
    }

    @Test
    void quemNaoParticipouNaoAvalia() {
        viagemConcluida();

        assertThrows(AcessoNegadoException.class,
                () -> service.avaliar("c1", new NovaAvaliacao("davi", "ana", 1, null)));
        assertThrows(AcessoNegadoException.class,
                () -> service.avaliar("c1", new NovaAvaliacao("estranho", "ana", 1, null)));
    }

    @Test
    void naoAvaliaQuemNaoParticipou() {
        viagemConcluida();

        RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                () -> service.avaliar("c1", new NovaAvaliacao("ana", "davi", 1, null)));

        assertEquals("Esta pessoa não participou da viagem.", erro.getMessage());
    }

    @Test
    void passageiroNaoAvaliaOutroPassageiro() {
        viagemConcluida();

        RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                () -> service.avaliar("c1", new NovaAvaliacao("bruno", "carla", 5, null)));

        assertEquals("Passageiros avaliam só o motorista.", erro.getMessage());
    }

    @Test
    void naoAvaliaAMesmaPessoaDuasVezesNaViagem() {
        viagemConcluida();
        when(avaliacoes.existsByCaronaIdAndAvaliadorIdAndAvaliadoId("c1", "bruno", "ana")).thenReturn(true);

        RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                () -> service.avaliar("c1", new NovaAvaliacao("bruno", "ana", 5, null)));

        assertEquals("Você já avaliou este participante nesta viagem.", erro.getMessage());
    }

    @Test
    void naoAvaliaEmCaronaInexistente() {
        assertThrows(NaoEncontradoException.class,
                () -> service.avaliar("c9", new NovaAvaliacao("bruno", "ana", 5, null)));
    }

    @Test
    void reputacaoTemMediaEQuantidade() {
        Avaliacao cinco = new Avaliacao(caronaDaAna, "bruno", "ana", 5, null);
        Avaliacao quatro = new Avaliacao(caronaDaAna, "carla", "ana", 4, null);
        when(avaliacoes.findByAvaliadoId("ana")).thenReturn(List.of(cinco, quatro));

        Reputacao reputacao = service.reputacao("ana");

        assertEquals(4.5, reputacao.media());
        assertEquals(2, reputacao.avaliacoes().size());
    }

    @Test
    void semAvaliacoesAMediaEZero() {
        when(avaliacoes.findByAvaliadoId("novato")).thenReturn(List.of());

        assertEquals(0.0, service.reputacao("novato").media());
    }
}
