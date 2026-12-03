package com.marte.application;

import static org.junit.jupiter.api.Assertions.*;

import com.marte.api.ApiClientException;
import com.marte.api.MarteApi;
import com.marte.api.MatchRecord;
import com.marte.api.RankingEntry;
import com.marte.api.Session;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;

class RankingGlobalTest {

    static class Api implements MarteApi {
        CompletableFuture<List<RankingEntry>> resposta = new CompletableFuture<>();
        int chamadas;
        @Override public CompletableFuture<Void> register(String u, String p) { return null; }
        @Override public CompletableFuture<Void> login(String u, String p) { return null; }
        @Override public void logout() {}
        @Override public CompletableFuture<MatchRecord> submitMatch(int s, long d) { return null; }
        @Override public CompletableFuture<List<MatchRecord>> myMatches(int l) { return null; }
        @Override public CompletableFuture<List<RankingEntry>> ranking(int l) { chamadas++; return resposta; }
    }

    private Session logada() {
        Session s = new Session();
        s.start("t", "ana");
        return s;
    }

    @Test
    void convidadoTambemVeORankingGlobal() {
        Api api = new Api();
        RankingGlobal r = new RankingGlobal(api, new Session(), Runnable::run);

        r.carregar(5);
        api.resposta.complete(List.of(new RankingEntry(1, "ana", 90)));

        assertEquals(1, api.chamadas);
        assertEquals(1, r.entradas().size());
        assertEquals("Para aparecer aqui, entre com uma conta (MENU).", r.dicaParaConvidado());
        assertEquals("", new RankingGlobal(api, logada(), Runnable::run).dicaParaConvidado());
    }

    @Test
    void sucessoPublicaAsEntradas() {
        Api api = new Api();
        RankingGlobal r = new RankingGlobal(api, logada(), Runnable::run);

        r.carregar(5);
        assertEquals("Carregando ranking global...", r.status());
        api.resposta.complete(List.of(new RankingEntry(1, "ana", 90)));

        assertEquals(1, r.entradas().size());
        assertEquals("", r.status());
    }

    @Test
    void falhaMostraIndisponivel() {
        Api api = new Api();
        RankingGlobal r = new RankingGlobal(api, logada(), Runnable::run);

        r.carregar(5);
        api.resposta.completeExceptionally(new ApiClientException(0, "x"));

        assertNull(r.entradas());
        assertEquals("Ranking global indisponivel (servidor desligado?).", r.status());
    }
}
