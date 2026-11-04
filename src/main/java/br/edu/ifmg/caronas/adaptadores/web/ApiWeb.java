package br.edu.ifmg.caronas.adaptadores.web;

import io.javalin.Javalin;
import java.util.Map;

/**
 * Monta a API web e registra as rotas.
 */
public final class ApiWeb {

    private ApiWeb() {
    }

    public static Javalin criar() {
        Javalin app = Javalin.create();
        app.get("/saude", ctx -> ctx.json(Map.of("status", "ok")));
        return app;
    }
}
