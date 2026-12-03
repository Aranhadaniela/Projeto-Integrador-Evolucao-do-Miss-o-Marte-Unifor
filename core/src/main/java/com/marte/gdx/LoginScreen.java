package com.marte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.marte.application.MensagensPartida;
import com.marte.application.MonitorServidor;
import com.marte.input.FormularioLogin;
import com.marte.input.FormularioLogin.Campo;
import com.marte.input.MapeadorToqueLogin;
import java.util.concurrent.CompletableFuture;

/**
 * Tela inicial. O caminho principal e o botao JOGAR (convidado, sem servidor, ranking local). A conta
 * e opcional e fica no painel "Ranking global". A tela e controladora e desenhista: o estado do
 * formulario fica em {@link FormularioLogin} e a verificacao do servidor em {@link MonitorServidor}
 * (ambos sem libGDX e testados). As chamadas a API sao assincronas: a thread de render nunca espera a
 * rede, e o resultado volta por Gdx.app.postRunnable.
 */
public class LoginScreen extends ScreenAdapter {

    private final MissaoMarteGame game;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(Pincel.LARGURA_MUNDO, Pincel.ALTURA_MUNDO, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final TelaInicialRenderer tela;
    private final FormularioLogin form;
    private final MonitorServidor monitor;
    private final Vector3 toque = new Vector3();

    private float tempo;
    private boolean ocupado;
    private String mensagem = "Toque em JOGAR para comecar. A conta so serve para o ranking global.";
    private boolean mensagemDeErro;

    public LoginScreen(MissaoMarteGame game) {
        this.game = game;
        this.tela = new TelaInicialRenderer(new Pincel(batch, game.getRecursos()));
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

        tela.desenhar(form, monitor.estado(), tempo, ocupado, mensagem, mensagemDeErro,
                game.getPlataforma().usaTecladoVirtual());
        batch.end();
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
