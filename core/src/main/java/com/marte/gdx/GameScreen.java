
package com.marte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.AudioDevice;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.marte.api.RankingEntry;
import com.marte.application.Missao;
import com.marte.application.Partida;
import com.marte.application.PublicadorDePartida;
import com.marte.application.Ranking;
import com.marte.domain.Asteroide;
import com.marte.domain.Astronauta;
import com.marte.domain.Dificuldade;
import com.marte.domain.Engenheiro;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Passageiro;
import com.marte.domain.Professor;
import com.marte.input.MapeadorToque;
import java.util.List;
import java.util.Random;

public class GameScreen extends ScreenAdapter {

    private static final float TILE_SIZE = 46f;
    private static final int SAMPLE_RATE = 22050;

    private final MissaoMarteGame game;
    private Dificuldade dificuldade;
    private final int radius;
    private final Random random = new Random();

    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final Texture tileTex;
    private final Texture padTex;
    private final Texture shipTex;
    private final Texture paxTex;
    private final Texture astTex;
    private final Texture enemyTex;
    private final AudioDevice audioDevice;

    private Missao missao;
    private Partida partida;
    private String hudStatus;

    // Integracao com o servidor (estado so de apresentacao; as regras ficam em Partida).
    private boolean primeiroFrame = true;
    private int idPartida;
    private boolean publicada;
    private String statusEnvio = "";
    private boolean mostrarRanking;
    private List<RankingEntry> rankingGlobal;
    private String rankingGlobalStatus = "";

    public GameScreen(MissaoMarteGame game, Dificuldade dificuldade, int radius) {
        this.game = game;
        this.dificuldade = dificuldade;
        this.radius = radius;

        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(960, 640, camera);
        this.batch = new SpriteBatch();
        this.font = new BitmapFont();
        this.font.getData().setScale(1.2f);

        this.tileTex = box(Color.valueOf("151b2e"), Color.valueOf("273359"));
        this.padTex = box(Color.valueOf("124e42"), Color.valueOf("34d399"));
        this.shipTex = box(Color.valueOf("2563eb"), Color.valueOf("bfdbfe"));
        this.paxTex = box(Color.valueOf("d97706"), Color.valueOf("fef08a"));
        this.astTex = box(Color.valueOf("4b5563"), Color.valueOf("9ca3af"));
        this.enemyTex = box(Color.valueOf("dc2626"), Color.valueOf("fca5a5"));
        this.audioDevice = initAudioDevice();

        resetMatch();
    }

