package com.marte.api;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Contrato do cliente com o servidor. Todas as chamadas sao assincronas: nunca bloqueiam a thread
 * de renderizacao. Falhas completam o future com ApiClientException. O codigo de UI deve devolver o
 * resultado a thread do jogo (ex.: Gdx.app.postRunnable) antes de tocar em objetos graficos.
 */
public interface MarteApi {
    CompletableFuture<Void> register(String username, String password);
    CompletableFuture<Void> login(String username, String password);
    void logout();
    CompletableFuture<MatchRecord> submitMatch(int score, long durationSeconds);
    CompletableFuture<List<MatchRecord>> myMatches(int limit);
    CompletableFuture<List<RankingEntry>> ranking(int limit);

    /** Se o servidor responde ao health check. Nunca falha: sem resposta completa com {@code false}. */
    default CompletableFuture<Boolean> servidorOnline() {
        return CompletableFuture.completedFuture(false);
    }
}
