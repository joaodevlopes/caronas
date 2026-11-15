package br.edu.ifmg.caronas.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifmg.caronas.exception.RegraVioladaException;
import org.junit.jupiter.api.Test;

class VagasTest {

    @Test
    void novasVagasComecamLivres() {
        Vagas vagas = Vagas.novas(3);

        assertEquals(3, vagas.livres());
        assertFalse(vagas.cheias());
    }

    @Test
    void ocuparDiminuiVagasLivres() {
        Vagas vagas = Vagas.novas(3).ocupar();

        assertEquals(2, vagas.livres());
        assertEquals(1, vagas.ocupadas());
    }

    @Test
    void ficamCheiasQuandoTodasForamOcupadas() {
        Vagas vagas = Vagas.novas(1).ocupar();

        assertTrue(vagas.cheias());
    }

    @Test
    void naoPermiteOcuparSemVagaLivre() {
        Vagas vagas = Vagas.novas(1).ocupar();

        assertThrows(RegraVioladaException.class, vagas::ocupar);
    }

    @Test
    void liberarDevolveUmaVaga() {
        Vagas vagas = Vagas.novas(2).ocupar().liberar();

        assertEquals(2, vagas.livres());
    }

    @Test
    void naoPermiteLiberarSemVagaOcupada() {
        assertThrows(RegraVioladaException.class, () -> Vagas.novas(2).liberar());
    }

    @Test
    void exigePeloMenosUmaVaga() {
        assertThrows(RegraVioladaException.class, () -> Vagas.novas(0));
    }

    @Test
    void naoAceitaMaisOcupadasDoQueTotal() {
        assertThrows(RegraVioladaException.class, () -> new Vagas(2, 3));
    }
}
