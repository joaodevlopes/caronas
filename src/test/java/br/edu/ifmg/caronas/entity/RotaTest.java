package br.edu.ifmg.caronas.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifmg.caronas.exception.RegraVioladaException;
import java.util.List;
import org.junit.jupiter.api.Test;

class RotaTest {

    private final Rota rota = new Rota(List.of("Ribeirão das Neves", "Venda Nova", "Pampulha", "Centro"));

    @Test
    void origemEDestinoSaoPrimeiraEUltimaParada() {
        assertEquals("Ribeirão das Neves", rota.origem());
        assertEquals("Centro", rota.destino());
    }

    @Test
    void passaPorPontosNaOrdemCerta() {
        assertTrue(rota.passaPor("Venda Nova", "Centro"));
    }

    @Test
    void passaPorPrimeiraEUltimaParada() {
        assertTrue(rota.passaPor("Ribeirão das Neves", "Centro"));
    }

    @Test
    void ignoraMaiusculasEEspacosAoComparar() {
        assertTrue(rota.passaPor("  venda nova ", "CENTRO"));
    }

    @Test
    void naoServeComPontosNaOrdemErrada() {
        assertFalse(rota.passaPor("Centro", "Venda Nova"));
    }

    @Test
    void naoServeComPontoForaDaRota() {
        assertFalse(rota.passaPor("Contagem", "Centro"));
    }

    @Test
    void naoServeComOrigemIgualAoDestino() {
        assertFalse(rota.passaPor("Pampulha", "Pampulha"));
    }

    @Test
    void exigePeloMenosDuasParadas() {
        assertThrows(RegraVioladaException.class, () -> new Rota(List.of("Centro")));
    }

    @Test
    void naoAceitaParadaEmBranco() {
        assertThrows(RegraVioladaException.class, () -> new Rota(List.of("Centro", " ")));
    }

    @Test
    void naoAceitaRotaNula() {
        assertThrows(RegraVioladaException.class, () -> new Rota(null));
    }

    @Test
    void naoAceitaOrigemIgualAoDestino() {
        assertThrows(RegraVioladaException.class, () -> new Rota(List.of("Centro", " centro ")));
    }

    @Test
    void naoAceitaParadaRepetida() {
        assertThrows(RegraVioladaException.class, () -> new Rota(List.of("Neves", "Centro", "Neves", "Pampulha")));
    }
}
