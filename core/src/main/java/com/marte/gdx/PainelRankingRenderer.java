package com.marte.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.marte.api.RankingEntry;
import com.marte.application.Ranking;
import com.marte.application.RankingGlobal;

/** Painel de ranking (tecla G): top local e top global, com o status da busca no servidor. */
final class PainelRankingRenderer {

    private final Pincel pincel;

    PainelRankingRenderer(Pincel pincel) {
        this.pincel = pincel;
    }

    void desenhar(Ranking local, RankingGlobal global, int top) {
        float x = 250f;
        float y = 110f;
        float w = 460f;
        float h = 420f;
        pincel.painelModal(x, y, w, h);
        BitmapFont f = pincel.recursos().fonte();
        float ty = y + h - 24f;
        pincel.texto(f, "RANKING LOCAL (Top " + top + ")", x + 24f, ty, Pincel.LARANJA);
        int pos = 1;
        for (Ranking.Resultado r : local.getResultados()) {
            if (pos > top) break;
            ty -= 24f;
            pincel.texto(f, pos++ + ". " + r.piloto() + " - " + r.pontuacao(), x + 36f, ty, Color.WHITE);
        }
        ty -= 40f;
        pincel.texto(f, "RANKING GLOBAL (Top " + top + ")", x + 24f, ty, Pincel.LARANJA);
        if (global.entradas() != null) {
            for (RankingEntry e : global.entradas()) {
                ty -= 24f;
                pincel.texto(f, e.position() + ". " + e.username() + " - " + e.bestScore(), x + 36f, ty, Color.WHITE);
            }
        }
        if (!global.status().isEmpty()) {
            ty -= 24f;
            pincel.texto(f, global.status(), x + 36f, ty, Color.LIGHT_GRAY);
        }
        if (!global.dicaParaConvidado().isEmpty()) {
            ty -= 30f;
            pincel.texto(pincel.recursos().fontePequena(), global.dicaParaConvidado(), x + 36f, ty, Color.GOLD);
        }
        pincel.texto(f, "G: fechar", x + 24f, y + 28f, Color.GRAY);
    }
}
