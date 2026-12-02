package com.marte.domain;

import java.util.Random;

/** Anda em linha reta na horizontal e inverte o sentido ao chegar a um dos limites (previsivel, nao usa sorteio). */
public class MovimentoPatrulha implements ComportamentoInimigo {

    private final int minX;
    private final int maxX;
    private int sentido = 1;

    public MovimentoPatrulha(int minX, int maxX) {
        this.minX = minX;
        this.maxX = maxX;
    }

    @Override
    public int[] proximoPasso(int x, int y, Nave alvo, Random random) {
        if (x + sentido > maxX || x + sentido < minX) sentido = -sentido;
        return new int[] {sentido, 0};
    }
}
