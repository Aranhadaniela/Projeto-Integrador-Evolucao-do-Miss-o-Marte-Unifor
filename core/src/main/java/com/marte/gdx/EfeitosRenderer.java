package com.marte.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.marte.visual.EfeitosVisuais;
import com.marte.visual.GeometriaTabuleiro;
import java.util.EnumMap;
import java.util.Map;

/**
 * Desenha os efeitos visuais (pontos flutuando, explosao, brilho). Cada tipo de efeito tem seu desenho
 * num mapa tipo -> desenho, como o SpritesDoJogo faz com sprites: um efeito novo e uma entrada nova,
 * sem switch na tela (OCP).
 */
final class EfeitosRenderer {

    /** Como desenhar um efeito com centro (cx, cy), em pixels do mundo, e progresso t (0 a 1). */
    @FunctionalInterface
    interface DesenhoDeEfeito {
        void desenhar(EfeitosVisuais.Efeito e, float cx, float cy, float t, float escala);
    }

    private final Pincel pincel;
    private final Map<EfeitosVisuais.Tipo, DesenhoDeEfeito> desenhos = new EnumMap<>(EfeitosVisuais.Tipo.class);

    EfeitosRenderer(Pincel pincel) {
        this.pincel = pincel;
        desenhos.put(EfeitosVisuais.Tipo.TEXTO, this::texto);
        desenhos.put(EfeitosVisuais.Tipo.EXPLOSAO, this::explosao);
        desenhos.put(EfeitosVisuais.Tipo.BRILHO, this::brilho);
    }

    void desenhar(EfeitosVisuais efeitos, GeometriaTabuleiro geo) {
        float meio = geo.casa() / 2f;
        for (EfeitosVisuais.Efeito e : efeitos.ativos()) {
            DesenhoDeEfeito d = desenhos.get(e.tipo());
            if (d != null) d.desenhar(e, geo.telaX(e.x()) + meio, geo.telaY(e.y()) + meio, e.progresso(), geo.escala());
        }
        pincel.batch().setColor(Color.WHITE);
    }

    private void texto(EfeitosVisuais.Efeito e, float cx, float cy, float t, float escala) {
        BitmapFont f = pincel.recursos().fonte();
        f.setColor(1f, 0.85f, 0.2f, 1f - t);
        f.draw(pincel.batch(), e.texto(), cx - 12f, cy + (26f + t * 34f) * escala);
    }

    private void explosao(EfeitosVisuais.Efeito e, float cx, float cy, float t, float escala) {
        for (int k = 0; k < 14; k++) {
            float ang = k * MathUtils.PI2 / 14f;
            float dist = (6f + t * 34f) * escala;
            float tam = (7f * (1f - t) + 2f) * escala;
            pincel.batch().setColor(1f, 0.55f - 0.4f * t, 0.1f, 1f - t);
            pincel.batch().draw(pincel.recursos().pixel(), cx + MathUtils.cos(ang) * dist - tam / 2f,
                    cy + MathUtils.sin(ang) * dist - tam / 2f, tam, tam);
        }
    }

    private void brilho(EfeitosVisuais.Efeito e, float cx, float cy, float t, float escala) {
        for (int k = 0; k < 10; k++) {
            float ang = k * MathUtils.PI2 / 10f + t * 2f;
            float dist = (10f + t * 22f) * escala;
            pincel.batch().setColor(0.6f, 1f, 0.6f, 1f - t);
            pincel.batch().draw(pincel.recursos().pixel(), cx + MathUtils.cos(ang) * dist - 2f,
                    cy + MathUtils.sin(ang) * dist - 2f, 4f, 4f);
        }
    }
}
