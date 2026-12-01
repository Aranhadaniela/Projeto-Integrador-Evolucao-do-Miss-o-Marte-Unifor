package com.marte.gdx;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.marte.api.HttpMarteApi;
import com.marte.api.MarteApi;
import com.marte.api.Session;
import com.marte.application.PublicadorDePartida;
import com.marte.application.Ranking;
import com.marte.domain.Dificuldade;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Ponto de entrada libGDX. Compoe os servicos (API, sessao, ranking local) e controla a troca de
 * telas, liberando os recursos da tela anterior. As regras do jogo continuam em core.application.
 */
public class MissaoMarteGame extends Game {

    static final String URL_PADRAO = "http://localhost:8080";

    private Session session;
    private MarteApi api;
    private Ranking ranking;
    private PublicadorDePartida publicador;

    @Override
    public void create() {
        String url = System.getenv("MARTE_SERVER_URL");
        if (url == null || url.isBlank()) url = URL_PADRAO;

        this.session = new Session();
        this.api = new HttpMarteApi(url, session);
        try {
            this.ranking = new Ranking(Path.of("ranking.json"));
        } catch (IOException e) {
            throw new GdxRuntimeException("Erro ao acessar o ranking local: " + e.getMessage(), e);
        }
        this.publicador = new PublicadorDePartida(ranking, api, session);

        trocarTela(new LoginScreen(this));
    }

    /** Entra no jogo, como convidado ou com a sessao ja iniciada. */
    public void iniciarJogo() {
        trocarTela(new GameScreen(this, Dificuldade.MEDIO, 5));
    }

    /** Encerra a sessao (se houver) e volta para a tela de login. */
    public void voltarAoLogin() {
        api.logout();
        trocarTela(new LoginScreen(this));
    }

    private void trocarTela(Screen nova) {
        Screen antiga = getScreen();
        setScreen(nova);
        if (antiga != null) antiga.dispose();
    }

    @Override
    public void dispose() {
        Screen atual = getScreen();
        super.dispose();
        if (atual != null) atual.dispose();
    }

    public MarteApi getApi() { return api; }
    public Session getSession() { return session; }
    public Ranking getRanking() { return ranking; }
    public PublicadorDePartida getPublicador() { return publicador; }
}
