package br.edu.ifmg.caronas.adaptadores.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifmg.caronas.dominio.Carona;
import br.edu.ifmg.caronas.dominio.EstadoCarona;
import br.edu.ifmg.caronas.dominio.Rota;
import br.edu.ifmg.caronas.dominio.Solicitacao;
import br.edu.ifmg.caronas.dominio.StatusSolicitacao;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Teste de integração: grava em um arquivo SQLite de verdade e lê de novo.
 */
class RepositoriosSqliteTest {

    @TempDir
    Path pasta;

    private String arquivo;

    @BeforeEach
    void preparar() {
        arquivo = pasta.resolve("teste.db").toString();
    }

    private Carona caronaDaAna() {
        return Carona.nova("c1", "ana", new Rota(List.of("Neves", "Venda Nova", "Centro")),
                LocalDateTime.of(2026, 11, 20, 7, 30), 2);
    }

    @Test
    void caronaContinuaSalvaDepoisDeReabrirOBanco() {
        new CaronaRepositorySqlite(new BancoSqlite(arquivo)).salvar(caronaDaAna());

        Carona lida = new CaronaRepositorySqlite(new BancoSqlite(arquivo)).buscarPorId("c1").orElseThrow();

        assertEquals("ana", lida.motoristaId());
        assertEquals(List.of("Neves", "Venda Nova", "Centro"), lida.rota().paradas());
        assertEquals(LocalDateTime.of(2026, 11, 20, 7, 30), lida.saida());
        assertEquals(2, lida.vagasLivres());
        assertEquals(EstadoCarona.ABERTA, lida.estado());
    }

    @Test
    void salvarDeNovoAtualizaVagasEEstado() {
        CaronaRepositorySqlite repositorio = new CaronaRepositorySqlite(new BancoSqlite(arquivo));
        Carona carona = caronaDaAna();
        repositorio.salvar(carona);

        carona.ocuparVaga();
        carona.ocuparVaga();
        repositorio.salvar(carona);

        Carona lida = repositorio.buscarPorId("c1").orElseThrow();
        assertEquals(0, lida.vagasLivres());
        assertEquals(EstadoCarona.LOTADA, lida.estado());
        assertEquals(1, repositorio.listarTodas().size());
    }

    @Test
    void buscarCaronaInexistenteDevolveVazio() {
        assertTrue(new CaronaRepositorySqlite(new BancoSqlite(arquivo)).buscarPorId("nao-existe").isEmpty());
    }

    @Test
    void solicitacoesSaoListadasPorCaronaEAtualizadas() {
        SolicitacaoRepositorySqlite repositorio = new SolicitacaoRepositorySqlite(new BancoSqlite(arquivo));
        Solicitacao doBruno = Solicitacao.nova("s1", "c1", "bruno");
        repositorio.salvar(doBruno);
        repositorio.salvar(Solicitacao.nova("s2", "c2", "carla"));

        doBruno.aprovar();
        repositorio.salvar(doBruno);

        List<Solicitacao> daCarona = new SolicitacaoRepositorySqlite(new BancoSqlite(arquivo)).listarPorCarona("c1");
        assertEquals(1, daCarona.size());
        assertEquals(StatusSolicitacao.APROVADA, daCarona.getFirst().status());
    }
}
