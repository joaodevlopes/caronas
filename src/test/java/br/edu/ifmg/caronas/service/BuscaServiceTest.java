package br.edu.ifmg.caronas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import br.edu.ifmg.caronas.entity.Carona;
import br.edu.ifmg.caronas.entity.EstadoCarona;
import br.edu.ifmg.caronas.exception.RegraVioladaException;
import br.edu.ifmg.caronas.repository.AvaliacaoRepository;
import br.edu.ifmg.caronas.repository.CaronaRepository;
import br.edu.ifmg.caronas.service.busca.PorHorario;
import br.edu.ifmg.caronas.service.busca.PorMelhorAvaliado;
import br.edu.ifmg.caronas.service.busca.PorMenosParadas;
import br.edu.ifmg.caronas.service.busca.PorVagasLivres;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Testa a busca e os critérios de ordenação (padrão Strategy). O repositório é um mock.
 *
 * <p>As 3 caronas passam por Venda Nova e depois por Centro:
 * <ul>
 *   <li>cedo: sai 07:00, 4 paradas, 1 vaga</li>
 *   <li>tarde: sai 09:00, 2 paradas, 2 vagas</li>
 *   <li>meio: sai 08:00, 3 paradas, 3 vagas</li>
 * </ul>
 * Médias dos motoristas: ana 3,0; bia sem avaliação; caio 4,8.
 */
@ExtendWith(MockitoExtension.class)
class BuscaServiceTest {

    private static final LocalDateTime DIA = LocalDateTime.of(2030, 1, 10, 0, 0);

    @Mock
    private CaronaRepository caronas;

    @Mock
    private AvaliacaoRepository avaliacoes;

    private BuscaService service;
    private Carona cedo;
    private Carona tarde;
    private Carona meio;

    @BeforeEach
    void preparar() {
        service = new BuscaService(caronas, List.of(new PorHorario(), new PorVagasLivres(), new PorMenosParadas(),
                new PorMelhorAvaliado(avaliacoes)));
        cedo = new Carona("ana", List.of("Neves", "Venda Nova", "Pampulha", "Centro"), DIA.withHour(7), 1);
        tarde = new Carona("bia", List.of("Venda Nova", "Centro"), DIA.withHour(9), 2);
        meio = new Carona("caio", List.of("Venda Nova", "Lagoinha", "Centro"), DIA.withHour(8), 3);
    }

    private void caronasAbertas(Carona... lista) {
        when(caronas.findByEstado(EstadoCarona.ABERTA)).thenReturn(List.of(lista));
    }

    @Test
    void semCriterioOrdenaPeloHorario() {
        caronasAbertas(tarde, cedo, meio);

        assertEquals(List.of(cedo, meio, tarde), service.buscar("Venda Nova", "Centro", null));
    }

    @Test
    void ordenaPorVagasLivres() {
        caronasAbertas(cedo, tarde, meio);

        assertEquals(List.of(meio, tarde, cedo), service.buscar("Venda Nova", "Centro", "vagas"));
    }

    @Test
    void ordenaPorMenosParadas() {
        caronasAbertas(cedo, meio, tarde);

        assertEquals(List.of(tarde, meio, cedo), service.buscar("Venda Nova", "Centro", "paradas"));
    }

    @Test
    void deixaDeForaCaronaQueNaoPassaPeloTrajeto() {
        Carona outroCaminho = new Carona("davi", List.of("Contagem", "Centro"), DIA.withHour(6), 2);
        caronasAbertas(outroCaminho, tarde);

        assertEquals(List.of(tarde), service.buscar("Venda Nova", "Centro", "horario"));
    }

    @Test
    void deixaDeForaCaronaNoSentidoContrario() {
        caronasAbertas(tarde);

        assertTrue(service.buscar("Centro", "Venda Nova", null).isEmpty());
    }

    @Test
    void criterioDesconhecidoDaErroComAsOpcoes() {
        RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                () -> service.buscar("Venda Nova", "Centro", "preco"));

        assertEquals("Critério de ordenação desconhecido: preco. Use um destes: avaliacao, horario, paradas, vagas.",
                erro.getMessage());
    }

    @Test
    void exigeOrigemEDestino() {
        assertThrows(RegraVioladaException.class, () -> service.buscar(" ", "Centro", null));
        assertThrows(RegraVioladaException.class, () -> service.buscar("Neves", null, null));
    }

    @Test
    void listaOsCriteriosDisponiveis() {
        assertEquals(List.of("avaliacao", "horario", "paradas", "vagas"), List.copyOf(service.criteriosDisponiveis()));
    }

    @Test
    void ordenaPeloMotoristaMaisBemAvaliadoESemNotaPorUltimo() {
        caronasAbertas(cedo, tarde, meio);
        when(avaliacoes.mediaDoAvaliado("ana")).thenReturn(3.0);
        when(avaliacoes.mediaDoAvaliado("bia")).thenReturn(null);
        when(avaliacoes.mediaDoAvaliado("caio")).thenReturn(4.8);

        assertEquals(List.of(meio, cedo, tarde), service.buscar("Venda Nova", "Centro", "avaliacao"));
    }
}
