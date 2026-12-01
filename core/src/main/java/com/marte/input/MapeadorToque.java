package com.marte.input;

import java.util.List;

/**
 * Traduz um toque (em coordenadas do mundo 960x640, y para cima) em um comando do jogo
 * ('w','a','s','d','c','q','r', '1','2','3' = nivel, 'g' = ranking, 'm' = menu). Classe pura: sem libGDX nem Android, testavel sem janela.
 */
public final class MapeadorToque {

    public static final char NENHUM = 0;

    /** Botao virtual retangular. */
    public record Botao(char comando, String rotulo, float x, float y, float largura, float altura) {
        public boolean contem(float px, float py) {
            return px >= x && px < x + largura && py >= y && py < y + altura;
        }
    }

    private static final float T = 64f;

    private static final List<Botao> BOTOES = List.of(
            new Botao('w', "W", 818f, 222f, T, T),
            new Botao('a', "A", 746f, 150f, T, T),
            new Botao('d', "D", 890f, 150f, T, T),
            new Botao('s', "S", 818f, 78f, T, T),
            new Botao('c', "C", 818f, 330f, T, T),
            new Botao('r', "R", 818f, 410f, T, T),
            new Botao('q', "Q", 818f, 490f, T, T),
            new Botao('1', "1  Facil", 20f, 300f, 180f, 44f),
            new Botao('2', "2  Medio", 20f, 250f, 180f, 44f),
            new Botao('3', "3  Dificil", 20f, 200f, 180f, 44f),
            new Botao('g', "G  Ranking", 20f, 140f, 180f, 44f),
            new Botao('m', "MENU", 20f, 90f, 180f, 44f));

    private MapeadorToque() {
    }

    public static List<Botao> botoes() {
        return BOTOES;
    }

    /** Comando do botao sob o toque, ou {@link #NENHUM}. */
    public static char mapear(float x, float y) {
        for (Botao b : BOTOES) {
            if (b.contem(x, y)) return b.comando();
        }
        return NENHUM;
    }
}
