package com.marte.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import com.marte.visual.SpriteMarte;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * Recursos graficos compartilhados pelas telas: texturas dos sprites (geradas a partir de
 * {@link SpriteMarte}), solo marciano, ceu de fundo e fontes. E criado uma vez em
 * {@code MissaoMarteGame.create()} e liberado uma vez em {@code dispose()}, entao as telas nao
 * recriam nem liberam texturas a cada troca (ciclo de vida dos recursos centralizado).
 */
public class RecursosVisuais implements Disposable {

    public static final int VARIACOES_TERRENO = 6;

    private final Map<SpriteMarte, Texture> sprites = new EnumMap<>(SpriteMarte.class);
    private final Map<SpriteMarte, TextureRegion> regioes = new EnumMap<>(SpriteMarte.class);
    private final Texture[] terreno = new Texture[VARIACOES_TERRENO];
    private final Texture fundo;
    private final Texture pixel;
    private final BitmapFont fonte;
    private final BitmapFont fonteGrande;
    private final BitmapFont fontePequena;

    public RecursosVisuais() {
        for (SpriteMarte s : SpriteMarte.values()) {
            Texture t = texturaDe(s);
            sprites.put(s, t);
            regioes.put(s, new TextureRegion(t));
        }
        for (int i = 0; i < VARIACOES_TERRENO; i++) {
            terreno[i] = criarTerreno(i);
        }
        this.fundo = criarFundo();
        this.pixel = criarPixel();

        this.fonte = new BitmapFont();
        this.fonte.getData().setScale(1.15f);
        this.fonteGrande = new BitmapFont();
        this.fonteGrande.getData().setScale(2.6f);
        this.fontePequena = new BitmapFont();
        this.fontePequena.getData().setScale(0.95f);
        for (BitmapFont f : new BitmapFont[] {fonte, fonteGrande, fontePequena}) {
            f.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            f.setUseIntegerPositions(false);
        }
    }

    public Texture sprite(SpriteMarte s) { return sprites.get(s); }
    public TextureRegion regiao(SpriteMarte s) { return regioes.get(s); }
    public Texture terreno(int variacao) { return terreno[variacao]; }
    public Texture fundo() { return fundo; }
    /** Textura branca 1x1 para paineis e particulas (colorida com batch.setColor). */
    public Texture pixel() { return pixel; }
    public BitmapFont fonte() { return fonte; }
    public BitmapFont fonteGrande() { return fonteGrande; }
    public BitmapFont fontePequena() { return fontePequena; }

    private static Texture texturaDe(SpriteMarte s) {
        Pixmap pm = new Pixmap(s.largura(), s.altura(), Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        for (int y = 0; y < s.altura(); y++) {
            for (int x = 0; x < s.largura(); x++) {
                pm.drawPixel(x, y, s.cor(x, y));
            }
        }
        return texturaPixelada(pm);
    }

    /** Casa de solo marciano 16x16: ferrugem com graos, pedrinhas e, em uma variacao, uma cratera. */
    private static Texture criarTerreno(int variacao) {
        Random r = new Random(1977L + variacao * 31L);
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        Color base = Color.valueOf("b5502c");
        Color escuro = Color.valueOf("8f3b20");
        Color claro = Color.valueOf("d06a3a");
        Color poeira = Color.valueOf("e08b55");
        pm.setColor(base);
        pm.fill();
        for (int i = 0; i < 46; i++) {
            float sorteio = r.nextFloat();
            pm.setColor(sorteio < 0.45f ? escuro : (sorteio < 0.85f ? claro : poeira));
            pm.drawPixel(r.nextInt(16), r.nextInt(16));
        }
        if (variacao % 2 == 1) {
            int px = 3 + r.nextInt(9);
            int py = 3 + r.nextInt(9);
            pm.setColor(Color.valueOf("6e2c17"));
            pm.drawPixel(px, py);
            pm.drawPixel(px + 1, py);
            pm.setColor(Color.valueOf("e7a070"));
            pm.drawPixel(px, py - 1);
        }
        if (variacao == 2) {
            pm.setColor(escuro);
            pm.fillCircle(8, 8, 4);
            pm.setColor(Color.valueOf("a3462a"));
            pm.fillCircle(8, 9, 3);
            pm.setColor(poeira);
            pm.drawLine(5, 4, 10, 4);
        }
        // Borda sutil para enxergar a grade do tabuleiro.
        pm.setColor(Color.valueOf("7a3019"));
        pm.drawLine(0, 15, 15, 15);
        pm.drawLine(15, 0, 15, 15);
        return texturaPixelada(pm);
    }

    /** Ceu noturno de Marte: degrade, estrelas, a lua Fobos e dunas no horizonte (480x320, ampliado 2x). */
    private static Texture criarFundo() {
        int w = 480;
        int h = 320;
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        Color topo = Color.valueOf("0b0717");
        Color horizonte = Color.valueOf("3a1424");
        Color c = new Color();
        for (int y = 0; y < h; y++) {
            float t = (float) y / h; // 0 no topo, 1 embaixo
            c.set(topo).lerp(horizonte, t * t);
            pm.setColor(c);
            pm.drawLine(0, y, w - 1, y);
        }
        Random r = new Random(42L);
        for (int i = 0; i < 260; i++) {
            float brilho = 0.35f + r.nextFloat() * 0.65f;
            pm.setColor(brilho, brilho, Math.min(1f, brilho + 0.1f), 1f);
            pm.drawPixel(r.nextInt(w), r.nextInt(h * 3 / 4));
        }
        // Fobos (lua de Marte).
        pm.setColor(Color.valueOf("8d7f74"));
        pm.fillCircle(415, 52, 18);
        pm.setColor(Color.valueOf("6b5f57"));
        pm.fillCircle(408, 47, 5);
        pm.fillCircle(423, 60, 3);
        pm.setColor(Color.valueOf("b3a497"));
        pm.fillCircle(420, 45, 2);
        // A Terra, um pontinho azul.
        pm.setColor(Color.valueOf("5b9bff"));
        pm.fillCircle(70, 40, 2);
        // Dunas em duas camadas.
        desenharDunas(pm, w, h, 0.78f, 18f, 0.031f, Color.valueOf("5a1f17"), r);
        desenharDunas(pm, w, h, 0.88f, 12f, 0.047f, Color.valueOf("7a2c1c"), r);
        return texturaPixelada(pm);
    }

    private static void desenharDunas(Pixmap pm, int w, int h, float nivel, float amplitude,
                                      float frequencia, Color cor, Random r) {
        float fase = r.nextFloat() * 10f;
        pm.setColor(cor);
        for (int x = 0; x < w; x++) {
            int topo = (int) (h * nivel + Math.sin(x * frequencia + fase) * amplitude
                    + Math.sin(x * frequencia * 2.7f) * amplitude * 0.3f);
            pm.drawLine(x, topo, x, h - 1);
        }
    }

    private static Texture criarPixel() {
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    private static Texture texturaPixelada(Pixmap pm) {
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        return t;
    }

    @Override
    public void dispose() {
        for (Texture t : sprites.values()) t.dispose();
        for (Texture t : terreno) t.dispose();
        fundo.dispose();
        pixel.dispose();
        fonte.dispose();
        fonteGrande.dispose();
        fontePequena.dispose();
    }
}
