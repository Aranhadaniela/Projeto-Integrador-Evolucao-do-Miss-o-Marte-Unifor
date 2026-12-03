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
        int[] destino = proximaPosicao(alvo, random, minX, maxX, minY, maxY);
        irPara(destino[0], destino[1]);
    }

    /**
     * Consulta o comportamento e devolve a casa {x, y} para onde o inimigo quer ir, ja dentro do
     * tabuleiro, sem se mover. Chame uma vez por turno: o comportamento pode guardar estado.
     */
    public int[] proximaPosicao(Nave alvo, Random random, int minX, int maxX, int minY, int maxY) {
        int[] passo = comportamento.proximoPasso(x, y, alvo, random);
        return new int[] {
                Math.max(minX, Math.min(maxX, x + passo[0])),
                Math.max(minY, Math.min(maxY, y + passo[1]))};
    }

    public void irPara(int novoX, int novoY) {
        x = novoX;
        y = novoY;
    }

    public boolean ocupa(int cx, int cy) {
        return x == cx && y == cy;
    }
}
