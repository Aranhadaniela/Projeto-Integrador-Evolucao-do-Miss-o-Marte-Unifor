package com.marte.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.marte.application.Missao;
import com.marte.application.Partida;
import com.marte.domain.Dificuldade;
import com.marte.domain.Nave;
import com.marte.domain.Passageiro;
import com.marte.domain.TipoInimigo;
import com.marte.visual.SpriteMarte;
import com.marte.visual.SpritesDoJogo;
import java.util.List;

/**
 * HUD da partida: barra do topo (nivel, piloto, pontos, movimentos, coracoes, compartimentos), a
 * mensagem de status e a legenda da esquerda. So desenha o que a Partida e a Missao informam.
 */
final class HudRenderer {

    private static final float LEGENDA_TOPO = 562f;

    private final Pincel pincel;
    private final SpriteBatch batch;
    private final RecursosVisuais rv;

    HudRenderer(Pincel pincel) {
        this.pincel = pincel;
        this.batch = pincel.batch();
        this.rv = pincel.recursos();
    }

    void desenhar(Partida partida, Missao missao, Dificuldade dificuldade, String piloto, String status) {
        barraDoTopo(partida, missao, dificuldade, piloto);
        // Mensagem de status logo acima do tabuleiro (a parte de baixo e dos controles).
        pincel.centralizado(rv.fonte(), status, 0f, Pincel.LARGURA_MUNDO, 556f, Color.GOLD);
        legenda(dificuldade);
    }

    private void barraDoTopo(Partida partida, Missao missao, Dificuldade dificuldade, String piloto) {
        pincel.retangulo(10f, 570f, Pincel.LARGURA_MUNDO - 20f, 64f, Pincel.PAINEL, 1f);
        pincel.retangulo(10f, 570f, Pincel.LARGURA_MUNDO - 20f, 2f, Pincel.BORDA, 1f);

        BitmapFont f = rv.fonte();
        pincel.texto(f, "MISSAO MARTE", 22f, 625f, Pincel.LARANJA);
        pincel.texto(f, "Nivel: " + dificuldade, 200f, 625f, Color.WHITE);
        pincel.texto(f, "Piloto: " + piloto, 400f, 625f, Color.CYAN);
        pincel.texto(f, "Pontos: " + partida.getPontuacao(), 22f, 597f, Color.GOLD);
        pincel.texto(f, "Movimentos: " + partida.getMovimentos(), 200f, 597f, Color.LIGHT_GRAY);

        pincel.texto(f, "Vidas", 600f, 625f, Color.WHITE);
        coracoes(partida.getMeiasVidas(), 600f, 578f);

        // Passageiros a bordo em compartimentos.
        Nave nave = missao.getNave();
        pincel.texto(f, "A bordo " + nave.getPassageiros().size() + "/" + nave.getCapacidade()
                + "   Restantes: " + missao.getPassageiros().size(), 700f, 625f, Color.WHITE);
        List<Passageiro> bordo = nave.getPassageiros();
        for (int i = 0; i < nave.getCapacidade(); i++) {
            float x = 700f + i * 30f;
            pincel.retangulo(x, 576f, 26f, 26f, Color.BLACK, 0.6f);
            pincel.retangulo(x, 576f, 26f, 1f, Pincel.BORDA, 1f);
            if (i < bordo.size()) {
                batch.draw(rv.sprite(SpritesDoJogo.passageiro(bordo.get(i))), x + 1f, 577f, 24f, 24f);
            }
        }
    }

    /** Tres coracoes; cada metade vale um acerto de disparo ou gas (colisao tira um inteiro). */
    private void coracoes(int meias, float x, float y) {
        TextureRegion coracao = rv.regiao(SpriteMarte.CORACAO);
        float w = 24f;
        float h = 21f;
        for (int i = 0; i < 3; i++) {
            float cx = x + i * 28f;
            batch.setColor(0.25f, 0.25f, 0.25f, 0.8f);
            batch.draw(coracao, cx, y, w, h);
            batch.setColor(Color.WHITE);
            int cheias = meias - i * 2;
            if (cheias >= 2) {
                batch.draw(coracao, cx, y, w, h);
            } else if (cheias == 1) {
                int metade = coracao.getRegionWidth() / 2;
                batch.draw(coracao.getTexture(), cx, y, w / 2f, h,
                        0, 0, metade, coracao.getRegionHeight(), false, false);
            }
        }
        batch.setColor(Color.WHITE);
    }

    private void legenda(Dificuldade dificuldade) {
        int linhasPerigo = 2 + TipoInimigo.values().length + (dificuldade.asteroidesComGas() ? 1 : 0);
        float altura = 10f + 3 * 22f + 26f + 26f + linhasPerigo * 22f + 16f;
        pincel.retangulo(10f, LEGENDA_TOPO - altura, 210f, altura, Pincel.PAINEL, 1f);

        BitmapFont f = rv.fontePequena();
        float y = LEGENDA_TOPO - 10f;
        pincel.texto(f, "TRIPULACAO", 20f, y, Pincel.LARANJA);
        y = linha(SpriteMarte.ASTRONAUTA, "Astronauta  +20", y);
        y = linha(SpriteMarte.ENGENHEIRO, "Engenheiro  +15", y);
        y = linha(SpriteMarte.PROFESSOR, "Professor   +10", y);
        y -= 26f;
        pincel.texto(f, "PERIGOS (-1 vida)", 20f, y, Pincel.LARANJA);
        y = linha(SpriteMarte.ASTEROIDE, "Asteroide", y);
        for (TipoInimigo t : TipoInimigo.values()) {
            y = linha(SpritesDoJogo.inimigo(t), SpritesDoJogo.nomeInimigo(t), y);
        }
        y = linha(SpriteMarte.BOLA, "Disparo (-1/2 vida)", y);
        if (dificuldade.asteroidesComGas()) linha(SpriteMarte.GAS, "Gas ao lado (-1/2)", y);
    }

    private float linha(SpriteMarte s, String texto, float y) {
        float novaY = y - 22f;
        batch.draw(rv.sprite(s), 20f, novaY - 16f, 20f, 20f);
        pincel.texto(rv.fontePequena(), texto, 46f, novaY, Color.WHITE);
        return novaY;
    }
}
