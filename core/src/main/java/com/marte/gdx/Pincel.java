package com.marte.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Primitivas de desenho comuns as telas e renderizadores (retangulo, painel, texto centralizado) e as
 * cores do tema. Pure Fabrication: evita que cada renderizador repita o mesmo codigo e concentra o uso
 * do SpriteBatch (baixo acoplamento). Nao cria objetos por quadro.
 */
public final class Pincel {

    public static final float LARGURA_MUNDO = 960f;
    public static final float ALTURA_MUNDO = 640f;

    public static final Color LARANJA = Color.valueOf("ff8a3d");
    public static final Color BORDA = Color.valueOf("c2552d");
    public static final Color PAINEL = new Color(0.05f, 0.03f, 0.09f, 0.72f);
    public static final Color FUNDO_PAINEL = new Color(0.07f, 0.04f, 0.11f, 1f);
    public static final Color TEXTO_BOTAO = Color.valueOf("ffd2b0");
    public static final Color VERDE = Color.valueOf("7CFC9A");
    public static final Color VERMELHO = Color.valueOf("ff6b5a");

    private final SpriteBatch batch;
    private final RecursosVisuais rv;
    private final GlyphLayout layout = new GlyphLayout();

    public Pincel(SpriteBatch batch, RecursosVisuais rv) {
        this.batch = batch;
        this.rv = rv;
    }

    public SpriteBatch batch() { return batch; }
    public RecursosVisuais recursos() { return rv; }

    public void retangulo(float x, float y, float w, float h, Color cor, float alfa) {
        batch.setColor(cor.r, cor.g, cor.b, cor.a * alfa);
        batch.draw(rv.pixel(), x, y, w, h);
        batch.setColor(Color.WHITE);
    }

    /** Contorno de 2 px. */
    public void moldura(float x, float y, float w, float h, Color cor) {
        retangulo(x, y, w, 2f, cor, 1f);
        retangulo(x, y + h - 2f, w, 2f, cor, 1f);
        retangulo(x, y, 2f, h, cor, 1f);
        retangulo(x + w - 2f, y, 2f, h, cor, 1f);
    }

    /** Escurece a tela e desenha um painel com borda (fim de partida, ranking). */
    public void painelModal(float x, float y, float w, float h) {
        retangulo(0f, 0f, LARGURA_MUNDO, ALTURA_MUNDO, Color.BLACK, 0.45f);
        retangulo(x - 3f, y - 3f, w + 6f, h + 6f, BORDA, 1f);
        retangulo(x, y, w, h, FUNDO_PAINEL, 0.96f);
    }

    public float larguraTexto(BitmapFont f, String texto) {
        layout.setText(f, texto);
        return layout.width;
    }

    public float alturaTexto(BitmapFont f, String texto) {
        layout.setText(f, texto);
        return layout.height;
    }

    public void texto(BitmapFont f, String texto, float x, float y, Color cor) {
        f.setColor(cor);
        f.draw(batch, texto, x, y);
    }

    /** Texto centralizado na faixa [x, x + largura]. */
    public void centralizado(BitmapFont f, String texto, float x, float largura, float y, Color cor) {
        texto(f, texto, x + (largura - larguraTexto(f, texto)) / 2f, y, cor);
    }
}
