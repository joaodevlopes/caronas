package br.edu.ifmg.caronas.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifmg.caronas.exception.RegraVioladaException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SolicitacaoTest {

    private Solicitacao solicitacao;

    @BeforeEach
    void preparar() {
        Carona carona = new Carona("ana", List.of("Neves", "Centro"), LocalDateTime.of(2026, 11, 20, 7, 0), 2);
        solicitacao = new Solicitacao(carona, "bruno");
    }

    @Test
    void novaSolicitacaoComecaPendente() {
        assertEquals(StatusSolicitacao.PENDENTE, solicitacao.getStatus());
        assertTrue(solicitacao.ativa());
    }

    @Test
    void aprovarMudaParaAprovada() {
        solicitacao.aprovar();

        assertEquals(StatusSolicitacao.APROVADA, solicitacao.getStatus());
        assertTrue(solicitacao.ativa());
    }

    @Test
    void recusarMudaParaRecusada() {
        solicitacao.recusar();

        assertEquals(StatusSolicitacao.RECUSADA, solicitacao.getStatus());
        assertFalse(solicitacao.ativa());
    }

    @Test
    void naoPermiteAprovarDuasVezes() {
        solicitacao.aprovar();

        assertThrows(RegraVioladaException.class, solicitacao::aprovar);
    }

    @Test
    void naoPermiteAprovarDepoisDeRecusar() {
        solicitacao.recusar();

        assertThrows(RegraVioladaException.class, solicitacao::aprovar);
    }

    @Test
    void naoPermiteRecusarDepoisDeAprovar() {
        solicitacao.aprovar();

        assertThrows(RegraVioladaException.class, solicitacao::recusar);
    }

    @Test
    void pertenceAoPassageiroQuePediu() {
        assertTrue(solicitacao.ehDoPassageiro("bruno"));
        assertFalse(solicitacao.ehDoPassageiro("carla"));
    }

    @Test
    void exigePassageiroInformado() {
        Carona carona = solicitacao.getCarona();

        assertThrows(RegraVioladaException.class, () -> new Solicitacao(carona, " "));
    }
}
