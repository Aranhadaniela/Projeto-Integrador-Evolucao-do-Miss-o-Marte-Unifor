package com.marte.application;

import static org.junit.jupiter.api.Assertions.*;

import com.marte.api.ApiClientException;
import com.marte.api.MarteApi;
import com.marte.api.MatchRecord;
import com.marte.api.RankingEntry;
import com.marte.api.Session;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PublicadorDePartidaTest {

    @TempDir Path dir;

    /** API falsa: conta chamadas e devolve o futuro configurado. */
    static class ApiFalsa implements MarteApi {
        final AtomicInteger envios = new AtomicInteger();
        int ultimoScore = -1;
        CompletableFuture<MatchRecord> resposta;

        @Override public CompletableFuture<Void> register(String u, String p) { return null; }
        @Override public CompletableFuture<Void> login(String u, String p) { return null; }
        @Override public void logout() {}
        @Override public CompletableFuture<MatchRecord> submitMatch(int score, long duracao) {
            envios.incrementAndGet();
            ultimoScore = score;
            return resposta;
        }
        @Override public CompletableFuture<List<MatchRecord>> myMatches(int limit) { return null; }
        @Override public CompletableFuture<List<RankingEntry>> ranking(int limit) { return null; }
    }

    private Ranking ranking() throws IOException {
        return new Ranking(dir.resolve("ranking.json"));
    }

    @Test
    void convidadoGravaSoNoRankingLocalENaoChamaServidor() throws Exception {
        ApiFalsa api = new ApiFalsa();
        Ranking ranking = ranking();
        PublicadorDePartida p = new PublicadorDePartida(ranking, api, new Session());

        var r = p.publicar(40, 12).get();

        assertEquals(PublicadorDePartida.Envio.NAO_LOGADO, r.envio());
        assertTrue(r.rankingLocalGravado());
        assertEquals(0, api.envios.get());
        assertEquals("Convidado", ranking.getResultados().get(0).piloto());
        assertEquals(40, ranking.getResultados().get(0).pontuacao());
    }

    @Test
    void logadoGravaLocalComNomeDoUsuarioEEnviaAoServidor() throws Exception {
        ApiFalsa api = new ApiFalsa();
        api.resposta = CompletableFuture.completedFuture(new MatchRecord(1, 55, 9, "t"));
        Session s = new Session();
        s.start("tok", "ana");
        Ranking ranking = ranking();

        var r = new PublicadorDePartida(ranking, api, s).publicar(55, 9).get();

        assertEquals(PublicadorDePartida.Envio.ENVIADO, r.envio());
        assertEquals(1, api.envios.get());
        assertEquals(55, api.ultimoScore);
        assertEquals("ana", ranking.getResultados().get(0).piloto());
    }

    @Test
    void falhaDoServidorNaoPerdeOResultadoLocal() throws Exception {
        ApiFalsa api = new ApiFalsa();
        api.resposta = CompletableFuture.failedFuture(new ApiClientException(0, "rede"));
        Session s = new Session();
        s.start("tok", "ana");
        Ranking ranking = ranking();

        var r = new PublicadorDePartida(ranking, api, s).publicar(30, 5).get();

        assertEquals(PublicadorDePartida.Envio.FALHOU, r.envio());
        assertEquals("servidor indisponivel", r.mensagemErro());
        assertTrue(r.rankingLocalGravado());
        assertEquals(1, ranking.getResultados().size());
    }

    @Test
    void tokenExpiradoGeraMensagemClara() throws Exception {
        ApiFalsa api = new ApiFalsa();
        api.resposta = CompletableFuture.failedFuture(new ApiClientException(401, "x"));
        Session s = new Session();
        s.start("tok", "ana");

        var r = new PublicadorDePartida(ranking(), api, s).publicar(30, 5).get();

        assertEquals(PublicadorDePartida.Envio.FALHOU, r.envio());
        assertTrue(r.mensagemErro().contains("expirada"));
    }

    @Test
    void pontuacaoNegativaNaoEEnviadaAoServidor() throws Exception {
        ApiFalsa api = new ApiFalsa();
        api.resposta = CompletableFuture.completedFuture(new MatchRecord(1, 0, 1, "t"));
        Session s = new Session();
        s.start("tok", "ana");

        new PublicadorDePartida(ranking(), api, s).publicar(-3, 1).get();

        assertEquals(0, api.ultimoScore);
    }
}
