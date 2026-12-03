package com.marte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.marte.application.Credenciais;
import com.marte.application.MensagensPartida;
import com.marte.input.MapeadorToqueLogin;
import com.marte.visual.SpriteMarte;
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
    private final GlyphLayout layout = new GlyphLayout();
    private static final Color LARANJA = Color.valueOf("ff8a3d");
    private static final Color BORDA = Color.valueOf("c2552d");
    private static final Color PAINEL = new Color(0.05f, 0.03f, 0.09f, 0.78f);
    private float tempo;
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
        if (!new Credenciais(usuario.toString(), senha.toString()).completa()) {
            definirMensagem(MensagensPartida.credenciaisIncompletas(), true);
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
        String texto = MensagensPartida.erroDeLogin(erro);
        definirMensagem(texto, true);
    }

    private void definirMensagem(String texto, boolean erro) {
        this.mensagem = texto;
        this.mensagemDeErro = erro;
    }

    @Override
    public void render(float delta) {
        tratarToque();
        tempo += delta;
        Gdx.gl.glClearColor(0.04f, 0.02f, 0.07f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        RecursosVisuais rv = game.getRecursos();
        BitmapFont font = rv.fonte();
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        batch.draw(rv.fundo(), 0, 0, 960f, 640f);

        // Titulo com sombra e a nave flutuando ao lado.
        BitmapFont grande = rv.fonteGrande();
        String titulo = "MISSAO MARTE";
        layout.setText(grande, titulo);
        float tx = (960f - layout.width) / 2f;
        grande.setColor(0.2f, 0.05f, 0.05f, 1f);
        grande.draw(batch, titulo, tx + 3f, 593f);
        grande.setColor(LARANJA);
        grande.draw(batch, titulo, tx, 596f);
        float flutua = MathUtils.sin(tempo * 2f) * 6f;
        batch.draw(rv.sprite(SpriteMarte.CHAMA_A), tx - 70f, 545f + flutua, 52f, 52f);
        batch.draw(rv.sprite(SpriteMarte.NAVE), tx - 70f, 545f + flutua, 52f, 52f);
        font.setColor(Color.valueOf("ffd2b0"));
        String sub = "Resgate a tripulacao perdida em Marte e volte a base em seguranca";
        layout.setText(font, sub);
        font.draw(batch, sub, (960f - layout.width) / 2f, 520f);

        // Painel do formulario.
        caixa(260f, 160f, 440f, 330f, PAINEL, 1f);
        caixa(260f, 488f, 440f, 2f, BORDA, 1f);
        caixa(260f, 160f, 440f, 2f, BORDA, 1f);
        font.setColor(LARANJA);
        font.draw(batch, modoRegistro ? "CADASTRO DE PILOTO" : "ENTRAR NA MISSAO", 280f, 478f);

        for (MapeadorToqueLogin.Area a : MapeadorToqueLogin.areas()) {
            boolean campo = a.alvo() == MapeadorToqueLogin.Alvo.USUARIO || a.alvo() == MapeadorToqueLogin.Alvo.SENHA;
            boolean focado = (a.alvo() == MapeadorToqueLogin.Alvo.USUARIO && foco == FOCO_USUARIO)
                    || (a.alvo() == MapeadorToqueLogin.Alvo.SENHA && foco == FOCO_SENHA)
                    || (a.alvo() == MapeadorToqueLogin.Alvo.ALTERNAR_MODO && foco == FOCO_MODO);
            if (campo) {
                caixa(a.x(), a.y(), a.largura(), a.altura(), Color.BLACK, 0.55f);
            } else {
                caixa(a.x(), a.y(), a.largura(), a.altura(), BORDA, a.alvo() == MapeadorToqueLogin.Alvo.CONFIRMAR ? 0.9f : 0.45f);
            }
            if (focado) {
                caixa(a.x(), a.y(), a.largura(), 2f, Color.GOLD, 1f);
                caixa(a.x(), a.y() + a.altura() - 2f, a.largura(), 2f, Color.GOLD, 1f);
            }
        }

        boolean cursor = ((int) (tempo * 2f)) % 2 == 0 && !ocupado;
        font.setColor(Color.WHITE);
        font.draw(batch, "Usuario: " + usuario + (foco == FOCO_USUARIO && cursor ? "_" : ""), 292f, 440f);
        font.draw(batch, "Senha:   " + "*".repeat(senha.length()) + (foco == FOCO_SENHA && cursor ? "_" : ""),
                292f, 380f);
        centralizado(font, modoRegistro ? "CADASTRAR" : "ENTRAR", 280f, 195f, 311f, Color.WHITE);
        centralizado(font, modoRegistro ? "Ja tenho conta" : "Criar conta", 485f, 195f, 311f, Color.valueOf("ffd2b0"));
        centralizado(font, "Jogar como convidado (ranking local)", 280f, 400f, 241f, Color.valueOf("ffd2b0"));

        font.setColor(mensagemDeErro ? Color.SCARLET : Color.CYAN);
        layout.setText(font, mensagem);
        font.draw(batch, mensagem, (960f - layout.width) / 2f, 190f);

        // Tripulacao esperando resgate, no chao.
        SpriteMarte[] tripulacao = {SpriteMarte.ASTRONAUTA, SpriteMarte.ENGENHEIRO, SpriteMarte.PROFESSOR,
                SpriteMarte.ALIENIGENA, SpriteMarte.OVNI, SpriteMarte.DRONE};
        for (int i = 0; i < tripulacao.length; i++) {
            float pulo = Math.abs(MathUtils.sin(tempo * 3f + i)) * 6f;
            float x = i < 3 ? 70f + i * 56f : 680f + (i - 3) * 56f;
            batch.draw(rv.sprite(tripulacao[i]), x, 70f + pulo, 44f, 44f);
        }

        BitmapFont pequena = rv.fontePequena();
        pequena.setColor(Color.LIGHT_GRAY);
        String ajuda = game.getPlataforma().usaTecladoVirtual()
                ? "Toque em um campo para digitar. Convidado usa o ranking local."
                : "Clique nos campos/botoes ou use TAB, ENTER (confirmar) e ESC (convidado).";
        layout.setText(pequena, ajuda);
        pequena.draw(batch, ajuda, (960f - layout.width) / 2f, 140f);

        batch.end();
    }

    private void centralizado(BitmapFont f, String texto, float x, float largura, float y, Color cor) {
        f.setColor(cor);
        layout.setText(f, texto);
        f.draw(batch, texto, x + (largura - layout.width) / 2f, y);
    }

    private void caixa(float x, float y, float w, float h, Color cor, float alfa) {
        batch.setColor(cor.r, cor.g, cor.b, cor.a * alfa);
        batch.draw(game.getRecursos().pixel(), x, y, w, h);
        batch.setColor(Color.WHITE);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        // Fontes e texturas sao compartilhadas (RecursosVisuais) e liberadas pelo MissaoMarteGame.
        batch.dispose();
    }
}
