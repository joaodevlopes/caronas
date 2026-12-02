package br.edu.ifmg.caronas.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.edu.ifmg.caronas.exception.RegraVioladaException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class AvaliacaoTest {

    private final Carona carona =
            new Carona("ana", List.of("Neves", "Centro"), LocalDateTime.of(2030, 1, 10, 7, 0), 2);

    @Test
    void guardaNotaEComentario() {
        Avaliacao avaliacao = new Avaliacao(carona, "bruno", "ana", 5, "Pontual e educada.");

        assertEquals("bruno", avaliacao.getAvaliadorId());
        assertEquals("ana", avaliacao.getAvaliadoId());
        assertEquals(5, avaliacao.getNota());
        assertEquals("Pontual e educada.", avaliacao.getComentario());
    }

    @Test
    void comentarioEmBrancoViraVazio() {
        assertNull(new Avaliacao(carona, "bruno", "ana", 4, "  ").getComentario());
        assertNull(new Avaliacao(carona, "bruno", "ana", 4, null).getComentario());
    }

    @Test
    void notaPrecisaSerDe1A5() {
        RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                () -> new Avaliacao(carona, "bruno", "ana", 6, null));

        assertEquals("A nota deve ser de 1 a 5.", erro.getMessage());
        assertThrows(RegraVioladaException.class, () -> new Avaliacao(carona, "bruno", "ana", 0, null));
    }

    @Test
    void ninguemAvaliaASiMesmo() {
        RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                () -> new Avaliacao(carona, "ana", "ana", 5, null));

        assertEquals("Você não pode avaliar a si mesmo.", erro.getMessage());
    }

    @Test
    void comentarioTemNoMaximo500Caracteres() {
        assertThrows(RegraVioladaException.class,
                () -> new Avaliacao(carona, "bruno", "ana", 5, "a".repeat(501)));
    }
}
