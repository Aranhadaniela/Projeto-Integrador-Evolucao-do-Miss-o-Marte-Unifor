package com.marte.domain;

/**
 * Limites do mapa em casas (inclusivos). A base fica dentro dele; o centro e (0,0). Objeto de valor
 * do dominio: quem precisa saber o tamanho do mapa (gerador, partida, tela) recebe um Tabuleiro em
 * vez de quatro inteiros soltos.
 */
public record Tabuleiro(int minX, int maxX, int minY, int maxY) {

    public Tabuleiro {
        if (minX > maxX || minY > maxY) throw new IllegalArgumentException("limites invertidos");
    }

    /** Mapa quadrado de (2*raio+1) x (2*raio+1) casas centrado em (0,0). */
    public static Tabuleiro quadrado(int raio) {
        return new Tabuleiro(-raio, raio, -raio, raio);
    }

    public int colunas() { return maxX - minX + 1; }
    public int linhas() { return maxY - minY + 1; }

    public boolean contem(int x, int y) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY;
    }
}
