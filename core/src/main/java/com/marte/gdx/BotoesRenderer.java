package com.marte.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.marte.input.MapeadorToque;

/** Botoes virtuais (mesmo layout no PC e no celular); as posicoes vem do {@link MapeadorToque}. */
final class BotoesRenderer {

    private final Pincel pincel;

    BotoesRenderer(Pincel pincel) {
        this.pincel = pincel;
    }

    /** {@code nivelAtual} e {@code rankingAberto} destacam o botao correspondente. */
    void desenhar(char nivelAtual, boolean rankingAberto) {
        BitmapFont f = pincel.recursos().fonte();
        BitmapFont pequena = pincel.recursos().fontePequena();
        for (MapeadorToque.Botao b : MapeadorToque.botoes()) {
            boolean atual = b.comando() == nivelAtual || (b.comando() == 'g' && rankingAberto);
            pincel.retangulo(b.x(), b.y(), b.largura(), b.altura(), atual ? Pincel.BORDA : Pincel.PAINEL, atual ? 0.85f : 1f);
            pincel.moldura(b.x(), b.y(), b.largura(), b.altura(), Pincel.BORDA);
            Color cor = atual ? Color.WHITE : Pincel.TEXTO_BOTAO;
            float letraLargura = pincel.larguraTexto(f, b.rotulo());
            float letraAltura = pincel.alturaTexto(f, b.rotulo());
            float meioY = b.y() + (b.altura() + letraAltura) / 2f;
            if (b.largura() > 150f) {
                // Botoes largos (nivel, ranking, menu): texto alinhado a esquerda.
                pincel.texto(f, b.rotulo(), b.x() + 14f, meioY, cor);
            } else if (b.dica().isEmpty()) {
                pincel.texto(f, b.rotulo(), b.x() + (b.largura() - letraLargura) / 2f, meioY, cor);
            } else if (b.altura() >= 80f) {
                // Botao grande: letra em cima, nome da acao embaixo.
                pincel.centralizado(f, b.rotulo(), b.x(), b.largura(), b.y() + b.altura() / 2f + 18f, cor);
                pincel.centralizado(pequena, b.dica(), b.x(), b.largura(), b.y() + b.altura() / 2f - 10f, Color.LIGHT_GRAY);
            } else {
                // Botao baixo: letra e nome lado a lado.
                float dicaLargura = pincel.larguraTexto(pequena, b.dica());
                float x0 = b.x() + (b.largura() - (letraLargura + 8f + dicaLargura)) / 2f;
                pincel.texto(f, b.rotulo(), x0, meioY, cor);
                pincel.texto(pequena, b.dica(), x0 + letraLargura + 8f,
                        b.y() + (b.altura() + pincel.alturaTexto(pequena, b.dica())) / 2f, Color.LIGHT_GRAY);
            }
        }
    }
}
