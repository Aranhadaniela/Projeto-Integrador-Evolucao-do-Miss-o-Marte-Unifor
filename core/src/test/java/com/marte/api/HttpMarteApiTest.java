package com.marte.api;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class HttpMarteApiTest {

    private HttpServer server;
    private HttpMarteApi api;
    private Session session;
    private final AtomicReference<String> lastAuthHeader = new AtomicReference<>();
    private final AtomicReference<String> lastBody = new AtomicReference<>();

    private void reply(com.sun.net.httpserver.HttpExchange ex, int status, String json) throws IOException {
        byte[] b = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(status, b.length);
        ex.getResponseBody().write(b);
        ex.close();
    }

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/auth/login", ex -> {
            lastBody.set(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            if (lastBody.get().contains("\"errada\"")) {
                reply(ex, 401, "{\"status\":401,\"message\":\"usuario ou senha invalidos\"}");
            } else {
                reply(ex, 200, "{\"token\":\"tok-123\",\"username\":\"ana\"}");
            }
        });
        server.createContext("/api/matches/me", ex -> {
            lastAuthHeader.set(ex.getRequestHeaders().getFirst("Authorization"));
            reply(ex, 200, "[{\"id\":2,\"score\":9,\"durationSeconds\":3,\"playedAt\":\"2026-01-01T00:00:00Z\"}]");
        });
        server.createContext("/api/matches", ex -> {
            lastAuthHeader.set(ex.getRequestHeaders().getFirst("Authorization"));
            lastBody.set(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            reply(ex, 201, "{\"id\":1,\"score\":50,\"durationSeconds\":20,\"playedAt\":\"2026-01-01T00:00:00Z\"}");
        });
        server.createContext("/api/ranking", ex -> reply(ex, 200,
                "[{\"position\":1,\"username\":\"ana\",\"bestScore\":50},{\"position\":2,\"username\":\"bia\",\"bestScore\":40}]"));
        server.start();
        session = new Session();
        api = new HttpMarteApi("http://127.0.0.1:" + server.getAddress().getPort() + "/", session);
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private static <T> T await(CompletableFuture<T> f) throws Exception {
        return f.get(5, TimeUnit.SECONDS);
    }

    @Test
    void loginGuardaTokenNaSessaoEEscapaCaracteresNoJson() throws Exception {
        await(api.login("ana", "se\"nha\\1"));
        assertTrue(session.isLoggedIn());
        assertEquals("ana", session.username());
        assertEquals("tok-123", session.token());
        assertTrue(lastBody.get().contains("se\\\"nha\\\\1"));
    }

    @Test
    void erroDoServidorViraApiClientExceptionComMensagem() {
        var ex = assertThrows(ExecutionException.class, () -> await(api.login("ana", "errada")));
        var cause = (ApiClientException) ex.getCause();
        assertEquals(401, cause.status());
        assertEquals("usuario ou senha invalidos", cause.getMessage());
        assertFalse(session.isLoggedIn());
    }

    @Test
    void enviaPartidaComBearerToken() throws Exception {
        session.start("tok-123", "ana");
        MatchRecord m = await(api.submitMatch(50, 20));
        assertEquals("Bearer tok-123", lastAuthHeader.get());
        assertEquals(50, m.score());
        assertTrue(lastBody.get().contains("\"score\":50"));
    }

    @Test
    void historicoERankingSaoConvertidos() throws Exception {
        session.start("tok-123", "ana");
        assertEquals(1, await(api.myMatches(10)).size());
        List<RankingEntry> r = await(api.ranking(10));
        assertEquals(new RankingEntry(1, "ana", 50), r.get(0));
        assertEquals(2, r.size());
    }

    @Test
    void modoConvidadoNaoEnviaTokenEFalhaSemTravar() throws Exception {
        await(api.myMatches(5));
        assertNull(lastAuthHeader.get());
    }

    @Test
    void chamadaNaoBloqueiaAThreadQueChama() throws Exception {
        CountDownGate gate = new CountDownGate();
        server.removeContext("/api/ranking");
        server.createContext("/api/ranking", ex -> {
            try { gate.latch.await(3, TimeUnit.SECONDS); } catch (InterruptedException ignored) { }
            reply(ex, 200, "[]");
        });
        long t0 = System.nanoTime();
        CompletableFuture<List<RankingEntry>> f = api.ranking(5);
        long elapsedMs = (System.nanoTime() - t0) / 1_000_000;
        assertFalse(f.isDone());
        assertTrue(elapsedMs < 500, "a chamada deveria retornar imediatamente");
        gate.latch.countDown();
        assertTrue(await(f).isEmpty());
    }

    @Test
    void servidorForaDoArEhFalhaDeRedeComStatusZero() throws Exception {
        server.stop(0);
        var ex = assertThrows(ExecutionException.class, () -> await(api.ranking(5)));
        assertEquals(0, ((ApiClientException) ex.getCause()).status());
    }

    private void responderSempre401() {
        server.removeContext("/api/matches/me");
        server.removeContext("/api/matches");
        server.createContext("/api/matches", ex -> {
            ex.getRequestBody().readAllBytes();
            reply(ex, 401, "{\"status\":401,\"message\":\"token invalido ou expirado\"}");
        });
    }

    @Test
    void tokenRecusadoAoEnviarPartidaEncerraASessaoEAvisa() throws Exception {
        responderSempre401();
        session.start("tok-velho", "ana");
        java.util.concurrent.atomic.AtomicInteger avisos = new java.util.concurrent.atomic.AtomicInteger();
        session.aoExpirar(avisos::incrementAndGet);

        var ex = assertThrows(ExecutionException.class, () -> await(api.submitMatch(10, 5)));
        assertEquals(401, ((ApiClientException) ex.getCause()).status());
        assertFalse(session.isLoggedIn());
        assertEquals(1, avisos.get());
    }

    @Test
    void tokenRecusadoNoHistoricoTambemEncerraASessao() throws Exception {
        responderSempre401();
        session.start("tok-velho", "ana");
        java.util.concurrent.atomic.AtomicInteger avisos = new java.util.concurrent.atomic.AtomicInteger();
        session.aoExpirar(avisos::incrementAndGet);

        assertThrows(ExecutionException.class, () -> await(api.myMatches(5)));
        assertFalse(session.isLoggedIn());
        // Um segundo 401 (sessao ja encerrada) nao repete o aviso.
        assertThrows(ExecutionException.class, () -> await(api.myMatches(5)));
        assertEquals(1, avisos.get());
    }

    @Test
    void senhaErradaNoLoginNaoDisparaAvisoDeExpiracao() {
        java.util.concurrent.atomic.AtomicInteger avisos = new java.util.concurrent.atomic.AtomicInteger();
        session.aoExpirar(avisos::incrementAndGet);
        assertThrows(ExecutionException.class, () -> await(api.login("ana", "errada")));
        assertEquals(0, avisos.get());
    }

    private static class CountDownGate {
        final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
    }

    @Test
    void servidorOnlineQuandoHealthResponderUp() throws Exception {
        server.createContext("/actuator/health", ex -> reply(ex, 200, "{\"status\":\"UP\"}"));
        assertEquals(Boolean.TRUE, await(api.servidorOnline()));
    }

    @Test
    void servidorOfflineNaoLancaErro() throws Exception {
        HttpMarteApi desligado = new HttpMarteApi("http://127.0.0.1:1", new Session());
        assertEquals(Boolean.FALSE, await(desligado.servidorOnline()));
    }
}
