package com.marte.gdx;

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
import com.marte.plataforma.Plataforma;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Ponto de entrada libGDX. Compoe os servicos (API, sessao, ranking local) e controla a troca de
 * telas, liberando os recursos da tela anterior. As regras do jogo continuam em core.application.
 */
public class MissaoMarteGame extends Game {

    private final Plataforma plataforma;
    private Session session;
    private MarteApi api;
    private Ranking ranking;
    private PublicadorDePartida publicador;
    private RecursosVisuais recursos;
    private String urlServidor;

    public MissaoMarteGame(Plataforma plataforma) {
        this.plataforma = plataforma;
    }

    @Override
    public void create() {
        Path base = plataforma.diretorioBase();
        String url = ConfigServidor.resolverUrl(System.getenv(), base.resolve("marte-client.properties"),
                plataforma.urlPadraoServidor());

        this.session = new Session();
        this.urlServidor = url;
        this.api = new HttpMarteApi(url, session);
        try {
            this.ranking = new Ranking(base.resolve("ranking.json"));
        } catch (IOException e) {
            throw new GdxRuntimeException("Erro ao acessar o ranking local: " + e.getMessage(), e);
        }
        this.publicador = new PublicadorDePartida(ranking, api, session);
        // Texturas e fontes criadas uma unica vez e compartilhadas pelas telas.
        this.recursos = new RecursosVisuais();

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

    /**
     * Troca o endereco do servidor pela tela inicial (sem recompilar nem usar adb): grava em
     * marte-client.properties e recria a API. Devolve false se o endereco for invalido.
     */
    public boolean trocarServidor(String digitado) {
        String url = ConfigServidor.normalizarUrl(digitado);
        if (url == null) return false;
        try {
            ConfigServidor.salvarUrl(plataforma.diretorioBase().resolve("marte-client.properties"), url);
        } catch (IOException e) {
            Gdx.app.error("MissaoMarte", "Nao foi possivel salvar o endereco do servidor", e);
        }
        api.logout();
        this.urlServidor = url;
        this.api = new HttpMarteApi(url, session);
        this.publicador = new PublicadorDePartida(ranking, api, session);
        return true;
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
        if (recursos != null) recursos.dispose();
    }

    public Plataforma getPlataforma() { return plataforma; }
    public MarteApi getApi() { return api; }
    public Session getSession() { return session; }
    public Ranking getRanking() { return ranking; }
    public PublicadorDePartida getPublicador() { return publicador; }
    public RecursosVisuais getRecursos() { return recursos; }
    public String getUrlServidor() { return urlServidor; }
}
