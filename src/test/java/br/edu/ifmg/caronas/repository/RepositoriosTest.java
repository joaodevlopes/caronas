package br.edu.ifmg.caronas.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifmg.caronas.entity.Carona;
import br.edu.ifmg.caronas.entity.EstadoCarona;
import br.edu.ifmg.caronas.entity.Solicitacao;
import br.edu.ifmg.caronas.entity.StatusSolicitacao;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

/**
 * Teste de integração com o banco H2. Depois de salvar, limpa a memória do JPA para ler de novo do banco.
 */
@DataJpaTest
class RepositoriosTest {

    @Autowired
    private CaronaRepository caronas;

    @Autowired
    private SolicitacaoRepository solicitacoes;

    @Autowired
    private EntityManager banco;

    private Carona salvarCaronaDaAna() {
        Carona carona = caronas.save(new Carona("ana", List.of("Neves", "Venda Nova", "Centro"),
                LocalDateTime.of(2026, 11, 20, 7, 30), 2));
        banco.flush();
        banco.clear();
        return carona;
    }

    @Test
    void caronaSalvaVoltaDoBancoComTodosOsDados() {
        String id = salvarCaronaDaAna().getId();

        Carona lida = caronas.findById(id).orElseThrow();

        assertEquals("ana", lida.getMotoristaId());
        assertEquals(List.of("Neves", "Venda Nova", "Centro"), lida.getParadas());
        assertEquals(LocalDateTime.of(2026, 11, 20, 7, 30), lida.getSaida());
        assertEquals(2, lida.vagasLivres());
        assertEquals(EstadoCarona.ABERTA, lida.getEstado());
    }

    @Test
    void salvarDeNovoAtualizaVagasEEstado() {
        Carona carona = caronas.findById(salvarCaronaDaAna().getId()).orElseThrow();
        carona.ocuparVaga();
        carona.ocuparVaga();
        caronas.save(carona);
        banco.flush();
        banco.clear();

        Carona lida = caronas.findById(carona.getId()).orElseThrow();

        assertEquals(0, lida.vagasLivres());
        assertEquals(EstadoCarona.LOTADA, lida.getEstado());
    }

    @Test
    void buscarCaronaInexistenteDevolveVazio() {
        assertTrue(caronas.findById("nao-existe").isEmpty());
    }

    @Test
    void solicitacoesSaoListadasPorCarona() {
        Carona carona = caronas.findById(salvarCaronaDaAna().getId()).orElseThrow();
        Solicitacao doBruno = new Solicitacao(carona, "bruno");
        doBruno.aprovar();
        solicitacoes.save(doBruno);
        banco.flush();
        banco.clear();

        List<Solicitacao> daCarona = solicitacoes.findByCaronaId(carona.getId());

        assertEquals(1, daCarona.size());
        assertEquals(StatusSolicitacao.APROVADA, daCarona.getFirst().getStatus());
    }
}
