package com.marte.domain;

import java.util.Random;

/** Strategy: decide o proximo passo de um inimigo. Devolve {dx, dy}; o {@link Inimigo} aplica os limites do tabuleiro. */
public interface ComportamentoInimigo {

    int[] proximoPasso(int x, int y, Nave alvo, Random random);
}
