package br.edu.ifmg.caronas.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SolicitacaoTest {

    @Test
    void novaSolicitacaoComecaPendente() {
        Solicitacao solicitacao = Solicitacao.nova("s1", "c1", "bruno");

        assertEquals(StatusSolicitacao.PENDENTE, solicitacao.status());
        assertTrue(solicitacao.ativa());
    }

    @Test
    void aprovarMudaParaAprovada() {
        Solicitacao solicitacao = Solicitacao.nova("s1", "c1", "bruno");

        solicitacao.aprovar();

        assertEquals(StatusSolicitacao.APROVADA, solicitacao.status());
        assertTrue(solicitacao.ativa());
    }

    @Test
    void recusarMudaParaRecusada() {
        Solicitacao solicitacao = Solicitacao.nova("s1", "c1", "bruno");

        solicitacao.recusar();

        assertEquals(StatusSolicitacao.RECUSADA, solicitacao.status());
        assertFalse(solicitacao.ativa());
    }

    @Test
    void naoPermiteAprovarDuasVezes() {
        Solicitacao solicitacao = Solicitacao.nova("s1", "c1", "bruno");
        solicitacao.aprovar();

        assertThrows(RegraVioladaException.class, solicitacao::aprovar);
    }

    @Test
    void naoPermiteAprovarDepoisDeRecusar() {
        Solicitacao solicitacao = Solicitacao.nova("s1", "c1", "bruno");
        solicitacao.recusar();

        assertThrows(RegraVioladaException.class, solicitacao::aprovar);
    }

    @Test
    void naoPermiteRecusarDepoisDeAprovar() {
        Solicitacao solicitacao = Solicitacao.nova("s1", "c1", "bruno");
        solicitacao.aprovar();

        assertThrows(RegraVioladaException.class, solicitacao::recusar);
    }

    @Test
    void pertenceAoPassageiroQuePediu() {
        Solicitacao solicitacao = Solicitacao.nova("s1", "c1", "bruno");

        assertTrue(solicitacao.ehDoPassageiro("bruno"));
        assertFalse(solicitacao.ehDoPassageiro("carla"));
    }
}
