package com.marte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.marte.api.ApiClientException;
import com.marte.input.MapeadorToqueLogin;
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

    private final Texture caixa = criarCaixa();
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

    private static Texture criarCaixa() {
        Pixmap pm = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    /** Toque (celular) ou clique (desktop) nos campos e botoes, traduzido por {@link MapeadorToqueLogin}. */
    private void tratarToque() {
        if (ocupado || !Gdx.input.justTouched()) return;
        Vector3 p = camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0),
                viewport.getScreenX(), viewport.getScreenY(),
                viewport.getScreenWidth(), viewport.getScreenHeight());
        switch (MapeadorToqueLogin.mapear(p.x, p.y)) {
            case USUARIO:
                foco = FOCO_USUARIO;
                pedirTexto("Usuario", usuario, false, MAX_USUARIO);
                break;
            case SENHA:
                foco = FOCO_SENHA;
                pedirTexto("Senha", senha, true, MAX_SENHA);
                break;
            case CONFIRMAR:
                enviar();
                break;
            case ALTERNAR_MODO:
                alternarModo();
                break;
            case CONVIDADO:
                game.iniciarJogo();
                break;
            default:
                break;
        }
    }

    private void pedirTexto(String titulo, StringBuilder campo, boolean senhaOculta, int max) {
        if (!game.getPlataforma().usaTecladoVirtual()) return; // no desktop digita-se pelo teclado fisico
        game.getPlataforma().entradaDeTexto().pedir(titulo, senhaOculta ? "" : campo.toString(), senhaOculta, texto -> {
            campo.setLength(0);
            for (char c : texto.toCharArray()) {
                if (c >= 32 && c < 127 && campo.length() < max) campo.append(c);
            }
        });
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

        for (MapeadorToqueLogin.Area a : MapeadorToqueLogin.areas()) {
            boolean campo = a.alvo() == MapeadorToqueLogin.Alvo.USUARIO || a.alvo() == MapeadorToqueLogin.Alvo.SENHA;
            boolean focado = (a.alvo() == MapeadorToqueLogin.Alvo.USUARIO && foco == FOCO_USUARIO)
                    || (a.alvo() == MapeadorToqueLogin.Alvo.SENHA && foco == FOCO_SENHA);
            batch.setColor(focado ? 0.35f : 0.20f, focado ? 0.45f : 0.25f, focado ? 0.75f : 0.40f, campo ? 0.55f : 0.80f);
            batch.draw(caixa, a.x(), a.y(), a.largura(), a.altura());
        }
        batch.setColor(Color.WHITE);

        font.setColor(Color.WHITE);
        font.draw(batch, "Usuario: " + usuario + (foco == FOCO_USUARIO && !ocupado ? "_" : ""), 292f, 440f);
        font.draw(batch, "Senha:   " + "*".repeat(senha.length()) + (foco == FOCO_SENHA && !ocupado ? "_" : ""),
                292f, 380f);
        font.setColor(Color.GOLD);
        font.draw(batch, modoRegistro ? "CADASTRAR" : "ENTRAR", 330f, 311f);
        font.draw(batch, modoRegistro ? "Ja tenho conta" : "Criar conta", 520f, 311f);
        font.setColor(Color.WHITE);
        font.draw(batch, "Jogar como convidado", 380f, 241f);

        font.setColor(mensagemDeErro ? Color.SCARLET : Color.CYAN);
        font.draw(batch, mensagem, 280f, 180f);

        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, game.getPlataforma().usaTecladoVirtual()
                ? "Toque em um campo para digitar. Convidado usa o ranking local."
                : "Clique nos campos/botoes ou use TAB, ENTER (confirmar) e ESC (convidado).", 180f, 100f);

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
        caixa.dispose();
    }
}
