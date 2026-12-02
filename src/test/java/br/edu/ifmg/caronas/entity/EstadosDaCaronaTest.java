package br.edu.ifmg.caronas.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifmg.caronas.exception.AcessoNegadoException;
import br.edu.ifmg.caronas.exception.RegraVioladaException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Testa o padrão State: cada estado permite só algumas ações e decide para qual estado a carona vai.
 * Segue o diagrama {@code docs/uml/estados-carona.puml}.
 */
class EstadosDaCaronaTest {

    private Carona caronaCom(int vagas) {
        return new Carona("ana", List.of("Neves", "Centro"), LocalDateTime.of(2030, 1, 10, 7, 0), vagas);
    }

    private Carona lotada() {
        Carona carona = caronaCom(1);
        carona.ocuparVaga();
        return carona;
    }

    // ---------- ABERTA ----------

    @Test
    void abertaAceitaPedidos() {
        assertTrue(caronaCom(2).aceitaPedidos());
    }

    @Test
    void abertaVaiParaCanceladaAoCancelar() {
        Carona carona = caronaCom(2);

        carona.cancelar("ana");

        assertEquals(EstadoCarona.CANCELADA, carona.getEstado());
    }

    @Test
    void abertaVaiParaEmAndamentoAoIniciar() {
        Carona carona = caronaCom(2);

        carona.iniciar("ana");

        assertEquals(EstadoCarona.EM_ANDAMENTO, carona.getEstado());
    }

    // ---------- LOTADA ----------

    @Test
    void lotadaNaoAceitaPedidos() {
        assertFalse(lotada().aceitaPedidos());
    }

    @Test
    void lotadaVoltaParaAbertaQuandoUmaVagaELiberada() {
        Carona carona = lotada();

        carona.liberarVaga();

        assertEquals(EstadoCarona.ABERTA, carona.getEstado());
        assertEquals(1, carona.vagasLivres());
    }

    @Test
    void lotadaPodeSerCanceladaEIniciada() {
        Carona cancelada = lotada();
        cancelada.cancelar("ana");
        Carona iniciada = lotada();
        iniciada.iniciar("ana");

        assertEquals(EstadoCarona.CANCELADA, cancelada.getEstado());
        assertEquals(EstadoCarona.EM_ANDAMENTO, iniciada.getEstado());
    }

    // ---------- EM_ANDAMENTO ----------

    @Test
    void emAndamentoSoPodeSerConcluida() {
        Carona carona = caronaCom(2);
        carona.ocuparVaga();
        carona.iniciar("ana");

        assertFalse(carona.aceitaPedidos());
        assertThrows(RegraVioladaException.class, carona::ocuparVaga);
        assertThrows(RegraVioladaException.class, carona::liberarVaga);
        assertThrows(RegraVioladaException.class, () -> carona.cancelar("ana"));

        carona.concluir("ana");
        assertEquals(EstadoCarona.CONCLUIDA, carona.getEstado());
    }

    // ---------- estados finais ----------

    @Test
    void canceladaNaoPermiteNada() {
        Carona carona = caronaCom(2);
        carona.cancelar("ana");

        assertFalse(carona.aceitaPedidos());
        RegraVioladaException erro = assertThrows(RegraVioladaException.class, () -> carona.iniciar("ana"));
        assertEquals("Não é possível iniciar a viagem: a carona está cancelada.", erro.getMessage());
        assertThrows(RegraVioladaException.class, () -> carona.cancelar("ana"));
        assertThrows(RegraVioladaException.class, carona::ocuparVaga);
    }

    @Test
    void concluidaNaoPermiteNada() {
        Carona carona = caronaCom(2);
        carona.iniciar("ana");
        carona.concluir("ana");

        assertThrows(RegraVioladaException.class, () -> carona.concluir("ana"));
        assertThrows(RegraVioladaException.class, () -> carona.cancelar("ana"));
    }

    @Test
    void naoConcluiCaronaQueNaoComecou() {
        RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                () -> caronaCom(2).concluir("ana"));

        assertEquals("Não é possível concluir a viagem: a carona está aberta.", erro.getMessage());
    }

    // ---------- quem pode mudar o estado ----------

    @Test
    void soOMotoristaMudaOEstado() {
        Carona carona = caronaCom(2);

        assertThrows(AcessoNegadoException.class, () -> carona.cancelar("bruno"));
        assertThrows(AcessoNegadoException.class, () -> carona.iniciar("bruno"));
        assertThrows(AcessoNegadoException.class, () -> carona.concluir("bruno"));
        assertEquals(EstadoCarona.ABERTA, carona.getEstado());
    }

    @Test
    void resumoMostraOrigemDestinoEHorario() {
        assertEquals("Neves para Centro, 10/01 às 07:00", caronaCom(2).resumo());
    }

    // ---------- avaliações ----------

    @Test
    void soCaronaConcluidaAceitaAvaliacoes() {
        Carona aberta = caronaCom(2);
        Carona cancelada = caronaCom(2);
        cancelada.cancelar("ana");
        Carona concluida = caronaCom(2);
        concluida.iniciar("ana");
        concluida.concluir("ana");

        assertFalse(aberta.aceitaAvaliacoes());
        assertFalse(cancelada.aceitaAvaliacoes());
        assertTrue(concluida.aceitaAvaliacoes());
    }
}
