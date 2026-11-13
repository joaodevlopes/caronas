package br.edu.ifmg.caronas.adaptadores.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifmg.caronas.adaptadores.persistencia.BancoSqlite;
import br.edu.ifmg.caronas.adaptadores.persistencia.CaronaRepositorySqlite;
import br.edu.ifmg.caronas.adaptadores.persistencia.SolicitacaoRepositorySqlite;
import br.edu.ifmg.caronas.aplicacao.PublicarCarona;
import br.edu.ifmg.caronas.aplicacao.ResponderSolicitacao;
import br.edu.ifmg.caronas.aplicacao.SolicitarVaga;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.Javalin;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Teste de integração: sobe a API com banco SQLite real e faz requisições HTTP.
 */
class ApiWebTest {

    private static final String CARONA_DA_ANA = """
            {"motoristaId": "ana", "paradas": ["Neves", "Venda Nova", "Centro"],
             "saida": "2026-11-20T07:00", "vagas": 1}
            """;

    @TempDir
    Path pasta;

    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient cliente = HttpClient.newHttpClient();
    private Javalin app;

    @BeforeEach
    void iniciar() {
        BancoSqlite banco = new BancoSqlite(pasta.resolve("api.db").toString());
        CaronaRepositorySqlite caronas = new CaronaRepositorySqlite(banco);
        SolicitacaoRepositorySqlite solicitacoes = new SolicitacaoRepositorySqlite(banco);
        app = ApiWeb.criar(new PublicarCarona(caronas), new SolicitarVaga(caronas, solicitacoes),
                new ResponderSolicitacao(caronas, solicitacoes), caronas, solicitacoes).start(0);
    }

    @AfterEach
    void parar() {
        app.stop();
    }

    private HttpResponse<String> get(String caminho) throws Exception {
        HttpRequest requisicao = HttpRequest.newBuilder(URI.create("http://localhost:" + app.port() + caminho)).build();
        return cliente.send(requisicao, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String caminho, String corpo) throws Exception {
        HttpRequest requisicao = HttpRequest.newBuilder(URI.create("http://localhost:" + app.port() + caminho))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corpo))
                .build();
        return cliente.send(requisicao, HttpResponse.BodyHandlers.ofString());
    }

    private JsonNode corpo(HttpResponse<String> resposta) throws Exception {
        return json.readTree(resposta.body());
    }

    private String publicarCaronaDaAna() throws Exception {
        return corpo(post("/caronas", CARONA_DA_ANA)).get("id").asText();
    }

    @Test
    void rotaDeSaudeRespondeOk() throws Exception {
        HttpResponse<String> resposta = get("/saude");

        assertEquals(200, resposta.statusCode());
        assertTrue(resposta.body().contains("\"status\":\"ok\""));
    }

    @Test
    void fluxoCompletoPublicarPedirEAprovarVaga() throws Exception {
        HttpResponse<String> publicada = post("/caronas", CARONA_DA_ANA);
        assertEquals(201, publicada.statusCode());
        String caronaId = corpo(publicada).get("id").asText();

        HttpResponse<String> pedido = post("/caronas/" + caronaId + "/solicitacoes", "{\"passageiroId\": \"bruno\"}");
        assertEquals(201, pedido.statusCode());
        assertEquals("PENDENTE", corpo(pedido).get("status").asText());
        String solicitacaoId = corpo(pedido).get("id").asText();

        HttpResponse<String> aprovada = post("/solicitacoes/" + solicitacaoId + "/aprovar",
                "{\"motoristaId\": \"ana\"}");
        assertEquals(200, aprovada.statusCode());
        assertEquals("APROVADA", corpo(aprovada).get("status").asText());

        JsonNode carona = corpo(get("/caronas/" + caronaId));
        assertEquals(0, carona.get("vagasLivres").asInt());
        assertEquals("LOTADA", carona.get("estado").asText());
        assertEquals(1, corpo(get("/caronas/" + caronaId + "/solicitacoes")).size());
    }

    @Test
    void recusarNaoOcupaVaga() throws Exception {
        String caronaId = publicarCaronaDaAna();
        String solicitacaoId = corpo(post("/caronas/" + caronaId + "/solicitacoes",
                "{\"passageiroId\": \"bruno\"}")).get("id").asText();

        HttpResponse<String> recusada = post("/solicitacoes/" + solicitacaoId + "/recusar",
                "{\"motoristaId\": \"ana\"}");

        assertEquals("RECUSADA", corpo(recusada).get("status").asText());
        assertEquals(1, corpo(get("/caronas/" + caronaId)).get("vagasLivres").asInt());
    }

    @Test
    void listaCaronasPublicadas() throws Exception {
        publicarCaronaDaAna();

        HttpResponse<String> resposta = get("/caronas");

        assertEquals(200, resposta.statusCode());
        assertEquals(1, corpo(resposta).size());
    }

    @Test
    void outroUsuarioNaoPodeAprovar() throws Exception {
        String caronaId = publicarCaronaDaAna();
        String solicitacaoId = corpo(post("/caronas/" + caronaId + "/solicitacoes",
                "{\"passageiroId\": \"bruno\"}")).get("id").asText();

        HttpResponse<String> resposta = post("/solicitacoes/" + solicitacaoId + "/aprovar",
                "{\"motoristaId\": \"carla\"}");

        assertEquals(403, resposta.statusCode());
    }

    @Test
    void regraQuebradaRespondeComMensagem() throws Exception {
        String caronaId = publicarCaronaDaAna();

        HttpResponse<String> resposta = post("/caronas/" + caronaId + "/solicitacoes", "{\"passageiroId\": \"ana\"}");

        assertEquals(400, resposta.statusCode());
        assertTrue(corpo(resposta).get("mensagem").asText().contains("própria carona"));
    }

    @Test
    void caronaInexistenteResponde404() throws Exception {
        assertEquals(404, get("/caronas/nao-existe").statusCode());
    }

    @Test
    void jsonInvalidoResponde400() throws Exception {
        assertEquals(400, post("/caronas", "isto não é json").statusCode());
    }
}
