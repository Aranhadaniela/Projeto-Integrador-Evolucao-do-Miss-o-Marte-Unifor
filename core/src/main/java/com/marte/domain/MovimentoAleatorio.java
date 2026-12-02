package com.marte.domain;

import java.util.Random;

/** Comportamento original: um passo em direcao aleatoria. */
public class MovimentoAleatorio implements ComportamentoInimigo {

    @Override
    public int[] proximoPasso(int x, int y, Nave alvo, Random random) {
        switch (random.nextInt(4)) {
            case 0: return new int[] {1, 0};
            case 1: return new int[] {-1, 0};
            case 2: return new int[] {0, 1};
            default: return new int[] {0, -1};
        }
    }
}
