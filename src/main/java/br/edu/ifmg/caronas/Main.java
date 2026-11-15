package br.edu.ifmg.caronas;

import br.edu.ifmg.caronas.adaptadores.persistencia.BancoSqlite;
import br.edu.ifmg.caronas.adaptadores.persistencia.CaronaRepositorySqlite;
import br.edu.ifmg.caronas.adaptadores.persistencia.SolicitacaoRepositorySqlite;
import br.edu.ifmg.caronas.adaptadores.web.ApiWeb;
import br.edu.ifmg.caronas.aplicacao.PublicarCarona;
import br.edu.ifmg.caronas.aplicacao.ResponderSolicitacao;
import br.edu.ifmg.caronas.aplicacao.SolicitarVaga;

/**
 * Ponto de entrada do sistema.
 *
 * <p>É aqui que as peças são criadas e ligadas umas às outras (injeção de dependência manual).
 */
public final class Main {

    private static final int PORTA = 7070;
    private static final String ARQUIVO_DO_BANCO = "caronas.db";

    private Main() {
    }

    public static void main(String[] args) {
        BancoSqlite banco = new BancoSqlite(ARQUIVO_DO_BANCO);
        CaronaRepositorySqlite caronas = new CaronaRepositorySqlite(banco);
        SolicitacaoRepositorySqlite solicitacoes = new SolicitacaoRepositorySqlite(banco);

        ApiWeb.criar(
                new PublicarCarona(caronas),
                new SolicitarVaga(caronas, solicitacoes),
                new ResponderSolicitacao(caronas, solicitacoes),
                caronas,
                solicitacoes)
                .start(PORTA);
    }
}
