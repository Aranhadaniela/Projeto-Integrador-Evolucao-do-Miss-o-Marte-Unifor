package com.marte.api;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Sessao em memoria (o token nunca e gravado em disco nem logado). Sem sessao = modo convidado.
 *
 * <p>Observer: quem precisa reagir a uma sessao recusada pelo servidor (a tela, para avisar o jogador)
 * se inscreve com {@link #aoExpirar(Runnable)}; quem detecta o 401 (a {@link HttpMarteApi}) so chama
 * {@link #expirar()} e nao conhece a interface grafica.
 */
public final class Session {
    private volatile String token;
    private volatile String username;
    private final List<Runnable> ouvintesDeExpiracao = new CopyOnWriteArrayList<>();

    public void start(String token, String username) {
        this.token = token;
        this.username = username;
    }

    public void end() {
        this.token = null;
        this.username = null;
    }

    /**
     * O servidor recusou o token (401): encerra a sessao e avisa os ouvintes uma unica vez. Sem sessao
     * aberta nao faz nada (dois 401 seguidos geram um so aviso).
     */
    public void expirar() {
        synchronized (this) {
            if (token == null) return;
            end();
        }
        for (Runnable r : ouvintesDeExpiracao) r.run();
    }

    /** Inscreve um ouvinte; pode ser chamado de qualquer thread (quem trata a UI deve repassar a ela). */
    public void aoExpirar(Runnable ouvinte) {
        ouvintesDeExpiracao.add(ouvinte);
    }

    public void removerOuvinte(Runnable ouvinte) {
        ouvintesDeExpiracao.remove(ouvinte);
    }

    public boolean isLoggedIn() {
        return token != null;
    }

    public String token() {
        return token;
    }

    public String username() {
        return username;
    }
}
