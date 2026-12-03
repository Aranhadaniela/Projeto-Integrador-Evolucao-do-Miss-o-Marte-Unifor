package com.marte.server.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:api;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class ApiFlowIntegrationTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        byte[] k = new byte[48];
        new SecureRandom().nextBytes(k);
        r.add("marte.token.secret", () -> Base64.getEncoder().encodeToString(k));
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private static final String PASSWORD = "senha-segura-1";

    private String uniqueName() {
        return "u" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    private ResultActions postJson(String url, String body, String token) throws Exception {
        var req = post(url).contentType(MediaType.APPLICATION_JSON).content(body);
        if (token != null) req.header("Authorization", "Bearer " + token);
        return mvc.perform(req);
    }

    private String register(String name) throws Exception {
        String res = postJson("/api/auth/register", "{\"username\":\"%s\",\"password\":\"%s\"}".formatted(name, PASSWORD), null)
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(res).get("token").asText();
    }

    private void play(String token, int score) throws Exception {
        postJson("/api/matches", "{\"score\":%d,\"durationSeconds\":30}".formatted(score), token)
                .andExpect(status().isCreated());
    }

    // ---- cadastro e login ----

    @Test
    void cadastroComSucessoNaoExpoeSenhaNemHash() throws Exception {
        String name = uniqueName();
        postJson("/api/auth/register", "{\"username\":\"%s\",\"password\":\"%s\"}".formatted(name, PASSWORD), null)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(name))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void usuarioDuplicadoRetorna409ComFormatoPadrao() throws Exception {
        String name = uniqueName();
        register(name);
        postJson("/api/auth/register", "{\"username\":\"%s\",\"password\":\"%s\"}".formatted(name, PASSWORD), null)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value(containsString("em uso")))
                .andExpect(jsonPath("$.path").value("/api/auth/register"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void loginComSucessoEComSenhaErrada() throws Exception {
        String name = uniqueName();
        register(name);
        postJson("/api/auth/login", "{\"username\":\"%s\",\"password\":\"%s\"}".formatted(name, PASSWORD), null)
                .andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty());
        postJson("/api/auth/login", "{\"username\":\"%s\",\"password\":\"errada-123\"}".formatted(name), null)
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void entradaInvalidaRetorna400() throws Exception {
        postJson("/api/auth/register", "{\"username\":\"ab\",\"password\":\"curta\"}", null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", allOf(containsString("username"), containsString("password"))));
        postJson("/api/auth/register", "{\"username\":\"nome inválido!\",\"password\":\"" + PASSWORD + "\"}", null)
                .andExpect(status().isBadRequest());
        postJson("/api/auth/register", "{json quebrado", null)
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        postJson("/api/auth/register", "", null).andExpect(status().isBadRequest());
    }

    // ---- partidas, historico, ranking ----

    @Test
    void semTokenOuTokenInvalidoRetorna401() throws Exception {
        String url = "/api/matches/me";
        mvc.perform(get(url)).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").exists());
        mvc.perform(get(url).header("Authorization", "Bearer lixo")).andExpect(status().isUnauthorized());
        postJson("/api/matches", "{\"score\":1,\"durationSeconds\":1}", null).andExpect(status().isUnauthorized());
        postJson("/api/matches", "{\"score\":1,\"durationSeconds\":1}", "adulterado").andExpect(status().isUnauthorized());
    }

    @Test
    void rankingGlobalEPublico() throws Exception {
        mvc.perform(get("/api/ranking")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(get("/api/ranking?limit=101")).andExpect(status().isBadRequest());
    }

    @Test
    void partidaInvalidaRetorna400() throws Exception {
        String token = register(uniqueName());
        postJson("/api/matches", "{\"score\":-5,\"durationSeconds\":10}", token).andExpect(status().isBadRequest());
        postJson("/api/matches", "{\"score\":5,\"durationSeconds\":-1}", token).andExpect(status().isBadRequest());
    }

    @Test
    void historicoRestritoAoJogadorAutenticado() throws Exception {
        String ana = register(uniqueName());
        String bia = register(uniqueName());
        play(ana, 10);
        play(ana, 20);
        play(bia, 999);

        mvc.perform(get("/api/matches/me").header("Authorization", "Bearer " + ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].score", containsInAnyOrder(10, 20)))
                .andExpect(jsonPath("$[0].player").doesNotExist());
        mvc.perform(get("/api/matches/me?limit=0").header("Authorization", "Bearer " + ana))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rankingOrdenadoPorMelhorPontuacaoComLimite() throws Exception {
        String a = uniqueName(), b = uniqueName(), c = uniqueName();
        String ta = register(a), tb = register(b), tc = register(c);
        play(ta, 5_000_001);
        play(ta, 5_000_000);
        play(tb, 5_000_003);
        play(tc, 5_000_002);

        String body = mvc.perform(get("/api/ranking?limit=100").header("Authorization", "Bearer " + ta))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode rank = json.readTree(body);
        assertEquals(b, rank.get(0).get("username").asText());
        assertEquals(5_000_003, rank.get(0).get("bestScore").asInt());
        assertEquals(1, rank.get(0).get("position").asInt());
        assertEquals(c, rank.get(1).get("username").asText());
        assertEquals(a, rank.get(2).get("username").asText());
        assertEquals(5_000_001, rank.get(2).get("bestScore").asInt());

        mvc.perform(get("/api/ranking?limit=1").header("Authorization", "Bearer " + ta))
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/ranking?limit=101").header("Authorization", "Bearer " + ta))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rotaInexistenteSegueFormatoPadrao() throws Exception {
        mvc.perform(get("/api/nao-existe")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404)).andExpect(jsonPath("$.path").exists());
    }
}
