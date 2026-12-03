package com.marte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.marte.application.EnvioDaPartida;
import com.marte.application.EventosTempoReal;
import com.marte.application.GeradorMissao;
import com.marte.application.MensagensPartida;
import com.marte.application.Missao;
import com.marte.application.Partida;
import com.marte.application.RankingGlobal;
import com.marte.domain.Dificuldade;
import com.marte.domain.Nave;
import com.marte.domain.Passageiro;
import com.marte.input.AcoesComposta;
import com.marte.input.FonteDeAcoes;
import com.marte.visual.CenaDaPartida;
import com.marte.visual.GeometriaTabuleiro;
import java.util.Random;

/**
 * Tela da partida, no papel de controladora (GRASP Controller): traduz a entrada em comandos para a
 * {@link Partida} (onde ficam as regras), reage aos resultados com mensagem, som e efeito, e delega
 * todo o desenho aos renderizadores (tabuleiro, HUD, efeitos, botoes e paineis). Cada renderizador
 * tem uma responsabilidade so (SRP); a tela nao sabe como cada parte e desenhada.
 */
public class GameScreen extends ScreenAdapter {

    private static final int RANKING_TOP = 5;

    private final MissaoMarteGame game;
    private final Random random = new Random();
    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(Pincel.LARGURA_MUNDO, Pincel.ALTURA_MUNDO, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final EfeitosSonoros sons = new EfeitosSonoros();
    private final FonteDeAcoes acoes;

    private final TabuleiroRenderer tabuleiro;
    private final EfeitosRenderer efeitosRenderer;
    private final HudRenderer hud;
    private final BotoesRenderer botoes;
    private final PainelRankingRenderer painelRanking;
    private final PainelFimRenderer painelFim;

    private final CenaDaPartida cena = new CenaDaPartida();
    private final EnvioDaPartida envio;
    private final RankingGlobal rankingGlobal;
    /** Avisa (na thread do jogo) quando o servidor recusa o token: a partida segue como convidado. */
    private final Runnable aoExpirarSessao;

    private Dificuldade dificuldade;
    private GeometriaTabuleiro geometria;
    private Missao missao;
    private Partida partida;
    private String hudStatus;
    private boolean mostrarRanking;
    private boolean primeiroFrame = true;

    public GameScreen(MissaoMarteGame game, Dificuldade dificuldade) {
        this.game = game;
        this.dificuldade = dificuldade;
        this.envio = new EnvioDaPartida(game.getPublicador(), game.getSession(), Gdx.app::postRunnable);
        this.rankingGlobal = new RankingGlobal(game.getApi(), game.getSession(), Gdx.app::postRunnable);

        Pincel pincel = new Pincel(batch, game.getRecursos());
        this.tabuleiro = new TabuleiroRenderer(pincel);
        this.efeitosRenderer = new EfeitosRenderer(pincel);
        this.hud = new HudRenderer(pincel);
        this.botoes = new BotoesRenderer(pincel);
        this.painelRanking = new PainelRankingRenderer(pincel);
        this.painelFim = new PainelFimRenderer(pincel);

        this.acoes = game.getPlataforma().usaBotoesVirtuais()
                ? new AcoesComposta(new TecladoAcoes(), new ToqueAcoes(camera, viewport))
                : new TecladoAcoes();

        this.aoExpirarSessao = () -> Gdx.app.postRunnable(() -> hudStatus = MensagensPartida.sessaoExpirada());
        game.getSession().aoExpirar(aoExpirarSessao);

        novaPartida();
    }

    private void novaPartida() {
        envio.reiniciar();
        missao = new GeradorMissao(random).criar(dificuldade);
        partida = new Partida(missao, dificuldade);
        geometria = new GeometriaTabuleiro(dificuldade.tabuleiro());
        hudStatus = MensagensPartida.inicio();
        cena.reiniciar(missao);
    }

    // ------------------------------------------------------------------ entrada

    private void tratarEntrada() {
        char acao = acoes.proximaAcao();
        if (acao == FonteDeAcoes.NENHUMA) return;

        Dificuldade nivel = Dificuldade.daTecla(acao);
        if (nivel != null) {
            dificuldade = nivel;
            novaPartida();
            sons.reinicio();
            return;
        }
        switch (acao) {
            case 'm':
                game.voltarAoLogin();
                return;
            case 'g':
                mostrarRanking = !mostrarRanking;
                if (mostrarRanking) rankingGlobal.carregar(RANKING_TOP);
                return;
            case 'r':
                novaPartida();
                sons.reinicio();
                return;
            default:
                if (!partida.isEncerrada()) executar(acao);
        }
    }

    private void executar(char comando) {
        int vidasAntes = partida.getVidas();
        Partida.ResultadoComando resultado = partida.executarComando(comando, random);
        Nave nave = missao.getNave();

        switch (resultado) {
            case ABORTOU:
                hudStatus = MensagensPartida.abortada();
                sons.derrota();
                return;
            case MOVIMENTOU:
                cena.apontarNave(comando);
                hudStatus = MensagensPartida.movimento();
                sons.movimento();
                break;
            case PASSAGEIRO_RESGATADO:
                Passageiro passageiro = nave.getPassageiros().get(nave.getPassageiros().size() - 1);
                hudStatus = MensagensPartida.resgate(passageiro);
                cena.efeitos().texto(nave.getX(), nave.getY(), "+" + passageiro.getPontuacao());
                cena.efeitos().brilho(nave.getX(), nave.getY());
                sons.resgate();
                break;
            case NENHUM_PASSAGEIRO:
                hudStatus = MensagensPartida.semPassageiro();
                sons.recusa();
                break;
            case NAVE_CHEIA:
                hudStatus = MensagensPartida.naveCheia();
                sons.recusa();
                break;
            default:
                return;
        }

        boolean bateu = partida.getVidas() < vidasAntes;
        if (bateu) {
            hudStatus = MensagensPartida.colisao(partida.getVidas());
            cena.efeitos().explosao(nave.getX(), nave.getY());
            sons.colisao();
        }
        if (!reagirAoFim() && missao.todosEmbarcados()) {
            hudStatus = MensagensPartida.voltarABase();
        } else if (!partida.isEncerrada() && !bateu && resultado == Partida.ResultadoComando.MOVIMENTOU
                && missao.passageiroNaPosicao() != null) {
            hudStatus = MensagensPartida.dicaEmbarque(missao.passageiroNaPosicao());
        }
    }

    /** Mensagem e som de vitoria ou derrota; devolve se a partida acabou. */
    private boolean reagirAoFim() {
        if (partida.isVitoria()) {
            hudStatus = MensagensPartida.vitoria();
            cena.efeitos().brilho(missao.getBaseX(), missao.getBaseY());
            sons.vitoria();
            return true;
        }
        if (partida.isEncerrada()) {
            hudStatus = MensagensPartida.derrota();
            sons.derrota();
            return true;
        }
        return false;
    }

    /**
     * Tempo real da partida (disparos e gas). Para enquanto o painel de ranking esta aberto; o quadro e
     * limitado a 0,1 s para uma travada nao virar varios acertos.
     */
    private void avancarTempoReal(float delta) {
        if (mostrarRanking || partida.isEncerrada() || primeiroFrame) return;
        EventosTempoReal e = partida.avancarTempo(Math.min(delta, 0.1f), random);
        if (e.disparos() > 0) sons.tiro();
        if (e.atingiu()) {
            Nave nave = missao.getNave();
            cena.efeitos().explosao(nave.getX(), nave.getY());
            hudStatus = e.atingidoPorGas()
                    ? MensagensPartida.atingidoPorGas(partida.getMeiasVidas())
                    : MensagensPartida.atingido(partida.getMeiasVidas());
            sons.colisao();
            reagirAoFim();
        }
    }

    // ------------------------------------------------------------------ ciclo de vida

    @Override
    public void render(float delta) {
        // O ESC que levou a esta tela (convidado) ainda conta como "recem pressionado" no primeiro
        // frame; ignorar a entrada nele evita voltar ao login na mesma hora.
        if (primeiroFrame) {
            primeiroFrame = false;
        } else {
            tratarEntrada();
        }
        envio.publicarSeTerminou(partida, () -> {
            if (mostrarRanking) rankingGlobal.carregar(RANKING_TOP);
        });
        avancarTempoReal(delta);
        cena.atualizar(delta, missao);
        desenhar();
    }

    private void desenhar() {
        Gdx.gl.glClearColor(0.04f, 0.02f, 0.07f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        float tremor = cena.efeitos().intensidadeTremor() * 7f;
        camera.position.set(Pincel.LARGURA_MUNDO / 2f + MathUtils.random(-tremor, tremor),
                Pincel.ALTURA_MUNDO / 2f + MathUtils.random(-tremor, tremor), 0f);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        batch.draw(game.getRecursos().fundo(), 0, 0, Pincel.LARGURA_MUNDO, Pincel.ALTURA_MUNDO);
        tabuleiro.desenhar(geometria, partida, missao, cena);
        efeitosRenderer.desenhar(cena.efeitos(), geometria);
        hud.desenhar(partida, missao, dificuldade, piloto(), hudStatus);
        if (game.getPlataforma().usaBotoesVirtuais()) botoes.desenhar(dificuldade.tecla(), mostrarRanking);
        if (mostrarRanking) {
            painelRanking.desenhar(game.getRanking(), rankingGlobal, RANKING_TOP);
        } else if (partida.isEncerrada()) {
            painelFim.desenhar(partida, missao.getNave().getPassageiros().size(), envio.status());
        }

        batch.end();
    }

    private String piloto() {
        return game.getSession().isLoggedIn() ? game.getSession().username() : "convidado";
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        // Texturas e fontes sao compartilhadas (RecursosVisuais) e liberadas pelo MissaoMarteGame.
        game.getSession().removerOuvinte(aoExpirarSessao);
        batch.dispose();
        sons.dispose();
    }
}
