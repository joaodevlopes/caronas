package br.edu.ifmg.caronas.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifmg.caronas.exception.RegraVioladaException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class CaronaTest {

    private static final LocalDateTime SAIDA = LocalDateTime.of(2026, 11, 20, 7, 0);
    private static final List<String> PARADAS = List.of("Ribeirão das Neves", "Venda Nova", "Centro");

    private Carona caronaCom(int vagas) {
        return new Carona("ana", PARADAS, SAIDA, vagas);
    }

    @Test
    void caronaNovaComecaAbertaComTodasAsVagasLivres() {
        Carona carona = caronaCom(3);

        assertEquals(EstadoCarona.ABERTA, carona.getEstado());
        assertEquals(3, carona.vagasLivres());
    }

    @Test
    void ocuparVagaDiminuiVagasLivres() {
        Carona carona = caronaCom(3);

        carona.ocuparVaga();

        assertEquals(2, carona.vagasLivres());
        assertEquals(EstadoCarona.ABERTA, carona.getEstado());
    }

    @Test
    void ficaLotadaAoOcuparAUltimaVaga() {
        Carona carona = caronaCom(1);

        carona.ocuparVaga();

        assertEquals(EstadoCarona.LOTADA, carona.getEstado());
    }

    @Test
    void naoPermiteOcuparVagaEmCaronaLotada() {
        Carona carona = caronaCom(1);
        carona.ocuparVaga();

        RegraVioladaException erro = assertThrows(RegraVioladaException.class, carona::ocuparVaga);
        assertEquals("A carona está lotada.", erro.getMessage());
    }

    @Test
    void liberarVagaDeCaronaLotadaReabreACarona() {
        Carona carona = caronaCom(1);
        carona.ocuparVaga();

        carona.liberarVaga();

        assertEquals(EstadoCarona.ABERTA, carona.getEstado());
        assertEquals(1, carona.vagasLivres());
    }

    @Test
    void reconheceOMotorista() {
        Carona carona = caronaCom(2);

        assertTrue(carona.ehMotorista("ana"));
        assertFalse(carona.ehMotorista("bruno"));
    }

    @Test
    void serveParaQuemVaiPorPontosDaRotaNaOrdemCerta() {
        Carona carona = caronaCom(2);

        assertTrue(carona.servePara("Venda Nova", "Centro"));
        assertFalse(carona.servePara("Centro", "Venda Nova"));
    }

    @Test
    void naoServeQuandoNaoTemVaga() {
        Carona carona = caronaCom(1);
        carona.ocuparVaga();

        assertFalse(carona.servePara("Venda Nova", "Centro"));
    }

    @Test
    void exigeMotoristaInformado() {
        assertThrows(RegraVioladaException.class, () -> new Carona(" ", PARADAS, SAIDA, 1));
    }

    @Test
    void exigeHorarioDeSaida() {
        assertThrows(RegraVioladaException.class, () -> new Carona("ana", PARADAS, null, 1));
    }

    @Test
    void exigeRotaValida() {
        assertThrows(RegraVioladaException.class, () -> new Carona("ana", List.of("Centro"), SAIDA, 1));
    }
}
