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
import com.marte.application.Missao;
import com.marte.domain.Asteroide;
import com.marte.domain.Astronauta;
import com.marte.domain.Dificuldade;
import com.marte.domain.Engenheiro;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Passageiro;
import com.marte.domain.Professor;
import java.util.Random;

public class GameScreen extends ScreenAdapter {
    private static final float TILE_SIZE = 46f;
    private static final int SAMPLE_RATE = 22050;

    private final MissaoMarteGame game;
    private final Dificuldade dificuldade;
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
    private int score;
    private String hudStatus;
    private boolean finished;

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
            return Gdx.audio != null ? Gdx.audio.newAudioDevice(SAMPLE_RATE, true) : null;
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
            // Ignora falhas de dispositivo de audio em ambientes sem placa de som
        }
    }

    private Texture box(Color fill, Color border) {
        Pixmap pm = new Pixmap(36, 36, Pixmap.Format.RGBA8888);
        pm.setColor(fill);
        pm.fill();
        pm.setColor(border);
        pm.drawRectangle(0, 0, 35, 35);
        pm.drawRectangle(1, 1, 33, 33);
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    private void resetMatch() {
        this.missao = new Missao(new Nave("A-1", 5));
        this.score = (dificuldade == Dificuldade.FACIL) ? 30 : (dificuldade == Dificuldade.DIFICIL ? 45 : 20);
        this.hudStatus = "WASD/Setas: mover | C: embarcar | R: reiniciar | Base (0,0) em verde";
        this.finished = false;

        int totalPax = (dificuldade == Dificuldade.FACIL) ? 4 : 5;
        int hazards = (dificuldade == Dificuldade.FACIL) ? 1 : (dificuldade == Dificuldade.DIFICIL ? 3 : 2);

        while (missao.getPassageiros().size() < totalPax) {
            int x = random.nextInt(radius * 2 + 1) - radius;
            int y = random.nextInt(radius * 2 + 1) - radius;
            if ((x == 0 && y == 0) || occupied(x, y)) continue;
            int i = missao.getPassageiros().size();
            if (i % 5 == 4) missao.addPassageiro(new Astronauta("Ast. Maria", x, y));
            else if (i % 2 == 1) missao.addPassageiro(new Engenheiro("Eng. " + i, x, y));
            else missao.addPassageiro(new Professor("Prof. " + i, x, y));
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
    }

    private boolean occupied(int x, int y) {
        Nave n = missao.getNave();
        if (n.getX() == x && n.getY() == y) return true;
        for (Passageiro p : missao.getPassageiros()) if (p.getX() == x && p.getY() == y) return true;
        for (Asteroide a : missao.getAsteroides()) if (a.getX() == x && a.getY() == y) return true;
        for (Inimigo i : missao.getInimigos()) if (i.getX() == x && i.getY() == y) return true;
        return false;
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            resetMatch();
            playTone(520.0, 0.08, 0.25);
            return;
        }
        if (finished) return;

        Nave nave = missao.getNave();
        char dir = 0;
        if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) dir = 'w';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) dir = 's';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.A) || Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) dir = 'a';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.D) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) dir = 'd';

        boolean acted = false;
        if (dir != 0) {
            nave.moverComLimites(dir, -radius, radius, -radius, radius);
            score--;
            acted = true;
            playTone(330.0, 0.05, 0.2);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.C)) {
            Passageiro p = missao.passageiroNaPosicao();
            if (p != null && missao.embarcarPassageiroNaPosicao()) {
                score += p.getPontuacao();
                hudStatus = "Resgatou " + p.getNome() + " (+" + p.getPontuacao() + " pts)";
                playTone(660.0, 0.12, 0.3);
            } else {
                hudStatus = "Sem passageiro aqui ou nave cheia.";
                playTone(220.0, 0.07, 0.2);
            }
            acted = true;
        }

        if (acted) {
            missao.moverInimigos(random, -radius, radius, -radius, radius);
            if (missao.verificaColisao()) {
                nave.perderVida();
                hudStatus = "Colisao! Vidas restantes: " + nave.getVidas();
                playTone(150.0, 0.18, 0.35);
            }
            if (nave.getVidas() <= 0 || score <= 0) {
                finished = true;
                hudStatus = "Derrota! Pressione R para tentar de novo.";
                playTone(130.0, 0.28, 0.35);
            } else if (missao.vitoriaAlcancada()) {
                finished = true;
                hudStatus = "Vitoria em (0,0)! Pressione R para jogar de novo.";
                playTone(880.0, 0.22, 0.35);
            } else if (missao.todosEmbarcados()) {
                hudStatus = "Todos a bordo! Volte para a base (0,0).";
            }
        }
    }

    @Override
    public void render(float delta) {
        handleInput();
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
                if (gx == 0 && gy == 0) batch.draw(padTex, px, py, TILE_SIZE - 3, TILE_SIZE - 3);
            }
        }
        for (Asteroide a : missao.getAsteroides()) drawObj(a.getX(), a.getY(), startX, startY, astTex);
        for (Passageiro p : missao.getPassageiros()) drawObj(p.getX(), p.getY(), startX, startY, paxTex);
        for (Inimigo i : missao.getInimigos()) drawObj(i.getX(), i.getY(), startX, startY, enemyTex);
        Nave nave = missao.getNave();
        drawObj(nave.getX(), nave.getY(), startX, startY, shipTex);

        font.setColor(Color.WHITE);
        font.draw(batch, String.format("Dif: %s | Pts: %d | Vidas: %d | A bordo: %d/%d | Restantes: %d",
                dificuldade, score, nave.getVidas(), nave.getPassageiros().size(),
                nave.getCapacidade(), missao.getPassageiros().size()),
                20f, viewport.getWorldHeight() - 20f);

        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "Legenda: Azul = Nave | Amarelo = Tripulacao | Cinza = Asteroide | Vermelho = Inimigo",
                20f, viewport.getWorldHeight() - 46f);

        font.setColor(Color.GOLD);
        font.draw(batch, hudStatus, 20f, 28f);
        batch.end();
    }

    private void drawObj(int gx, int gy, float startX, float startY, Texture tex) {
        batch.draw(tex, startX + (gx + radius) * TILE_SIZE + 5f,
                startY + (radius - gy) * TILE_SIZE + 5f, TILE_SIZE - 13f, TILE_SIZE - 13f);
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
