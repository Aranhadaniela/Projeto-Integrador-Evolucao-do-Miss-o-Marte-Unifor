package com.marte.domain;

import java.util.Random;

public class Inimigo {
    private int x;
    private int y;
    private final TipoInimigo tipo;
    private final ComportamentoInimigo comportamento;

    /** Inimigo comum (movimento aleatorio), como na versao-base. */
    public Inimigo(int x, int y) {
        this(x, y, TipoInimigo.COMUM, new MovimentoAleatorio());
    }

    public Inimigo(int x, int y, TipoInimigo tipo, ComportamentoInimigo comportamento) {
        this.x = x;
        this.y = y;
        this.tipo = tipo;
        this.comportamento = comportamento;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public TipoInimigo getTipo() { return tipo; }

    public boolean colideCom(Nave n) {
        return n.getX() == x && n.getY() == y;
    }

    public void mover(Random random, int minX, int maxX, int minY, int maxY) {
        mover(null, random, minX, maxX, minY, maxY);
    }

    public void mover(Nave alvo, Random random, int minX, int maxX, int minY, int maxY) {
        int[] passo = comportamento.proximoPasso(x, y, alvo, random);
        x = Math.max(minX, Math.min(maxX, x + passo[0]));
        y = Math.max(minY, Math.min(maxY, y + passo[1]));
    }
}
