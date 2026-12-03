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
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.marte.application.MensagensPartida;
import com.marte.application.MonitorServidor;
import com.marte.input.FormularioLogin;
import com.marte.input.FormularioLogin.Campo;
import com.marte.input.MapeadorToqueLogin;
import com.marte.visual.SpriteMarte;
import java.util.concurrent.CompletableFuture;

/**
 * Tela inicial. O caminho principal e o botao JOGAR (convidado, sem servidor, ranking local). A conta
 * e opcional e fica no painel "Ranking global". A tela e controladora e desenhista: o estado do
 * formulario fica em {@link FormularioLogin} e a verificacao do servidor em {@link MonitorServidor}
 * (ambos sem libGDX e testados). As chamadas a API sao assincronas: a thread de render nunca espera a
 * rede, e o resultado volta por Gdx.app.postRunnable.
 */
public class LoginScreen extends ScreenAdapter {

    private static final Color SOMBRA_TITULO = new Color(0.2f, 0.05f, 0.05f, 1f);

    private final MissaoMarteGame game;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(Pincel.LARGURA_MUNDO, Pincel.ALTURA_MUNDO, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final Pincel pincel;
    private final FormularioLogin form;
    private final MonitorServidor monitor;
    private final Vector3 toque = new Vector3();

    private float tempo;
    private boolean ocupado;
    private String mensagem = "Toque em JOGAR para comecar. A conta so serve para o ranking global.";
    private boolean mensagemDeErro;

    public LoginScreen(MissaoMarteGame game) {
        this.game = game;
        this.pincel = new Pincel(batch, game.getRecursos());
        this.form = new FormularioLogin(game.getUrlServidor());
        this.monitor = new MonitorServidor(game::getApi, Gdx.app::postRunnable);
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
                if (ocupado) return true;
                if (form.foco() == Campo.MODO) {
                    if (c == ' ') alternarModo();
                    return true;
                }
                return form.digitar(c);
            }
        });
        monitor.verificarAgora();
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    // ------------------------------------------------------------------ acoes

    private void aplicarServidor() {
        switch (game.trocarServidor(form.servidor())) {
            case SALVO:
                definirMensagem("Servidor salvo: " + game.getUrlServidor(), false);
                break;
            case SO_NESTA_SESSAO:
                definirMensagem("Servidor alterado so ate fechar o jogo (nao foi possivel gravar).", true);
                break;
            default:
                definirMensagem("Endereco invalido. Exemplo: 192.168.0.10:8080", true);
                return;
        }
        form.definirServidor(game.getUrlServidor());
        monitor.enderecoMudou();
    }

    private void alternarModo() {
        form.alternarModo();
        definirMensagem(form.modoRegistro()
                ? "Criar conta: usuario (3-20 letras/numeros) e senha (8+ caracteres)."
                : "Entrar com sua conta.", false);
    }

    private void enviar() {
        if (!form.credenciais().completa()) {
            definirMensagem(MensagensPartida.credenciaisIncompletas(), true);
            return;
        }
        if (monitor.estado() == MonitorServidor.Estado.OFFLINE) {
            definirMensagem("Servidor offline. Ligue o servidor ou toque em JOGAR (convidado).", true);
            monitor.verificarAgora();
            return;
        }
        ocupado = true;
        definirMensagem("Conectando ao servidor...", false);
        String u = form.credenciais().usuario();
        String p = form.credenciais().senha();
        CompletableFuture<Void> chamada;
        try {
            chamada = form.modoRegistro() ? game.getApi().register(u, p) : game.getApi().login(u, p);
        } catch (RuntimeException e) {
            terminarComErro(e);
            return;
        }
        chamada.whenComplete((ok, erro) -> Gdx.app.postRunnable(() -> {
            form.limparSenha();
            if (erro == null) game.iniciarJogo();
            else terminarComErro(erro);
        }));
    }

    private void terminarComErro(Throwable erro) {
        ocupado = false;
        form.limparSenha();
        definirMensagem(MensagensPartida.erroDeLogin(erro), true);
    }

    private void definirMensagem(String texto, boolean erro) {
        this.mensagem = texto;
        this.mensagemDeErro = erro;
    }

    // ------------------------------------------------------------------ entrada

    /** Toque (celular) ou clique (desktop) nos campos e botoes, traduzido por {@link MapeadorToqueLogin}. */
    private void tratarToque() {
        if (ocupado || !Gdx.input.justTouched()) return;
        camera.unproject(toque.set(Gdx.input.getX(), Gdx.input.getY(), 0),
                viewport.getScreenX(), viewport.getScreenY(), viewport.getScreenWidth(), viewport.getScreenHeight());
        switch (MapeadorToqueLogin.mapear(toque.x, toque.y)) {
            case USUARIO:
                pedirTexto(Campo.USUARIO, "Usuario", null);
                break;
            case SENHA:
                pedirTexto(Campo.SENHA, "Senha", null);
                break;
            case SERVIDOR:
                pedirTexto(Campo.SERVIDOR, "Endereco do servidor (ex.: 192.168.0.10:8080)", this::aplicarServidor);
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

    /** No celular abre o teclado do aparelho; no PC so muda o foco (digita-se pelo teclado fisico). */
    private void pedirTexto(Campo campo, String titulo, Runnable depois) {
        form.focar(campo);
        if (!game.getPlataforma().usaTecladoVirtual()) return;
        game.getPlataforma().entradaDeTexto().pedir(titulo, form.textoPara(campo), campo == Campo.SENHA, texto -> {
            form.preencher(campo, texto);
            if (depois != null) depois.run();
        });
    }

    private boolean aoPressionar(int keycode) {
        if (ocupado) return true;
        switch (keycode) {
            case Input.Keys.TAB:
            case Input.Keys.DOWN:
                form.proximoFoco();
                return true;
            case Input.Keys.UP:
                form.focoAnterior();
                return true;
            case Input.Keys.F1:
            case Input.Keys.F2:
                alternarModo();
                return true;
            case Input.Keys.ENTER:
                if (form.foco() == Campo.MODO) alternarModo();
                else if (form.foco() == Campo.SERVIDOR) aplicarServidor();
                else enviar();
                return true;
            case Input.Keys.ESCAPE:
                game.iniciarJogo();
                return true;
            default:
                return false;
        }
    }

    // ------------------------------------------------------------------ desenho

    @Override
    public void render(float delta) {
        tratarToque();
        tempo += delta;
        monitor.atualizar(delta, ocupado);

        Gdx.gl.glClearColor(0.04f, 0.02f, 0.07f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        RecursosVisuais rv = game.getRecursos();
        batch.draw(rv.fundo(), 0, 0, Pincel.LARGURA_MUNDO, Pincel.ALTURA_MUNDO);
        desenharTitulo(rv);
        desenharJogar(rv);
        desenharPainelConta(rv);
        pincel.centralizado(rv.fonte(), mensagem, 0f, Pincel.LARGURA_MUNDO, 106f, mensagemDeErro ? Color.SCARLET : Color.CYAN);
        String ajuda = game.getPlataforma().usaTecladoVirtual()
                ? "Toque em um campo para digitar."
                : "TAB troca de campo, ENTER confirma, ESC joga como convidado.";
        pincel.centralizado(rv.fontePequena(), ajuda, 0f, Pincel.LARGURA_MUNDO, 80f, Color.LIGHT_GRAY);
        desenharPersonagens(rv);

        batch.end();
    }

    private void desenharTitulo(RecursosVisuais rv) {
        BitmapFont grande = rv.fonteGrande();
        String titulo = "MISSAO MARTE";
        float tx = (Pincel.LARGURA_MUNDO - pincel.larguraTexto(grande, titulo)) / 2f;
        pincel.texto(grande, titulo, tx + 3f, 593f, SOMBRA_TITULO);
        pincel.texto(grande, titulo, tx, 596f, Pincel.LARANJA);
        float flutua = MathUtils.sin(tempo * 2f) * 6f;
        batch.draw(rv.sprite(SpriteMarte.CHAMA_A), tx - 70f, 545f + flutua, 52f, 52f);
        batch.draw(rv.sprite(SpriteMarte.NAVE), tx - 70f, 545f + flutua, 52f, 52f);
        pincel.centralizado(rv.fonte(), "Resgate a tripulacao perdida em Marte e volte a base em seguranca",
                0f, Pincel.LARGURA_MUNDO, 524f, Pincel.TEXTO_BOTAO);
    }

    /** Botao principal: JOGAR (convidado). */
    private void desenharJogar(RecursosVisuais rv) {
        MapeadorToqueLogin.Area jogar = area(MapeadorToqueLogin.Alvo.CONVIDADO);
        float pulso = 0.85f + 0.15f * MathUtils.sin(tempo * 4f);
        pincel.retangulo(jogar.x() - 3f, jogar.y() - 3f, jogar.largura() + 6f, jogar.altura() + 6f, Color.GOLD, pulso);
        pincel.retangulo(jogar.x(), jogar.y(), jogar.largura(), jogar.altura(), Pincel.BORDA, 1f);
        BitmapFont grande = rv.fonteGrande();
        float escalaOriginal = grande.getData().scaleX;
        grande.getData().setScale(1.8f);
        pincel.centralizado(grande, "JOGAR", jogar.x(), jogar.largura(), jogar.y() + 54f, Color.WHITE);
        grande.getData().setScale(escalaOriginal);
        pincel.centralizado(rv.fontePequena(), "sem conta - ranking local", jogar.x(), jogar.largura(), jogar.y() + 18f,
                Pincel.TEXTO_BOTAO);
    }

    /** Painel opcional: conta para o ranking global e endereco do servidor. */
    private void desenharPainelConta(RecursosVisuais rv) {
        BitmapFont font = rv.fonte();
        BitmapFont pequena = rv.fontePequena();
        pincel.retangulo(260f, 120f, 440f, 278f, Pincel.PAINEL, 1f);
        pincel.retangulo(260f, 396f, 440f, 2f, Pincel.BORDA, 1f);
        pincel.retangulo(260f, 120f, 440f, 2f, Pincel.BORDA, 1f);
        pincel.texto(font, "RANKING GLOBAL (opcional)", 280f, 388f, Pincel.LARANJA);
        pincel.texto(pequena, form.modoRegistro() ? "criar conta" : "entrar", 600f, 386f, Color.LIGHT_GRAY);

        for (MapeadorToqueLogin.Area a : MapeadorToqueLogin.areas()) {
            Campo campo = campoDe(a.alvo());
            if (a.alvo() == MapeadorToqueLogin.Alvo.CONVIDADO) continue;
            if (campo != null && campo != Campo.MODO) {
                pincel.retangulo(a.x(), a.y(), a.largura(), a.altura(), Color.BLACK, 0.55f);
            } else {
                pincel.retangulo(a.x(), a.y(), a.largura(), a.altura(), Pincel.BORDA,
                        a.alvo() == MapeadorToqueLogin.Alvo.CONFIRMAR ? 0.9f : 0.45f);
            }
            if (campo != null && campo == form.foco()) {
                pincel.retangulo(a.x(), a.y(), a.largura(), 2f, Color.GOLD, 1f);
                pincel.retangulo(a.x(), a.y() + a.altura() - 2f, a.largura(), 2f, Color.GOLD, 1f);
            }
        }

        boolean cursor = ((int) (tempo * 2f)) % 2 == 0 && !ocupado;
        MapeadorToqueLogin.Area u = area(MapeadorToqueLogin.Alvo.USUARIO);
        MapeadorToqueLogin.Area s = area(MapeadorToqueLogin.Alvo.SENHA);
        pincel.texto(font, "Usuario: " + form.usuario() + cursor(Campo.USUARIO, cursor), u.x() + 12f, u.y() + 32f, Color.WHITE);
        pincel.texto(font, "Senha:   " + form.senhaMascarada() + cursor(Campo.SENHA, cursor), s.x() + 12f, s.y() + 32f, Color.WHITE);
        MapeadorToqueLogin.Area c = area(MapeadorToqueLogin.Alvo.CONFIRMAR);
        MapeadorToqueLogin.Area m = area(MapeadorToqueLogin.Alvo.ALTERNAR_MODO);
        pincel.centralizado(font, form.modoRegistro() ? "CADASTRAR" : "ENTRAR", c.x(), c.largura(), c.y() + 33f, Color.WHITE);
        pincel.centralizado(font, form.modoRegistro() ? "Ja tenho conta" : "Criar conta", m.x(), m.largura(), m.y() + 33f,
                Pincel.TEXTO_BOTAO);
        desenharServidor(pequena, cursor);
    }

    /** Campo do servidor: endereco (editavel) e se esta no ar. */
    private void desenharServidor(BitmapFont f, boolean cursor) {
        MapeadorToqueLogin.Area a = area(MapeadorToqueLogin.Alvo.SERVIDOR);
        pincel.texto(f, "Servidor: " + form.servidor() + cursor(Campo.SERVIDOR, cursor), a.x() + 12f, a.y() + 38f,
                Color.LIGHT_GRAY);
        String estado;
        Color cor;
        switch (monitor.estado()) {
            case ONLINE:
                estado = "online - pode entrar ou criar conta";
                cor = Pincel.VERDE;
                break;
            case OFFLINE:
                estado = "offline - so da para jogar como convidado";
                cor = Pincel.VERMELHO;
                break;
            default:
                estado = "verificando...";
                cor = Color.LIGHT_GRAY;
                break;
        }
        pincel.retangulo(a.x() + 12f, a.y() + 10f, 10f, 10f, cor, 1f);
        pincel.texto(f, estado, a.x() + 30f, a.y() + 20f, cor);
        pincel.texto(f, "alterar", a.x() + a.largura() - pincel.larguraTexto(f, "alterar") - 10f, a.y() + 20f, Color.GRAY);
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

    private String cursor(Campo campo, boolean piscando) {
        return form.foco() == campo && piscando ? "_" : "";
    }

    /** Campo do formulario correspondente a uma area de toque (null para botoes de acao). */
    private static Campo campoDe(MapeadorToqueLogin.Alvo alvo) {
        switch (alvo) {
            case USUARIO: return Campo.USUARIO;
            case SENHA: return Campo.SENHA;
            case ALTERNAR_MODO: return Campo.MODO;
            case SERVIDOR: return Campo.SERVIDOR;
            default: return null;
        }
    }

    private static MapeadorToqueLogin.Area area(MapeadorToqueLogin.Alvo alvo) {
        for (MapeadorToqueLogin.Area a : MapeadorToqueLogin.areas()) {
            if (a.alvo() == alvo) return a;
        }
        throw new IllegalArgumentException(alvo.name());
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
