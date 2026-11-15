package br.edu.ifmg.caronas.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Teste de integração: sobe o sistema inteiro (controller, service, repository e banco H2 em memória)
 * e faz requisições HTTP simuladas. Cada teste desfaz o que gravou no banco ao terminar.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CaronaControllerTest {

    private static final String CARONA_DA_ANA = """
            {"motoristaId": "ana", "paradas": ["Neves", "Venda Nova", "Centro"],
             "saida": "2026-11-20T07:00", "vagas": 1}
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private String postar(String caminho, String corpo) throws Exception {
        return mvc.perform(post(caminho).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andReturn().getResponse().getContentAsString();
    }

    private String idDe(String respostaJson) throws Exception {
        return json.readTree(respostaJson).get("id").asText();
    }

    private String publicarCaronaDaAna() throws Exception {
        return idDe(postar("/caronas", CARONA_DA_ANA));
    }

    private String pedidoDoBruno(String caronaId) throws Exception {
        return idDe(postar("/caronas/" + caronaId + "/solicitacoes", "{\"passageiroId\": \"bruno\"}"));
    }

    @Test
    void rotaDeSaudeRespondeOk() throws Exception {
        mvc.perform(get("/saude"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void publicarCaronaRespondeCriada() throws Exception {
        mvc.perform(post("/caronas").contentType(MediaType.APPLICATION_JSON).content(CARONA_DA_ANA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ABERTA"))
                .andExpect(jsonPath("$.vagasLivres").value(1));
    }

    @Test
    void fluxoCompletoPublicarPedirEAprovarVaga() throws Exception {
        String caronaId = publicarCaronaDaAna();
        String pedidoId = pedidoDoBruno(caronaId);

        mvc.perform(post("/solicitacoes/" + pedidoId + "/aprovar")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motoristaId\": \"ana\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APROVADA"));

        mvc.perform(get("/caronas/" + caronaId))
                .andExpect(jsonPath("$.vagasLivres").value(0))
                .andExpect(jsonPath("$.estado").value("LOTADA"));
        mvc.perform(get("/caronas/" + caronaId + "/solicitacoes"))
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void recusarNaoOcupaVaga() throws Exception {
        String caronaId = publicarCaronaDaAna();
        String pedidoId = pedidoDoBruno(caronaId);

        mvc.perform(post("/solicitacoes/" + pedidoId + "/recusar")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motoristaId\": \"ana\"}"))
                .andExpect(jsonPath("$.status").value("RECUSADA"));

        mvc.perform(get("/caronas/" + caronaId)).andExpect(jsonPath("$.vagasLivres").value(1));
    }

    @Test
    void listaCaronasPublicadas() throws Exception {
        publicarCaronaDaAna();

        mvc.perform(get("/caronas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void outroUsuarioNaoPodeAprovar() throws Exception {
        String pedidoId = pedidoDoBruno(publicarCaronaDaAna());

        mvc.perform(post("/solicitacoes/" + pedidoId + "/aprovar")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motoristaId\": \"carla\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void regraQuebradaRespondeComMensagem() throws Exception {
        String caronaId = publicarCaronaDaAna();

        mvc.perform(post("/caronas/" + caronaId + "/solicitacoes")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"passageiroId\": \"ana\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("própria carona")));
    }

    @Test
    void caronaInexistenteResponde404() throws Exception {
        mvc.perform(get("/caronas/nao-existe")).andExpect(status().isNotFound());
    }

    @Test
    void jsonInvalidoResponde400() throws Exception {
        mvc.perform(post("/caronas").contentType(MediaType.APPLICATION_JSON).content("isto não é json"))
                .andExpect(status().isBadRequest());
    }
}
