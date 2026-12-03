package com.marte.application;

import com.marte.api.MarteApi;
import com.marte.api.RankingEntry;
import com.marte.api.Session;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * Estado do ranking global exibido na tela. Busca assincrona; o resultado volta pelo executor da
 * thread do jogo, entao a UI so le {@link #entradas()} e {@link #status()}. O ranking global e publico:
 * convidados tambem o veem (so nao aparecem nele). Sem libGDX.
 */
public class RankingGlobal {

    private final MarteApi api;
    private final Session session;
    private final Executor threadDoJogo;

    private volatile List<RankingEntry> entradas;
    private volatile String status = "";

    public RankingGlobal(MarteApi api, Session session, Executor threadDoJogo) {
        this.api = api;
        this.session = session;
        this.threadDoJogo = threadDoJogo;
    }

    public void carregar(int limite) {
        status = "Carregando ranking global...";
        try {
            api.ranking(limite).whenComplete((lista, erro) -> threadDoJogo.execute(() -> {
                if (erro == null) {
                    entradas = lista;
                    status = lista.isEmpty() ? "Ranking global vazio." : "";
                } else {
                    indisponivel();
                }
            }));
        } catch (RuntimeException e) {
            indisponivel();
        }
    }

    private void indisponivel() {
        entradas = null;
        status = "Ranking global indisponivel (servidor desligado?).";
    }

    /** Dica para o convidado: o ranking e publico, mas so entra nele quem joga logado. */
    public String dicaParaConvidado() {
        return session.isLoggedIn() ? "" : "Para aparecer aqui, entre com uma conta (MENU).";
    }

    /** Linhas do ranking, ou null se ainda nao ha dados. */
    public List<RankingEntry> entradas() { return entradas; }

    public String status() { return status; }
}
