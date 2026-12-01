package com.marte.gdx;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.marte.api.ConfigServidor;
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

    private Session session;
    private MarteApi api;
    private Ranking ranking;
    private PublicadorDePartida publicador;

    @Override
    public void create() {
        // No Android o diretorio de trabalho nao e gravavel: usa o armazenamento local do app, e o
        // padrao aponta para o computador host do emulador (10.0.2.2).
        boolean android = Gdx.app.getType() == Application.ApplicationType.Android;
        Path base = android ? Path.of(Gdx.files.getLocalStoragePath()) : Path.of(".");
        String url = ConfigServidor.resolverUrl(System.getenv(), base.resolve("marte-client.properties"),
                android ? "http://10.0.2.2:8080" : ConfigServidor.URL_PADRAO);

        this.session = new Session();
        this.api = new HttpMarteApi(url, session);
        try {
            this.ranking = new Ranking(base.resolve("ranking.json"));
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
        // Libera a tela anterior fora do callback de entrada, no proximo ciclo do render.
        if (antiga != null) Gdx.app.postRunnable(antiga::dispose);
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
