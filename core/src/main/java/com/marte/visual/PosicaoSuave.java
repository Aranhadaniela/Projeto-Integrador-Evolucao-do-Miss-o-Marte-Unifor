package com.marte.visual;

/**
 * Posicao exibida de um elemento, que desliza ate a posicao logica (em casas do tabuleiro) em vez de
 * saltar. O dominio continua discreto; so a apresentacao e animada. Classe pura e testavel.
 */
public class PosicaoSuave {

    /** Distancia (em casas) acima da qual a posicao salta direto, por exemplo ao reiniciar. */
    static final float DISTANCIA_SALTO = 2.5f;

    private final float velocidade;
    private float x;
    private float y;
    private float alvoX;
    private float alvoY;

    /** @param velocidade casas por segundo */
    public PosicaoSuave(float x, float y, float velocidade) {
        this.velocidade = velocidade;
        teleportar(x, y);
    }

    public void teleportar(float x, float y) {
        this.x = x;
        this.y = y;
        this.alvoX = x;
        this.alvoY = y;
    }

    public void irPara(float novoX, float novoY) {
        if (Math.abs(novoX - x) + Math.abs(novoY - y) > DISTANCIA_SALTO) {
            teleportar(novoX, novoY);
        } else {
            alvoX = novoX;
            alvoY = novoY;
        }
    }

    /** Avanca a animacao em {@code delta} segundos. */
    public void atualizar(float delta) {
        float passo = velocidade * Math.max(0f, delta);
        x = aproximar(x, alvoX, passo);
        y = aproximar(y, alvoY, passo);
    }

    private static float aproximar(float atual, float alvo, float passo) {
        if (Math.abs(alvo - atual) <= passo) return alvo;
        return atual + Math.signum(alvo - atual) * passo;
    }

    public boolean emMovimento() {
        return x != alvoX || y != alvoY;
    }

    public float x() { return x; }
    public float y() { return y; }
}
