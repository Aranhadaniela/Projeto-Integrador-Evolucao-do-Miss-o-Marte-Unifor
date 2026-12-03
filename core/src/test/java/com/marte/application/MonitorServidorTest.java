package com.marte.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.marte.api.MarteApi;
import com.marte.api.MatchRecord;
import com.marte.api.RankingEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;

class MonitorServidorTest {

    /** API falsa: cada verificacao fica pendente ate o teste responder. */
    static class Api implements MarteApi {
        final List<CompletableFuture<Boolean>> pedidos = new ArrayList<>();
        @Override public CompletableFuture<Void> register(String u, String p) { return null; }
        @Override public CompletableFuture<Void> login(String u, String p) { return null; }
        @Override public void logout() {}
        @Override public CompletableFuture<MatchRecord> submitMatch(int s, long d) { return null; }
        @Override public CompletableFuture<List<MatchRecord>> myMatches(int l) { return null; }
        @Override public CompletableFuture<List<RankingEntry>> ranking(int l) { return null; }
        @Override public CompletableFuture<Boolean> servidorOnline() {
            CompletableFuture<Boolean> f = new CompletableFuture<>();
            pedidos.add(f);
            return f;
        }
    }

    @Test
    void mostraOnlineOuOfflineConformeAResposta() {
        Api api = new Api();
        MonitorServidor m = new MonitorServidor(() -> api, Runnable::run);
        m.verificarAgora();
        assertEquals(MonitorServidor.Estado.VERIFICANDO, m.estado());
        api.pedidos.get(0).complete(true);
        assertEquals(MonitorServidor.Estado.ONLINE, m.estado());

        m.verificarAgora();
        assertEquals(MonitorServidor.Estado.ONLINE, m.estado(), "continua online enquanto confere de novo");
        api.pedidos.get(1).complete(false);
        assertEquals(MonitorServidor.Estado.OFFLINE, m.estado());
    }

    @Test
    void perguntaDeNovoSoDepoisDoIntervaloENaoDuranteOLogin() {
        Api api = new Api();
        MonitorServidor m = new MonitorServidor(() -> api, Runnable::run);
        m.atualizar(0f, false);
        assertEquals(1, api.pedidos.size());
        m.atualizar(MonitorServidor.INTERVALO - 0.1f, false);
        assertEquals(1, api.pedidos.size());
        m.atualizar(0.2f, true);
        assertEquals(1, api.pedidos.size(), "pausado durante o login");
        m.atualizar(0f, false);
        assertEquals(2, api.pedidos.size());
    }

    @Test
    void respostaDeEnderecoAntigoEhDescartada() {
        Api api = new Api();
        MonitorServidor m = new MonitorServidor(() -> api, Runnable::run);
        m.verificarAgora();
        m.enderecoMudou();
        api.pedidos.get(0).complete(true);  // resposta atrasada do endereco anterior
        assertEquals(MonitorServidor.Estado.VERIFICANDO, m.estado());
        api.pedidos.get(1).complete(false);
        assertEquals(MonitorServidor.Estado.OFFLINE, m.estado());
    }
}
