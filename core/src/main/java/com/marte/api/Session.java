package com.marte.api;

/** Sessao em memoria (o token nunca e gravado em disco nem logado). Sem sessao = modo convidado. */
public final class Session {
    private volatile String token;
    private volatile String username;

    public void start(String token, String username) {
        this.token = token;
        this.username = username;
    }

    public void end() {
        this.token = null;
        this.username = null;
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
