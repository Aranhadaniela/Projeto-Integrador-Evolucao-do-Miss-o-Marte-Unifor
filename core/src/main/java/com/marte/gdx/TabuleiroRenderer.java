package com.marte.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.marte.application.Artilharia;
import com.marte.application.ErupcoesDeGas;
import com.marte.application.Missao;
import com.marte.application.Partida;
import com.marte.domain.Asteroide;
import com.marte.domain.Inimigo;
import com.marte.domain.Passageiro;
import com.marte.domain.Projetil;
import com.marte.domain.Tabuleiro;
import com.marte.visual.CenaDaPartida;
import com.marte.visual.GeometriaTabuleiro;
import com.marte.visual.PosicaoSuave;
import com.marte.visual.SpriteMarte;
import com.marte.visual.SpritesDoJogo;

/**
 * Desenha o mapa e o que esta nele: solo, base de pouso, asteroides (com o gas do Muito Dificil),
 * tripulantes, inimigos, bolinhas e a nave. So le o estado (Partida, Missao e a cena animada);
 * nenhuma regra do jogo mora aqui.
 */
final class TabuleiroRenderer {

    private static final int[][] VIZINHAS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private final Pincel pincel;
    private final SpriteBatch batch;
    private final RecursosVisuais rv;

    TabuleiroRenderer(Pincel pincel) {
        this.pincel = pincel;
        this.batch = pincel.batch();
        this.rv = pincel.recursos();
    }

    void desenhar(GeometriaTabuleiro geo, Partida partida, Missao missao, CenaDaPartida cena) {
        solo(geo, partida, missao, cena.tempo());
        asteroides(geo, partida, missao, cena.tempo());
        passageiros(geo, missao, cena.tempo());
        inimigos(geo, partida, missao, cena);
        projeteis(geo, partida);
        nave(geo, partida, missao, cena);
    }

    private void solo(GeometriaTabuleiro geo, Partida partida, Missao missao, float tempo) {
        Tabuleiro t = geo.tabuleiro();
        float casa = geo.casa();
        pincel.retangulo(geo.inicioX() - 6f, geo.inicioY() - 6f, geo.largura() + 12f, geo.altura() + 12f, Pincel.BORDA, 0.9f);
        pincel.retangulo(geo.inicioX() - 3f, geo.inicioY() - 3f, geo.largura() + 6f, geo.altura() + 6f, Color.BLACK, 0.8f);
        for (int gx = t.minX(); gx <= t.maxX(); gx++) {
            for (int gy = t.minY(); gy <= t.maxY(); gy++) {
                int v = SpritesDoJogo.variacaoTerreno(gx, gy, RecursosVisuais.VARIACOES_TERRENO);
                batch.draw(rv.terreno(v), geo.telaX(gx), geo.telaY(gy), casa, casa);
            }
        }
        // Base de pouso: pulsa em verde quando todos ja estao a bordo.
        int bx = missao.getBaseX();
        int by = missao.getBaseY();
        if (missao.todosEmbarcados() && !partida.isEncerrada()) {
            float a = 0.35f + 0.25f * MathUtils.sin(tempo * 6f);
            pincel.retangulo(geo.telaX(bx), geo.telaY(by), casa, casa, Color.GREEN, a);
        }
        sprite(geo, SpriteMarte.BASE, bx, by, 0f, 0f, 1f);
    }

