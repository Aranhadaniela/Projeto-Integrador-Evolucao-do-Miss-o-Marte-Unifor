package com.marte.domain;

import java.util.Random;

/** Aproxima-se da nave pelo eixo de maior distancia, mas so se move a cada segundo turno (a nave consegue fugir). */
public class MovimentoPerseguidor implements ComportamentoInimigo {

    private boolean descansando;

    @Override
    public int[] proximoPasso(int x, int y, Nave alvo, Random random) {
        descansando = !descansando;
        if (descansando || alvo == null) return new int[] {0, 0};

        int dx = alvo.getX() - x;
        int dy = alvo.getY() - y;
        if (Math.abs(dx) >= Math.abs(dy)) return new int[] {Integer.signum(dx), 0};
        return new int[] {0, Integer.signum(dy)};
    }
}
