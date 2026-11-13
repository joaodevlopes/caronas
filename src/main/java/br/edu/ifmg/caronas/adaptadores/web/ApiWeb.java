package br.edu.ifmg.caronas.adaptadores.web;

import br.edu.ifmg.caronas.adaptadores.web.Mensagens.CaronaJson;
import br.edu.ifmg.caronas.adaptadores.web.Mensagens.Erro;
import br.edu.ifmg.caronas.adaptadores.web.Mensagens.NovaCarona;
import br.edu.ifmg.caronas.adaptadores.web.Mensagens.PedidoDeVaga;
import br.edu.ifmg.caronas.adaptadores.web.Mensagens.RespostaDoMotorista;
import br.edu.ifmg.caronas.adaptadores.web.Mensagens.SolicitacaoJson;
import br.edu.ifmg.caronas.aplicacao.AcessoNegadoException;
import br.edu.ifmg.caronas.aplicacao.NaoEncontradoException;
import br.edu.ifmg.caronas.aplicacao.PublicarCarona;
import br.edu.ifmg.caronas.aplicacao.ResponderSolicitacao;
import br.edu.ifmg.caronas.aplicacao.SolicitarVaga;
import br.edu.ifmg.caronas.dominio.Carona;
import br.edu.ifmg.caronas.dominio.CaronaRepository;
import br.edu.ifmg.caronas.dominio.RegraVioladaException;
import br.edu.ifmg.caronas.dominio.SolicitacaoRepository;
import com.fasterxml.jackson.core.JacksonException;
import io.javalin.Javalin;
import io.javalin.http.BadRequestResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Monta a API web e registra as rotas. Só traduz HTTP para as ações da aplicação; as regras ficam no domínio.
 */
public final class ApiWeb {

    private ApiWeb() {
    }

    public static Javalin criar(PublicarCarona publicarCarona, SolicitarVaga solicitarVaga,
            ResponderSolicitacao responder, CaronaRepository caronas, SolicitacaoRepository solicitacoes) {
        Javalin app = Javalin.create();

        app.get("/saude", ctx -> ctx.json(Map.of("status", "ok")));

        app.post("/caronas", ctx -> {
            NovaCarona pedido = ctx.bodyAsClass(NovaCarona.class);
            Carona carona = publicarCarona.executar(pedido.motoristaId(), pedido.paradas(),
                    lerHorario(pedido.saida()), pedido.vagas());
            ctx.status(201).json(CaronaJson.de(carona));
        });

        app.get("/caronas", ctx -> ctx.json(caronas.listarTodas().stream().map(CaronaJson::de).toList()));

        app.get("/caronas/{id}", ctx -> ctx.json(CaronaJson.de(caronas.buscarPorId(ctx.pathParam("id"))
                .orElseThrow(() -> new NaoEncontradoException("Carona não encontrada.")))));

        app.get("/caronas/{id}/solicitacoes", ctx -> ctx.json(solicitacoes.listarPorCarona(ctx.pathParam("id"))
                .stream().map(SolicitacaoJson::de).toList()));

        app.post("/caronas/{id}/solicitacoes", ctx -> {
            PedidoDeVaga pedido = ctx.bodyAsClass(PedidoDeVaga.class);
            ctx.status(201).json(SolicitacaoJson.de(solicitarVaga.executar(ctx.pathParam("id"),
                    pedido.passageiroId())));
        });

        app.post("/solicitacoes/{id}/aprovar", ctx -> {
            RespostaDoMotorista pedido = ctx.bodyAsClass(RespostaDoMotorista.class);
            ctx.json(SolicitacaoJson.de(responder.aprovar(ctx.pathParam("id"), pedido.motoristaId())));
        });

        app.post("/solicitacoes/{id}/recusar", ctx -> {
            RespostaDoMotorista pedido = ctx.bodyAsClass(RespostaDoMotorista.class);
            ctx.json(SolicitacaoJson.de(responder.recusar(ctx.pathParam("id"), pedido.motoristaId())));
        });

        registrarErros(app);
        return app;
    }

    private static LocalDateTime lerHorario(String texto) {
        try {
            return LocalDateTime.parse(texto);
        } catch (DateTimeParseException | NullPointerException erro) {
            throw new RegraVioladaException("Horário de saída inválido. Use o formato 2026-11-20T07:00.");
        }
    }

    private static void registrarErros(Javalin app) {
        app.exception(RegraVioladaException.class, (erro, ctx) -> ctx.status(400).json(new Erro(erro.getMessage())));
        app.exception(NaoEncontradoException.class, (erro, ctx) -> ctx.status(404).json(new Erro(erro.getMessage())));
        app.exception(AcessoNegadoException.class, (erro, ctx) -> ctx.status(403).json(new Erro(erro.getMessage())));
        app.exception(JacksonException.class,
                (erro, ctx) -> ctx.status(400).json(new Erro("JSON inválido.")));
        app.exception(BadRequestResponse.class,
                (erro, ctx) -> ctx.status(400).json(new Erro("Corpo da requisição inválido.")));
    }
}