    private AudioDevice initAudioDevice() {
        try {
            return Gdx.audio != null
                    ? Gdx.audio.newAudioDevice(SAMPLE_RATE, true)
                    : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private void playTone(double freqHz, double durationSec, double volume) {
        if (audioDevice == null) return;

        int numSamples = Math.max(1, (int) (SAMPLE_RATE * durationSec));
        short[] samples = new short[numSamples];

        for (int i = 0; i < numSamples; i++) {
            double envelope = 1.0 - ((double) i / numSamples);
            double wave = Math.sin(2.0 * Math.PI * freqHz * i / SAMPLE_RATE);
            samples[i] = (short) (wave * envelope * volume * Short.MAX_VALUE);
        }

        try {
            audioDevice.writeSamples(samples, 0, samples.length);
        } catch (Exception ignored) {
            // Ignora falhas de dispositivo de audio em ambientes sem placa de som.
        }
    }

    private Texture box(Color fill, Color border) {
        Pixmap pm = new Pixmap(36, 36, Pixmap.Format.RGBA8888);
        pm.setColor(fill);
        pm.fill();
        pm.setColor(border);
        pm.drawRectangle(0, 0, 35, 35);
        pm.drawRectangle(1, 1, 33, 33);

        Texture texture = new Texture(pm);
        pm.dispose();

        return texture;
    }

    private void resetMatch() {
        this.idPartida++;
        this.publicada = false;
        this.statusEnvio = "";
        this.missao = new Missao(new Nave("A-1", 5));

        int scoreInicial = (dificuldade == Dificuldade.FACIL)
                ? 30
                : (dificuldade == Dificuldade.DIFICIL ? 45 : 20);

        this.hudStatus = "Mover: WASD/setas ou botoes | C: embarcar | R: reiniciar | 1/2/3: nivel | G: ranking | ESC/Voltar: menu";

        int totalPax = (dificuldade == Dificuldade.FACIL) ? 4 : 5;
        int hazards = (dificuldade == Dificuldade.FACIL)
                ? 1
                : (dificuldade == Dificuldade.DIFICIL ? 3 : 2);

        while (missao.getPassageiros().size() < totalPax) {
            int x = random.nextInt(radius * 2 + 1) - radius;
            int y = random.nextInt(radius * 2 + 1) - radius;

            if ((x == 0 && y == 0) || occupied(x, y)) continue;

            int i = missao.getPassageiros().size();

            if (i % 5 == 4) {
                missao.addPassageiro(new Astronauta("Ast. Maria", x, y));
            } else if (i % 2 == 1) {
                missao.addPassageiro(new Engenheiro("Eng. " + i, x, y));
            } else {
                missao.addPassageiro(new Professor("Prof. " + i, x, y));
            }
        }

        while (missao.getAsteroides().size() < hazards) {
            int x = random.nextInt(radius * 2 + 1) - radius;
            int y = random.nextInt(radius * 2 + 1) - radius;

            if ((x == 0 && y == 0) || occupied(x, y)) continue;

            missao.addAsteroide(new Asteroide(x, y));
        }

        while (missao.getInimigos().size() < hazards) {
            int x = random.nextInt(radius * 2 + 1) - radius;
            int y = random.nextInt(radius * 2 + 1) - radius;

            if ((x == 0 && y == 0) || occupied(x, y)) continue;

            missao.addInimigo(new Inimigo(x, y));
        }

        this.partida = new Partida(
                missao,
                scoreInicial,
                -radius,
                radius,
                -radius,
                radius
        );
    }

    private boolean occupied(int x, int y) {
        Nave n = missao.getNave();

        if (n.getX() == x && n.getY() == y) return true;

        for (Passageiro p : missao.getPassageiros()) {
            if (p.getX() == x && p.getY() == y) return true;
        }

        for (Asteroide a : missao.getAsteroides()) {
            if (a.getX() == x && a.getY() == y) return true;
        }

        for (Inimigo i : missao.getInimigos()) {
            if (i.getX() == x && i.getY() == y) return true;
        }

        return false;
    }

    /** Toque ou clique nos botoes da tela, traduzido por {@link MapeadorToque} (vale no desktop e no Android). */
    private char comandoPorToque() {
        if (!Gdx.input.justTouched()) return 0;
        com.badlogic.gdx.math.Vector3 p =
                camera.unproject(new com.badlogic.gdx.math.Vector3(Gdx.input.getX(), Gdx.input.getY(), 0),
                        viewport.getScreenX(), viewport.getScreenY(),
                        viewport.getScreenWidth(), viewport.getScreenHeight());
        return MapeadorToque.mapear(p.x, p.y);
    }

    private static boolean tecla(int... teclas) {
        for (int t : teclas) {
            if (Gdx.input.isKeyJustPressed(t)) return true;
        }
        return false;
    }

    /** Teclado mapeado para o mesmo vocabulario de acoes dos botoes. */
    private static char acaoDeTeclado() {
        if (tecla(Input.Keys.ESCAPE, Input.Keys.BACK)) return 'm';
        if (tecla(Input.Keys.G)) return 'g';
        if (tecla(Input.Keys.NUM_1)) return '1';
        if (tecla(Input.Keys.NUM_2)) return '2';
        if (tecla(Input.Keys.NUM_3)) return '3';
        if (tecla(Input.Keys.R)) return 'r';
        if (tecla(Input.Keys.W, Input.Keys.UP)) return 'w';
        if (tecla(Input.Keys.S, Input.Keys.DOWN)) return 's';
        if (tecla(Input.Keys.A, Input.Keys.LEFT)) return 'a';
        if (tecla(Input.Keys.D, Input.Keys.RIGHT)) return 'd';
        if (tecla(Input.Keys.C)) return 'c';
        if (tecla(Input.Keys.Q)) return 'q';
        return 0;
    }

    private static char nivelDoBotao(Dificuldade d) {
        return d == Dificuldade.FACIL ? '1' : (d == Dificuldade.MEDIO ? '2' : '3');
    }

    private void desenharBotoes() {
        for (MapeadorToque.Botao b : MapeadorToque.botoes()) {
            boolean atual = b.comando() == nivelDoBotao(dificuldade)
                    || (b.comando() == 'g' && mostrarRanking);
            batch.setColor(atual ? Color.GOLD : Color.WHITE);
            batch.setColor(batch.getColor().r, batch.getColor().g, batch.getColor().b, atual ? 0.55f : 0.30f);
            batch.draw(tileTex, b.x(), b.y(), b.largura(), b.altura());
            batch.setColor(Color.WHITE);
            font.setColor(atual ? Color.GOLD : Color.WHITE);
            float tx = b.largura() > 100f ? b.x() + 14f : b.x() + b.largura() / 2f - 6f;
            font.draw(batch, b.rotulo(), tx, b.y() + b.altura() / 2f + 8f);
        }
    }

    private void handleInput() {
        char acao = acaoDeTeclado();
        if (acao == 0) acao = comandoPorToque();

        switch (acao) {
            case 'm':
                game.voltarAoLogin();
                return;
            case 'g':
                mostrarRanking = !mostrarRanking;
                if (mostrarRanking) carregarRankingGlobal();
                return;
            case '1':
            case '2':
            case '3':
                dificuldade = acao == '1' ? Dificuldade.FACIL
                        : (acao == '2' ? Dificuldade.MEDIO : Dificuldade.DIFICIL);
                resetMatch();
                playTone(520.0, 0.08, 0.25);
                return;
            case 'r':
                resetMatch();
                playTone(520.0, 0.08, 0.25);
                return;
            default:
                break;
        }

        if (partida.isEncerrada()) return;

        char comando = acao;
        if (comando == 0) return;

        int vidasAntes = partida.getVidas();

        Partida.ResultadoComando resultado =
                partida.executarComando(comando, random);

        if (resultado == Partida.ResultadoComando.ABORTOU) {
            hudStatus = "Missao encerrada pelo jogador.";
            return;
        }

        switch (resultado) {
            case MOVIMENTOU:
                hudStatus = "Nave em movimento.";
                playTone(330.0, 0.05, 0.2);
                break;

            case PASSAGEIRO_RESGATADO:
                Passageiro passageiro = missao.getNave().getPassageiros()
                        .get(missao.getNave().getPassageiros().size() - 1);

                hudStatus = "Resgatou " + passageiro.getNome()
                        + " (+" + passageiro.getPontuacao() + " pts)";
                playTone(660.0, 0.12, 0.3);
                break;

            case NENHUM_PASSAGEIRO:
                hudStatus = "Nao existe passageiro nesta posicao.";
                playTone(220.0, 0.07, 0.2);
                break;

            case NAVE_CHEIA:
                hudStatus = "A nave esta cheia!";
                playTone(220.0, 0.07, 0.2);
                break;

            default:
                break;
        }

        if (partida.getVidas() < vidasAntes) {
            hudStatus = "Colisao! Vidas restantes: " + partida.getVidas();
            playTone(150.0, 0.18, 0.35);
        }

        if (partida.isVitoria()) {
            hudStatus = "Vitoria! Todos resgatados. Pressione R para jogar novamente.";
            playTone(880.0, 0.22, 0.35);
        } else if (partida.isEncerrada()) {
            hudStatus = "Derrota! Pressione R para tentar novamente.";
            playTone(130.0, 0.28, 0.35);
        } else if (missao.todosEmbarcados()) {
            hudStatus = "Todos a bordo! Volte para a base (0,0).";
        }
    }

    /** Busca o ranking global sem bloquear o render; o resultado volta pela thread do jogo. */
    private void carregarRankingGlobal() {
        if (!game.getSession().isLoggedIn()) {
            rankingGlobal = null;
            rankingGlobalStatus = "Ranking global: entre com uma conta.";
            return;
        }
        rankingGlobalStatus = "Carregando ranking global...";
        try {
            game.getApi().ranking(5).whenComplete((lista, erro) -> Gdx.app.postRunnable(() -> {
                if (erro == null) {
                    rankingGlobal = lista;
                    rankingGlobalStatus = lista.isEmpty() ? "Ranking global vazio." : "";
                } else {
                    rankingGlobal = null;
                    rankingGlobalStatus = "Ranking global indisponivel.";
                }
            }));
        } catch (RuntimeException e) {
            rankingGlobalStatus = "Ranking global indisponivel.";
        }
    }

    /** Ao fim da partida: ranking local sempre; servidor so se logado (assincrono, uma vez). */
    private void publicarSeTerminou() {
        if (!partida.isEncerrada() || publicada) return;
        publicada = true;
        final int id = idPartida;
        statusEnvio = game.getSession().isLoggedIn()
                ? "Enviando resultado ao servidor..."
                : "Resultado salvo no ranking local (convidado).";
        game.getPublicador()
                .publicar(partida.getPontuacao(), partida.getDuracaoSegundos())
                .thenAccept(r -> Gdx.app.postRunnable(() -> {
                    if (id != idPartida) return;
                    statusEnvio = descreverEnvio(r);
                    if (mostrarRanking) carregarRankingGlobal();
                }));
    }

    private static String descreverEnvio(PublicadorDePartida.Resultado r) {
        switch (r.envio()) {
            case ENVIADO:
                return "Resultado enviado ao ranking global.";
            case FALHOU:
                return "Salvo localmente. Servidor: " + r.mensagemErro();
            default:
                return "Resultado salvo no ranking local (convidado).";
        }
    }

    private void desenharRanking() {
        float x = 560f;
        float y = viewport.getWorldHeight() - 90f;
        font.setColor(Color.GOLD);
        font.draw(batch, "RANKING LOCAL (Top 5)", x, y);
        font.setColor(Color.WHITE);
        int pos = 1;
        for (Ranking.Resultado r : game.getRanking().getResultados()) {
            y -= 22f;
            font.draw(batch, pos++ + ". " + r.piloto() + " - " + r.pontuacao(), x, y);
        }
        y -= 34f;
        font.setColor(Color.GOLD);
        font.draw(batch, "RANKING GLOBAL (Top 5)", x, y);
        font.setColor(Color.WHITE);
        if (rankingGlobal != null) {
            for (RankingEntry e : rankingGlobal) {
                y -= 22f;
                font.draw(batch, e.position() + ". " + e.username() + " - " + e.bestScore(), x, y);
            }
        }
        if (!rankingGlobalStatus.isEmpty()) {
            y -= 22f;
            font.setColor(Color.LIGHT_GRAY);
            font.draw(batch, rankingGlobalStatus, x, y);
        }
    }

    @Override
    public void render(float delta) {
        // O ESC que levou a esta tela (convidado) ainda conta como "recem pressionado" no primeiro
        // frame; ignorar a entrada nele evita voltar ao login na mesma hora.
        if (primeiroFrame) {
            primeiroFrame = false;
        } else {
            handleInput();
        }
        publicarSeTerminou();

        Gdx.gl.glClearColor(0.05f, 0.07f, 0.13f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        float startX = (viewport.getWorldWidth() - (radius * 2 + 1) * TILE_SIZE) / 2f;
        float startY = (viewport.getWorldHeight() - (radius * 2 + 1) * TILE_SIZE) / 2f - 16f;

        for (int gx = -radius; gx <= radius; gx++) {
            for (int gy = -radius; gy <= radius; gy++) {
                float px = startX + (gx + radius) * TILE_SIZE;
                float py = startY + (radius - gy) * TILE_SIZE;

                batch.draw(tileTex, px, py, TILE_SIZE - 3, TILE_SIZE - 3);

                if (gx == 0 && gy == 0) {
                    batch.draw(padTex, px, py, TILE_SIZE - 3, TILE_SIZE - 3);
                }
            }
        }

        for (Asteroide a : missao.getAsteroides()) {
            drawObj(a.getX(), a.getY(), startX, startY, astTex);
        }

        for (Passageiro p : missao.getPassageiros()) {
            drawObj(p.getX(), p.getY(), startX, startY, paxTex);
        }

        for (Inimigo i : missao.getInimigos()) {
            drawObj(i.getX(), i.getY(), startX, startY, enemyTex);
        }

        Nave nave = missao.getNave();
        drawObj(nave.getX(), nave.getY(), startX, startY, shipTex);

        font.setColor(Color.WHITE);
        font.draw(batch, String.format(
                "Dif: %s | Pts: %d | Vidas: %d | A bordo: %d/%d | Restantes: %d",
                dificuldade,
                partida.getPontuacao(),
                partida.getVidas(),
                nave.getPassageiros().size(),
                nave.getCapacidade(),
                missao.getPassageiros().size()
        ), 20f, viewport.getWorldHeight() - 20f);

        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch,
                "Legenda: Azul = Nave | Amarelo = Tripulacao | Cinza = Asteroide | Vermelho = Inimigo",
                20f, viewport.getWorldHeight() - 46f);

        font.setColor(Color.CYAN);
        font.draw(batch,
                game.getSession().isLoggedIn()
                        ? "Jogador: " + game.getSession().username()
                        : "Modo convidado",
                20f, viewport.getWorldHeight() - 72f);

        font.setColor(Color.GOLD);
        font.draw(batch, hudStatus, 20f, 28f);

        if (!statusEnvio.isEmpty()) {
            font.setColor(Color.CYAN);
            font.draw(batch, statusEnvio, 20f, 54f);
        }

        desenharBotoes();
        if (mostrarRanking) desenharRanking();

        batch.end();
    }

    private void drawObj(int gx, int gy, float startX, float startY, Texture tex) {
        batch.draw(tex,
                startX + (gx + radius) * TILE_SIZE + 5f,
                startY + (radius - gy) * TILE_SIZE + 5f,
                TILE_SIZE - 13f,
                TILE_SIZE - 13f);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        tileTex.dispose();
        padTex.dispose();
        shipTex.dispose();
        paxTex.dispose();
        astTex.dispose();
        enemyTex.dispose();

        if (audioDevice != null) {
            audioDevice.dispose();
        }
    }
}
