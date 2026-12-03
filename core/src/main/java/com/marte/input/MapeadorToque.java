package com.marte.input;

import java.util.List;

/**
 * Traduz um toque ou clique (em coordenadas do mundo 960x640, y para cima) em um comando do jogo
 * ('w','a','s','d','c','q','r', '1'..'4' = nivel, 'g' = ranking, 'm' = menu). O mesmo layout vale
 * para PC e celular: setas no canto inferior esquerdo (polegar esquerdo) e acoes C/R/Q no canto
 * inferior direito (polegar direito). Classe pura: sem libGDX nem Android, testavel sem janela.
 */
public final class MapeadorToque {

    public static final char NENHUM = 0;

    /** Limites horizontais do tabuleiro (raio 5, casas de 44): os botoes nao podem invadi-lo. */
    public static final float TABULEIRO_ESQUERDA = 238f;
    public static final float TABULEIRO_DIREITA = 722f;

    /** Botao virtual retangular; {@code dica} e o nome da acao mostrado junto da letra (pode ser vazio). */
    public record Botao(char comando, String rotulo, String dica, float x, float y, float largura, float altura) {
        public boolean contem(float px, float py) {
            return px >= x && px < x + largura && py >= y && py < y + altura;
        }
    }

    private static final float T = 68f;

    private static final List<Botao> BOTOES = List.of(
            // Setas: cruz no canto inferior esquerdo.
            new Botao('w', "W", "", 80f, 162f, T, T),
            new Botao('a', "A", "", 10f, 92f, T, T),
            new Botao('d', "D", "", 150f, 92f, T, T),
            new Botao('s', "S", "", 80f, 22f, T, T),
            // Acoes: canto inferior direito; embarcar e a mais usada, entao e a maior.
            new Botao('c', "C", "embarcar", 846f, 22f, 104f, 104f),
            new Botao('r', "R", "reiniciar", 734f, 76f, 104f, 50f),
            new Botao('q', "Q", "encerrar", 734f, 22f, 104f, 50f),
            // Nivel, ranking e menu: alto da lateral direita.
            new Botao('1', "1  Facil", "", 734f, 492f, 216f, 44f),
            new Botao('2', "2  Medio", "", 734f, 444f, 216f, 44f),
            new Botao('3', "3  Dificil", "", 734f, 396f, 216f, 44f),
            new Botao('4', "4  Muito Dificil", "", 734f, 348f, 216f, 44f),
            new Botao('g', "G  Ranking", "", 734f, 296f, 216f, 44f),
            new Botao('m', "MENU", "", 734f, 248f, 216f, 44f));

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
