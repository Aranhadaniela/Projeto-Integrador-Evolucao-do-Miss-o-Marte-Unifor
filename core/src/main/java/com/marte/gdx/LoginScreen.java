package com.marte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.marte.application.Credenciais;
import com.marte.application.MensagensPartida;
import com.marte.input.MapeadorToqueLogin;
import com.marte.visual.SpriteMarte;
import java.util.concurrent.CompletableFuture;

/**
 * Tela inicial. O caminho principal e o botao JOGAR (convidado, sem servidor, ranking local). A conta
 * e opcional e fica no painel "Ranking global": mostra se o servidor esta no ar e permite trocar o
 * endereco dele ali mesmo. As chamadas a API sao assincronas: a thread de render nunca espera a rede,
 * e o resultado volta por Gdx.app.postRunnable.
 */
public class LoginScreen extends ScreenAdapter {

    private static final int MAX_USUARIO = 20;
    private static final int MAX_SENHA = 72;
    private static final int MAX_SERVIDOR = 100;
    /** De quanto em quanto tempo (s) a tela volta a perguntar se o servidor esta no ar. */
    private static final float INTERVALO_VERIFICACAO = 5f;

    private static final Color LARANJA = Color.valueOf("ff8a3d");
    private static final Color BORDA = Color.valueOf("c2552d");
    private static final Color PAINEL = new Color(0.05f, 0.03f, 0.09f, 0.78f);
    private static final Color TEXTO = Color.valueOf("ffd2b0");

    private static final int FOCO_USUARIO = 0;
    private static final int FOCO_SENHA = 1;
    private static final int FOCO_MODO = 2;
    private static final int FOCO_SERVIDOR = 3;
    private static final int FOCOS = 4;

    private enum EstadoServidor { VERIFICANDO, ONLINE, OFFLINE }

    private final MissaoMarteGame game;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(960, 640, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final GlyphLayout layout = new GlyphLayout();
    private final StringBuilder usuario = new StringBuilder();
    private final StringBuilder senha = new StringBuilder();
    private final StringBuilder servidor = new StringBuilder();

    private float tempo;
    private float proximaVerificacao;
    private int geracaoVerificacao;
    private EstadoServidor estadoServidor = EstadoServidor.VERIFICANDO;
    private int foco = FOCO_USUARIO;
    private boolean modoRegistro;
    private boolean ocupado;
    private String mensagem = "Toque em JOGAR para comecar. A conta so serve para o ranking global.";
    private boolean mensagemDeErro;

    public LoginScreen(MissaoMarteGame game) {
        this.game = game;
        this.servidor.append(game.getUrlServidor());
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
        verificarServidor();
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    // ------------------------------------------------------------------ servidor

    /** Pergunta ao servidor se esta no ar; respostas de um endereco antigo sao descartadas. */
    private void verificarServidor() {
        proximaVerificacao = tempo + INTERVALO_VERIFICACAO;
        final int minha = ++geracaoVerificacao;
        if (estadoServidor != EstadoServidor.ONLINE) estadoServidor = EstadoServidor.VERIFICANDO;
        game.getApi().servidorOnline().thenAccept(ok -> Gdx.app.postRunnable(() -> {
            if (minha == geracaoVerificacao) estadoServidor = ok ? EstadoServidor.ONLINE : EstadoServidor.OFFLINE;
        }));
    }

    private void aplicarServidor() {
        if (game.trocarServidor(servidor.toString())) {
            servidor.setLength(0);
            servidor.append(game.getUrlServidor());
            estadoServidor = EstadoServidor.VERIFICANDO;
            definirMensagem("Servidor salvo: " + game.getUrlServidor(), false);
            verificarServidor();
        } else {
            definirMensagem("Endereco invalido. Exemplo: 192.168.0.10:8080", true);
        }
    }

    // ------------------------------------------------------------------ entrada

    /** Toque (celular) ou clique (desktop) nos campos e botoes, traduzido por {@link MapeadorToqueLogin}. */
    private void tratarToque() {
        if (ocupado || !Gdx.input.justTouched()) return;
        Vector3 p = camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0),
                viewport.getScreenX(), viewport.getScreenY(),
                viewport.getScreenWidth(), viewport.getScreenHeight());
        switch (MapeadorToqueLogin.mapear(p.x, p.y)) {
            case USUARIO:
                foco = FOCO_USUARIO;
                pedirTexto("Usuario", usuario, false, MAX_USUARIO, null);
                break;
            case SENHA:
                foco = FOCO_SENHA;
                pedirTexto("Senha", senha, true, MAX_SENHA, null);
                break;
            case CONFIRMAR:
                enviar();
                break;
            case ALTERNAR_MODO:
                alternarModo();
                break;
            case SERVIDOR:
                foco = FOCO_SERVIDOR;
                pedirTexto("Endereco do servidor (ex.: 192.168.0.10:8080)", servidor, false, MAX_SERVIDOR,
                        this::aplicarServidor);
                break;
            case CONVIDADO:
                game.iniciarJogo();
                break;
            default:
                break;
        }
    }

