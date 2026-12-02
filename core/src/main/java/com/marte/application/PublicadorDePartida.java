package com.marte.application;

import com.marte.api.ApiClientException;
import com.marte.api.MarteApi;
import com.marte.api.Session;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;

/**
 * Registra o resultado de uma partida terminada: sempre no ranking local (comportamento da
 * versao-base, vale para convidado e logado) e, se ha sessao, tambem no servidor. O envio e
 * assincrono; quem chama deve devolver o resultado a thread de render antes de tocar na UI.
 * Nao depende de libGDX.
 */
public class PublicadorDePartida {

    public static final String PILOTO_CONVIDADO = "Convidado";

    public enum Envio { NAO_LOGADO, ENVIADO, FALHOU }

    public record Resultado(boolean rankingLocalGravado, Envio envio, String mensagemErro) {}

    private final Ranking rankingLocal;
    private final MarteApi api;
    private final Session session;

    public PublicadorDePartida(Ranking rankingLocal, MarteApi api, Session session) {
        this.rankingLocal = rankingLocal;
        this.api = api;
        this.session = session;
    }

    public CompletableFuture<Resultado> publicar(int pontuacao, long duracaoSegundos) {
        int score = Math.max(0, pontuacao);
        boolean logado = session.isLoggedIn();
        String piloto = logado ? session.username() : PILOTO_CONVIDADO;

        boolean local = gravarLocal(piloto, pontuacao);
        if (!logado) {
            return CompletableFuture.completedFuture(new Resultado(local, Envio.NAO_LOGADO, null));
        }

        CompletableFuture<Resultado> futuro = new CompletableFuture<>();
        try {
            api.submitMatch(score, Math.max(0, duracaoSegundos)).whenComplete((registro, erro) -> {
                if (erro == null) {
                    futuro.complete(new Resultado(local, Envio.ENVIADO, null));
                } else {
                    futuro.complete(new Resultado(local, Envio.FALHOU, mensagem(erro)));
                }
            });
        } catch (RuntimeException e) {
            futuro.complete(new Resultado(local, Envio.FALHOU, mensagem(e)));
        }
        return futuro;
    }

    private boolean gravarLocal(String piloto, int pontuacao) {
        try {
            rankingLocal.adicionar(piloto, pontuacao);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static String mensagem(Throwable erro) {
        Throwable causa = erro;
        while (causa.getCause() != null && !(causa instanceof ApiClientException)) {
            causa = causa.getCause();
        }
        if (causa instanceof ApiClientException a && a.status() == 401) {
            return "sessao expirada, entre novamente";
        }
        if (causa instanceof ApiClientException a && a.status() == 0) {
            return "servidor indisponivel";
        }
        return causa.getMessage() != null ? causa.getMessage() : "falha ao enviar";
    }
}