    private void asteroides(GeometriaTabuleiro geo, Partida partida, Missao missao, float tempo) {
        float casa = geo.casa();
        ErupcoesDeGas gas = partida.perigo(ErupcoesDeGas.class).orElse(null);
        for (Asteroide a : missao.getAsteroides()) {
            ErupcoesDeGas.Fase fase = gas == null ? ErupcoesDeGas.Fase.CALMO : gas.fase(a);
            float p = gas == null ? 0f : gas.progresso(a);
            float escala = 1f;
            if (fase == ErupcoesDeGas.Fase.AVISO) {
                // Aviso: o asteroide incha, treme e fica esverdeado antes de soltar o gas.
                escala = 1f + 0.12f * p + 0.04f * MathUtils.sin(tempo * 40f);
                pincel.retangulo(geo.telaX(a.getX()) + 2f, geo.telaY(a.getY()) + 2f, casa - 4f, casa - 4f,
                        Color.GREEN, 0.15f + 0.35f * p);
                bolhas(geo, a, tempo, p);
            } else if (fase == ErupcoesDeGas.Fase.ERUPCAO) {
                for (int[] d : VIZINHAS) {
                    int vx = a.getX() + d[0];
                    int vy = a.getY() + d[1];
                    if (geo.tabuleiro().contem(vx, vy)) nuvem(geo, a, vx, vy, p, tempo);
                }
            }
            float giro = tempo * 25f + (a.getX() * 37 + a.getY() * 11);
            sprite(geo, SpriteMarte.ASTEROIDE, a.getX(), a.getY(), giro, 0f, escala);
        }
    }

    /** Bolhas verdes subindo do asteroide durante o aviso. */
    private void bolhas(GeometriaTabuleiro geo, Asteroide a, float tempo, float p) {
        float cx = geo.telaX(a.getX()) + geo.casa() / 2f;
        float cy = geo.telaY(a.getY()) + geo.casa() / 2f;
        for (int k = 0; k < 6; k++) {
            float fase = (tempo * 1.6f + k / 6f) % 1f;
            float x = cx + MathUtils.sin(k * 2.1f + tempo * 3f) * geo.casa() * 0.35f;
            float y = cy + fase * geo.casa() * 0.7f;
            batch.setColor(0.5f, 1f, 0.4f, (1f - fase) * (0.4f + 0.6f * p));
            batch.draw(rv.pixel(), x - 2f, y - 2f, 4f, 4f);
        }
        batch.setColor(Color.WHITE);
    }

    /** Gas saindo do asteroide e ocupando a casa vizinha (vx, vy). */
    private void nuvem(GeometriaTabuleiro geo, Asteroide a, int vx, int vy, float p, float tempo) {
        float casa = geo.casa();
        // A nuvem sai do asteroide, cresce e se dissipa no fim da erupcao.
        float sai = Math.min(1f, p * 4f);
        float x = geo.telaX(a.getX() + (vx - a.getX()) * sai);
        float y = geo.telaY(a.getY() + (vy - a.getY()) * sai);
        float alfa = p < 0.75f ? 0.9f : 0.9f * (1f - (p - 0.75f) / 0.25f);
        pincel.retangulo(geo.telaX(vx), geo.telaY(vy), casa, casa, Color.GREEN, 0.25f * alfa);
        float tam = casa * (0.7f + 0.35f * sai + 0.05f * MathUtils.sin(tempo * 18f + vx));
        batch.setColor(1f, 1f, 1f, alfa);
        batch.draw(rv.sprite(SpriteMarte.GAS), x + (casa - tam) / 2f, y + (casa - tam) / 2f, tam, tam);
        batch.setColor(Color.WHITE);
    }

    private void passageiros(GeometriaTabuleiro geo, Missao missao, float tempo) {
        for (Passageiro p : missao.getPassageiros()) {
            float pulo = Math.abs(MathUtils.sin(tempo * 4f + p.getX() + p.getY() * 2)) * 4f * geo.escala();
            sprite(geo, SpritesDoJogo.passageiro(p), p.getX(), p.getY(), 0f, pulo, 1f);
        }
    }

