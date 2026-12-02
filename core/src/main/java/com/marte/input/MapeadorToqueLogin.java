package com.marte.input;

import java.util.List;

/** Campos e botoes da tela de login em coordenadas do mundo 960x640 (y para cima). Classe pura, testavel sem janela. */
public final class MapeadorToqueLogin {

    public enum Alvo { NENHUM, USUARIO, SENHA, CONFIRMAR, ALTERNAR_MODO, CONVIDADO }

    public record Area(Alvo alvo, float x, float y, float largura, float altura) {
        public boolean contem(float px, float py) {
            return px >= x && px < x + largura && py >= y && py < y + altura;
        }
    }

    private static final List<Area> AREAS = List.of(
            new Area(Alvo.USUARIO, 280f, 408f, 400f, 50f),
            new Area(Alvo.SENHA, 280f, 348f, 400f, 50f),
            new Area(Alvo.CONFIRMAR, 280f, 278f, 195f, 52f),
            new Area(Alvo.ALTERNAR_MODO, 485f, 278f, 195f, 52f),
            new Area(Alvo.CONVIDADO, 280f, 208f, 400f, 52f));

    private MapeadorToqueLogin() {
    }

    public static List<Area> areas() {
        return AREAS;
    }

    public static Alvo mapear(float x, float y) {
        for (Area a : AREAS) {
            if (a.contem(x, y)) return a.alvo();
        }
        return Alvo.NENHUM;
    }
}
