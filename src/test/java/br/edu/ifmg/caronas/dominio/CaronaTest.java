package br.edu.ifmg.caronas.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class CaronaTest {

    private static final LocalDateTime SAIDA = LocalDateTime.of(2026, 11, 20, 7, 0);

    private Carona caronaCom(int vagas) {
        return Carona.nova("c1", "ana", new Rota(List.of("Ribeirão das Neves", "Venda Nova", "Centro")), SAIDA, vagas);
    }

    @Test
    void caronaNovaComecaAbertaComTodasAsVagasLivres() {
        Carona carona = caronaCom(3);

        assertEquals(EstadoCarona.ABERTA, carona.estado());
        assertEquals(3, carona.vagasLivres());
    }

    @Test
    void ocuparVagaDiminuiVagasLivres() {
        Carona carona = caronaCom(3);

        carona.ocuparVaga();

        assertEquals(2, carona.vagasLivres());
        assertEquals(EstadoCarona.ABERTA, carona.estado());
    }

    @Test
    void ficaLotadaAoOcuparAUltimaVaga() {
        Carona carona = caronaCom(1);

        carona.ocuparVaga();

        assertEquals(EstadoCarona.LOTADA, carona.estado());
    }

    @Test
    void naoPermiteOcuparVagaEmCaronaLotada() {
        Carona carona = caronaCom(1);
        carona.ocuparVaga();

        assertThrows(RegraVioladaException.class, carona::ocuparVaga);
    }

    @Test
    void naoPermiteOcuparVagaEmCaronaCancelada() {
        Carona carona = Carona.restaurar("c1", "ana", new Rota(List.of("A", "B")), SAIDA,
                Vagas.novas(2), EstadoCarona.CANCELADA);

        assertThrows(RegraVioladaException.class, carona::ocuparVaga);
    }

    @Test
    void liberarVagaDeCaronaLotadaReabreACarona() {
        Carona carona = caronaCom(1);
        carona.ocuparVaga();

        carona.liberarVaga();

        assertEquals(EstadoCarona.ABERTA, carona.estado());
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
        assertThrows(RegraVioladaException.class,
                () -> Carona.nova("c1", " ", new Rota(List.of("A", "B")), SAIDA, 1));
    }

    @Test
    void exigeHorarioDeSaida() {
        assertThrows(RegraVioladaException.class,
                () -> Carona.nova("c1", "ana", new Rota(List.of("A", "B")), null, 1));
    }
}
