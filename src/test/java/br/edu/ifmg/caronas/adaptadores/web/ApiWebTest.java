package br.edu.ifmg.caronas.adaptadores.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.javalin.Javalin;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ApiWebTest {

    private Javalin app;

    @BeforeEach
    void iniciar() {
        app = ApiWeb.criar().start(0);
    }

    @AfterEach
    void parar() {
        app.stop();
    }

    @Test
    void rotaDeSaudeRespondeOk() throws Exception {
        HttpRequest requisicao = HttpRequest.newBuilder(URI.create("http://localhost:" + app.port() + "/saude"))
                .build();

        HttpResponse<String> resposta = HttpClient.newHttpClient()
                .send(requisicao, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, resposta.statusCode());
        assertTrue(resposta.body().contains("\"status\":\"ok\""));
    }
}