    private void inimigos(GeometriaTabuleiro geo, Partida partida, Missao missao, CenaDaPartida cena) {
        PosicaoSuave naveVisual = cena.nave();
        float casa = geo.casa();
        Artilharia artilharia = partida.perigo(Artilharia.class).orElse(null);
        for (Inimigo i : missao.getInimigos()) {
            PosicaoSuave pos = cena.inimigo(i);
            if (pos == null) continue;
            float flutua = MathUtils.sin(cena.tempo() * 3f + pos.x()) * 3f * geo.escala();
            float giro = 0f;
            if (i.getTipo().atira()) {
                // Nave atiradora mira o jogador e brilha em vermelho logo antes de disparar.
                giro = SpritesDoJogo.rotacaoMirando(geo.telaX(naveVisual.x()) - geo.telaX(pos.x()),
                        geo.telaY(naveVisual.y()) - geo.telaY(pos.y()));
                flutua = 0f;
                if (artilharia != null && !partida.isEncerrada() && artilharia.prestesAAtirar(i)) {
                    float a = 0.35f + 0.35f * MathUtils.sin(cena.tempo() * 30f);
                    pincel.retangulo(geo.telaX(pos.x()) + 2f, geo.telaY(pos.y()) + 2f, casa - 4f, casa - 4f, Color.RED, a);
                }
            }
            sprite(geo, SpritesDoJogo.inimigo(i.getTipo()), pos.x(), pos.y(), giro, flutua, 1f);
        }
    }

    /** Bolinhas das naves atiradoras, com um rastro na direcao contraria ao movimento. */
    private void projeteis(GeometriaTabuleiro geo, Partida partida) {
        Texture bola = rv.sprite(SpriteMarte.BOLA);
        float meio = geo.casa() / 2f;
        float e = geo.escala();
        java.util.List<Projetil> projeteis = partida.perigo(Artilharia.class)
                .map(Artilharia::projeteis).orElse(java.util.List.of());
        for (Projetil p : projeteis) {
            for (int k = 3; k >= 1; k--) {
                float tx = p.getX() - p.getVx() * 0.035f * k;
                float ty = p.getY() - p.getVy() * 0.035f * k;
                float tam = (16f - k * 3f) * e;
                batch.setColor(1f, 0.6f, 0.2f, 0.45f - k * 0.12f);
                batch.draw(bola, geo.telaX(tx) + meio - tam / 2f, geo.telaY(ty) + meio - tam / 2f, tam, tam);
            }
            batch.setColor(Color.WHITE);
            float tam = 16f * e;
            batch.draw(bola, geo.telaX(p.getX()) + meio - tam / 2f, geo.telaY(p.getY()) + meio - tam / 2f, tam, tam);
        }
    }

    private void nave(GeometriaTabuleiro geo, Partida partida, Missao missao, CenaDaPartida cena) {
        PosicaoSuave nv = cena.nave();
        float tempo = cena.tempo();
        // Aponta para o ultimo movimento; o propulsor pisca (mais rapido em movimento).
        float freq = nv.emMovimento() ? 18f : 7f;
        SpriteMarte chama = ((int) (tempo * freq)) % 2 == 0 ? SpriteMarte.CHAMA_A : SpriteMarte.CHAMA_B;
        boolean piscando = (cena.efeitos().intensidadeTremor() > 0 || partida.isNaveInvulneravel())
                && ((int) (tempo * 20f)) % 2 == 0;
        if (!piscando) {
            sprite(geo, chama, nv.x(), nv.y(), cena.rotacaoNave(), 0f, 1f);
            sprite(geo, SpriteMarte.NAVE, nv.x(), nv.y(), cena.rotacaoNave(), 0f, 1f);
        }
        // Indicador "C!" quando a nave esta sobre um passageiro.
        if (!partida.isEncerrada() && missao.passageiroNaPosicao() != null && !nv.emMovimento()) {
            BitmapFont f = rv.fonte();
            float a = 0.6f + 0.4f * MathUtils.sin(tempo * 8f);
            f.setColor(1f, 0.85f, 0.2f, a);
            f.draw(batch, "C!", geo.telaX(nv.x()) + geo.casa() - 16f, geo.telaY(nv.y()) + geo.casa() + 6f);
        }
    }

    private void sprite(GeometriaTabuleiro geo, SpriteMarte s, float gx, float gy, float rotacao, float deslocY, float escala) {
        float tam = geo.sprite();
        float margem = (geo.casa() - tam) / 2f;
        TextureRegion r = rv.regiao(s);
        batch.draw(r, geo.telaX(gx) + margem, geo.telaY(gy) + margem + deslocY,
                tam / 2f, tam / 2f, tam, tam, escala, escala, rotacao);
    }
}
