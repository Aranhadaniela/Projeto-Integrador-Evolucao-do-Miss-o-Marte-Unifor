package com.marte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.marte.api.ApiClientException;
import java.util.concurrent.CompletableFuture;

/**
 * Tela de login/registro por teclado. As chamadas a API sao assincronas: a thread de render nunca
 * espera a rede, e o resultado volta por Gdx.app.postRunnable. Convidado entra sem servidor.
 */
public class LoginScreen extends ScreenAdapter {

    private static final int MAX_USUARIO = 20;
    private static final int MAX_SENHA = 72;

    private final MissaoMarteGame game;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(960, 640, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();

    private final StringBuilder usuario = new StringBuilder();
    private final StringBuilder senha = new StringBuilder();
    private static final int FOCO_USUARIO = 0;
    private static final int FOCO_SENHA = 1;
    private static final int FOCO_MODO = 2;
    private int foco = FOCO_USUARIO;
    private boolean modoRegistro;
    private boolean ocupado;
    private String mensagem = "Entre, registre-se ou jogue como convidado.";
    private boolean mensagemDeErro;

    public LoginScreen(MissaoMarteGame game) {
        this.game = game;
        this.font.getData().setScale(1.3f);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                return aoPressionar(keycode);
            }

            @Override
            public boolean keyTyped(char c) {
                return aoDigitar(c);
            }
        });
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    private void tratarToque() {
        // Em celular nao ha teclado fisico: um toque entra como convidado.
        if (Gdx.app.getType() == com.badlogic.gdx.Application.ApplicationType.Android
                && Gdx.input.justTouched() && !ocupado) {
            game.iniciarJogo();
        }
    }

    private boolean aoPressionar(int keycode) {
        if (ocupado) return true;
        switch (keycode) {
            case Input.Keys.TAB:
            case Input.Keys.DOWN:
                foco = (foco + 1) % 3;
                return true;
            case Input.Keys.UP:
                foco = (foco + 2) % 3;
                return true;
            case Input.Keys.F1:
            case Input.Keys.F2:
                alternarModo();
                return true;
            case Input.Keys.ENTER:
                if (foco == FOCO_MODO) alternarModo();
                else enviar();
                return true;
            case Input.Keys.ESCAPE:
                game.iniciarJogo();
                return true;
            default:
                return false;
        }
    }

    private void alternarModo() {
        modoRegistro = !modoRegistro;
        mensagem = modoRegistro ? "Modo cadastro." : "Modo entrar.";
        mensagemDeErro = false;
    }

    private boolean aoDigitar(char c) {
        if (ocupado) return true;
        if (foco == FOCO_MODO) {
            if (c == ' ') alternarModo();
            return true;
        }
        boolean focoNaSenha = foco == FOCO_SENHA;
        StringBuilder campo = focoNaSenha ? senha : usuario;
        if (c == '\b') {
            if (campo.length() > 0) campo.setLength(campo.length() - 1);
            return true;
        }
        int max = focoNaSenha ? MAX_SENHA : MAX_USUARIO;
        if (c >= 32 && c < 127 && campo.length() < max) {
            campo.append(c);
            return true;
        }
        return false;
    }

    private void enviar() {
        if (usuario.length() == 0 || senha.length() == 0) {
            definirMensagem("Preencha usuario e senha.", true);
            return;
        }
        ocupado = true;
        definirMensagem("Conectando ao servidor...", false);

        String u = usuario.toString();
        String p = senha.toString();
        CompletableFuture<Void> chamada;
        try {
            chamada = modoRegistro ? game.getApi().register(u, p) : game.getApi().login(u, p);
        } catch (RuntimeException e) {
            terminarComErro(e);
            return;
        }
        chamada.whenComplete((ok, erro) -> Gdx.app.postRunnable(() -> {
            senha.setLength(0);
            if (erro == null) {
                game.iniciarJogo();
            } else {
                terminarComErro(erro);
            }
        }));
    }

    private void terminarComErro(Throwable erro) {
        ocupado = false;
        senha.setLength(0);
        Throwable causa = erro;
        while (causa.getCause() != null && !(causa instanceof ApiClientException)) {
            causa = causa.getCause();
        }
        String texto;
        if (causa instanceof ApiClientException a && a.status() == 0) {
            texto = "Servidor indisponivel. Voce pode jogar como convidado (ESC).";
        } else {
            texto = causa.getMessage() != null ? causa.getMessage() : "Falha na operacao.";
        }
        definirMensagem(texto, true);
    }

    private void definirMensagem(String texto, boolean erro) {
        this.mensagem = texto;
        this.mensagemDeErro = erro;
    }

    @Override
    public void render(float delta) {
        tratarToque();
        Gdx.gl.glClearColor(0.05f, 0.07f, 0.13f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        font.setColor(Color.GOLD);
        font.draw(batch, "MISSAO MARTE - " + (modoRegistro ? "CADASTRO" : "ENTRAR"), 280f, 520f);

        font.setColor(foco == FOCO_USUARIO ? Color.WHITE : Color.LIGHT_GRAY);
        font.draw(batch, "Usuario: " + usuario + (foco == FOCO_USUARIO && !ocupado ? "_" : ""), 280f, 440f);

        font.setColor(foco == FOCO_SENHA ? Color.WHITE : Color.LIGHT_GRAY);
        font.draw(batch, "Senha:   " + "*".repeat(senha.length()) + (foco == FOCO_SENHA && !ocupado ? "_" : ""),
                280f, 390f);

        font.setColor(foco == FOCO_MODO ? Color.GOLD : Color.LIGHT_GRAY);
        font.draw(batch, (foco == FOCO_MODO ? "> " : "  ") + "[ "
                + (modoRegistro ? "CADASTRAR" : "ENTRAR") + " ]  (ENTER ou espaco troca)", 280f, 350f);

        font.setColor(mensagemDeErro ? Color.SCARLET : Color.CYAN);
        font.draw(batch, mensagem, 280f, 300f);

        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "TAB: proximo campo | ENTER: confirmar | no item [ENTRAR]: ENTER troca para CADASTRAR", 180f, 120f);
        font.draw(batch, "ESC (ou toque, no Android): jogar como convidado (ranking local)", 180f, 90f);

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
