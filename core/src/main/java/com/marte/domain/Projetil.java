package com.marte.domain;

/**
 * Bolinha disparada por uma nave atiradora. Anda em linha reta, em tempo real, com posicao em casas
 * do tabuleiro (fracionaria). Classe pura do dominio.
 */
public class Projetil {

    private float x;
    private float y;
    private final float vx;
    private final float vy;

    /** @param vx velocidade em casas por segundo no eixo x (idem vy) */
    public Projetil(float x, float y, float vx, float vy) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
    }

    public void avancar(float segundos) {
        x += vx * segundos;
        y += vy * segundos;
    }

    /** Verdadeiro se o centro do projetil esta a ate {@code raio} casas do centro da casa (cx, cy). */
    public boolean atinge(int cx, int cy, float raio) {
        float dx = x - cx;
        float dy = y - cy;
        return dx * dx + dy * dy <= raio * raio;
    }

    public int casaX() { return Math.round(x); }
    public int casaY() { return Math.round(y); }
    public float getX() { return x; }
    public float getY() { return y; }
    public float getVx() { return vx; }
    public float getVy() { return vy; }
}