    /** No celular abre o teclado do aparelho; no PC digita-se direto pelo teclado fisico. */
    private void pedirTexto(String titulo, StringBuilder campo, boolean senhaOculta, int max, Runnable depois) {
        if (!game.getPlataforma().usaTecladoVirtual()) return;
        game.getPlataforma().entradaDeTexto().pedir(titulo, senhaOculta ? "" : campo.toString(), senhaOculta, texto -> {
            campo.setLength(0);
            for (char c : texto.toCharArray()) {
                if (c >= 32 && c < 127 && campo.length() < max) campo.append(c);
            }
            if (depois != null) depois.run();
        });
    }

    private boolean aoPressionar(int keycode) {
        if (ocupado) return true;
        switch (keycode) {
            case Input.Keys.TAB:
            case Input.Keys.DOWN:
                foco = (foco + 1) % FOCOS;
                return true;
            case Input.Keys.UP:
                foco = (foco + FOCOS - 1) % FOCOS;
                return true;
            case Input.Keys.F1:
            case Input.Keys.F2:
                alternarModo();
                return true;
            case Input.Keys.ENTER:
                if (foco == FOCO_MODO) alternarModo();
                else if (foco == FOCO_SERVIDOR) aplicarServidor();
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
        definirMensagem(modoRegistro ? "Criar conta: usuario (3-20 letras/numeros) e senha (8+ caracteres)." : "Entrar com sua conta.", false);
    }

    private boolean aoDigitar(char c) {
        if (ocupado) return true;
        if (foco == FOCO_MODO) {
            if (c == ' ') alternarModo();
            return true;
        }
        StringBuilder campo = foco == FOCO_SENHA ? senha : (foco == FOCO_SERVIDOR ? servidor : usuario);
        int max = foco == FOCO_SENHA ? MAX_SENHA : (foco == FOCO_SERVIDOR ? MAX_SERVIDOR : MAX_USUARIO);
        if (c == '\b') {
            if (campo.length() > 0) campo.setLength(campo.length() - 1);
            return true;
        }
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
        if (estadoServidor == EstadoServidor.OFFLINE) {
            definirMensagem("Servidor offline. Ligue o servidor ou toque em JOGAR (convidado).", true);
            verificarServidor();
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
        definirMensagem(MensagensPartida.erroDeLogin(erro), true);
    }

    private void definirMensagem(String texto, boolean erro) {
        this.mensagem = texto;
        this.mensagemDeErro = erro;
    }

    // ------------------------------------------------------------------ desenho

    @Override
    public void render(float delta) {
        tratarToque();
        tempo += delta;
        if (tempo >= proximaVerificacao && !ocupado) verificarServidor();

        Gdx.gl.glClearColor(0.04f, 0.02f, 0.07f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        RecursosVisuais rv = game.getRecursos();
        BitmapFont font = rv.fonte();
        BitmapFont pequena = rv.fontePequena();
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        batch.draw(rv.fundo(), 0, 0, 960f, 640f);
        desenharTitulo(rv, font);

        // Botao principal: JOGAR (convidado).
        MapeadorToqueLogin.Area jogar = area(MapeadorToqueLogin.Alvo.CONVIDADO);
        float pulso = 0.85f + 0.15f * MathUtils.sin(tempo * 4f);
        caixa(jogar.x() - 3f, jogar.y() - 3f, jogar.largura() + 6f, jogar.altura() + 6f, Color.GOLD, pulso);
        caixa(jogar.x(), jogar.y(), jogar.largura(), jogar.altura(), BORDA, 1f);
        BitmapFont grande = rv.fonteGrande();
        grande.getData().setScale(1.8f);
        centralizado(grande, "JOGAR", jogar.x(), jogar.largura(), jogar.y() + 54f, Color.WHITE);
        grande.getData().setScale(2.6f);
        centralizado(pequena, "sem conta - ranking local", jogar.x(), jogar.largura(), jogar.y() + 18f, TEXTO);

        // Painel opcional: conta para o ranking global.
        caixa(260f, 120f, 440f, 278f, PAINEL, 1f);
        caixa(260f, 396f, 440f, 2f, BORDA, 1f);
        caixa(260f, 120f, 440f, 2f, BORDA, 1f);
        font.setColor(LARANJA);
        font.draw(batch, "RANKING GLOBAL (opcional)", 280f, 388f);
        pequena.setColor(Color.LIGHT_GRAY);
        pequena.draw(batch, modoRegistro ? "criar conta" : "entrar", 600f, 386f);

        for (MapeadorToqueLogin.Area a : MapeadorToqueLogin.areas()) {
            if (a.alvo() == MapeadorToqueLogin.Alvo.CONVIDADO) continue;
            boolean campo = a.alvo() == MapeadorToqueLogin.Alvo.USUARIO || a.alvo() == MapeadorToqueLogin.Alvo.SENHA
                    || a.alvo() == MapeadorToqueLogin.Alvo.SERVIDOR;
            if (campo) {
                caixa(a.x(), a.y(), a.largura(), a.altura(), Color.BLACK, 0.55f);
            } else {
                caixa(a.x(), a.y(), a.largura(), a.altura(), BORDA, a.alvo() == MapeadorToqueLogin.Alvo.CONFIRMAR ? 0.9f : 0.45f);
            }
            if (focado(a.alvo())) {
                caixa(a.x(), a.y(), a.largura(), 2f, Color.GOLD, 1f);
                caixa(a.x(), a.y() + a.altura() - 2f, a.largura(), 2f, Color.GOLD, 1f);
            }
        }

        boolean cursor = ((int) (tempo * 2f)) % 2 == 0 && !ocupado;
        MapeadorToqueLogin.Area u = area(MapeadorToqueLogin.Alvo.USUARIO);
        MapeadorToqueLogin.Area s = area(MapeadorToqueLogin.Alvo.SENHA);
        font.setColor(Color.WHITE);
        font.draw(batch, "Usuario: " + usuario + (foco == FOCO_USUARIO && cursor ? "_" : ""), u.x() + 12f, u.y() + 32f);
        font.draw(batch, "Senha:   " + "*".repeat(senha.length()) + (foco == FOCO_SENHA && cursor ? "_" : ""),
                s.x() + 12f, s.y() + 32f);
        MapeadorToqueLogin.Area c = area(MapeadorToqueLogin.Alvo.CONFIRMAR);
        MapeadorToqueLogin.Area m = area(MapeadorToqueLogin.Alvo.ALTERNAR_MODO);
        centralizado(font, modoRegistro ? "CADASTRAR" : "ENTRAR", c.x(), c.largura(), c.y() + 33f, Color.WHITE);
        centralizado(font, modoRegistro ? "Ja tenho conta" : "Criar conta", m.x(), m.largura(), m.y() + 33f, TEXTO);
        desenharServidor(pequena, cursor);

        font.setColor(mensagemDeErro ? Color.SCARLET : Color.CYAN);
        layout.setText(font, mensagem);
        font.draw(batch, mensagem, (960f - layout.width) / 2f, 106f);

        pequena.setColor(Color.LIGHT_GRAY);
        String ajuda = game.getPlataforma().usaTecladoVirtual()
                ? "Toque em um campo para digitar."
                : "TAB troca de campo, ENTER confirma, ESC joga como convidado.";
        layout.setText(pequena, ajuda);
        pequena.draw(batch, ajuda, (960f - layout.width) / 2f, 80f);

        desenharPersonagens(rv);
        batch.end();
    }

    private void desenharTitulo(RecursosVisuais rv, BitmapFont font) {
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
        String sub = "Resgate a tripulacao perdida em Marte e volte a base em seguranca";
        layout.setText(font, sub);
        font.setColor(TEXTO);
        font.draw(batch, sub, (960f - layout.width) / 2f, 524f);
    }

    /** Campo do servidor: endereco (editavel) e se esta no ar. */
    private void desenharServidor(BitmapFont f, boolean cursor) {
        MapeadorToqueLogin.Area a = area(MapeadorToqueLogin.Alvo.SERVIDOR);
        f.setColor(Color.LIGHT_GRAY);
        f.draw(batch, "Servidor: " + servidor + (foco == FOCO_SERVIDOR && cursor ? "_" : ""), a.x() + 12f, a.y() + 38f);
        String estado;
        Color cor;
        switch (estadoServidor) {
            case ONLINE:
                estado = "online - pode entrar ou criar conta";
                cor = Color.valueOf("7CFC9A");
                break;
            case OFFLINE:
                estado = "offline - so da para jogar como convidado";
                cor = Color.valueOf("ff6b5a");
                break;
            default:
                estado = "verificando...";
                cor = Color.LIGHT_GRAY;
                break;
        }
        caixa(a.x() + 12f, a.y() + 10f, 10f, 10f, cor, 1f);
        f.setColor(cor);
        f.draw(batch, estado, a.x() + 30f, a.y() + 20f);
        f.setColor(Color.GRAY);
        layout.setText(f, "alterar");
        f.draw(batch, "alterar", a.x() + a.largura() - layout.width - 10f, a.y() + 20f);
    }

    private void desenharPersonagens(RecursosVisuais rv) {
        SpriteMarte[] tripulacao = {SpriteMarte.ASTRONAUTA, SpriteMarte.ENGENHEIRO, SpriteMarte.PROFESSOR,
                SpriteMarte.ALIENIGENA, SpriteMarte.OVNI, SpriteMarte.NAVE_INIMIGA};
        for (int i = 0; i < tripulacao.length; i++) {
            float pulo = Math.abs(MathUtils.sin(tempo * 3f + i)) * 6f;
            float x = i < 3 ? 40f + i * 56f : 750f + (i - 3) * 56f;
            batch.draw(rv.sprite(tripulacao[i]), x, 14f + pulo, 44f, 44f);
        }
    }

    private boolean focado(MapeadorToqueLogin.Alvo alvo) {
        switch (alvo) {
            case USUARIO: return foco == FOCO_USUARIO;
            case SENHA: return foco == FOCO_SENHA;
            case ALTERNAR_MODO: return foco == FOCO_MODO;
            case SERVIDOR: return foco == FOCO_SERVIDOR;
            default: return false;
        }
    }

    private static MapeadorToqueLogin.Area area(MapeadorToqueLogin.Alvo alvo) {
        for (MapeadorToqueLogin.Area a : MapeadorToqueLogin.areas()) {
            if (a.alvo() == alvo) return a;
        }
        throw new IllegalArgumentException(alvo.name());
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
