package com.marte.gdx;

import com.badlogic.gdx.graphics.Color;
import com.marte.application.MensagensPartida;
import com.marte.application.Partida;
import com.marte.visual.SpriteMarte;

/** Painel de fim de partida: titulo, figura, resumo, status do envio e as teclas para continuar. */
final class PainelFimRenderer {

    private static final String DICA = "R: nova missao   1-4: nivel   G: ranking";

    private final Pincel pincel;

    PainelFimRenderer(Pincel pincel) {
        this.pincel = pincel;
    }

    void desenhar(Partida partida, int resgatados, String statusEnvio) {
        float x = 250f;
        float y = 190f;
        float w = 460f;
        float h = 270f;
        pincel.painelModal(x, y, w, h);
        RecursosVisuais rv = pincel.recursos();

        pincel.centralizado(rv.fonteGrande(), MensagensPartida.tituloFim(partida), x, w, y + h - 28f,
                partida.isVitoria() ? Pincel.VERDE : Pincel.VERMELHO);

        SpriteMarte figura = partida.isVitoria() ? SpriteMarte.NAVE
                : (partida.isAbortada() ? SpriteMarte.ASTRONAUTA : SpriteMarte.ALIENIGENA);
        pincel.batch().draw(rv.sprite(figura), x + w / 2f - 24f, y + 108f, 48f, 48f);

        pincel.centralizado(rv.fonte(), MensagensPartida.resumoFim(partida, resgatados), x, w, y + 96f, Color.WHITE);
        if (!statusEnvio.isEmpty()) {
            pincel.centralizado(rv.fonte(), statusEnvio, x, w, y + 68f, Color.CYAN);
        }
        pincel.centralizado(rv.fonte(), DICA, x, w, y + 36f, Color.GOLD);
    }
}
