package com.marte.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Nave {
    private final String id;
    private int x;
    private int y;
    private final int capacidade;
    /** Vida em metades de coracao: 3 coracoes = 6 metades. */
    private int meiasVidas;
    private final List<Passageiro> passageiros = new ArrayList<>();

    public Nave(String id, int capacidade) {
        this(id, capacidade, 0, 0);
    }

    /** Nave que comeca na casa (x, y): a base de pouso da missao. */
    public Nave(String id, int capacidade, int x, int y) {
        this.id = id;
        this.capacidade = capacidade;
        this.meiasVidas = 6;
        this.x = x;
        this.y = y;
    }

    public String getId() { return id; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getCapacidade() { return capacidade; }
    /** Coracoes restantes, arredondando para cima (meio coracao ainda conta como vivo). */
    public int getVidas() { return (meiasVidas + 1) / 2; }
    public int getMeiasVidas() { return meiasVidas; }
    public List<Passageiro> getPassageiros() { return Collections.unmodifiableList(passageiros); }

    /** Move uma casa sem sair do tabuleiro. */
    public void moverComLimites(char direcao, Tabuleiro t) {
        moverComLimites(direcao, t.minX(), t.maxX(), t.minY(), t.maxY());
    }

    public void moverComLimites(char direcao, int minX, int maxX, int minY, int maxY) {
        switch (direcao) {
            case 'w': if (y > minY) y--; break;
            case 's': if (y < maxY) y++; break;
            case 'a': if (x > minX) x--; break;
            case 'd': if (x < maxX) x++; break;
        }
    }

    public boolean embarcar(Passageiro p) {
        if (passageiros.size() < capacidade) {
            passageiros.add(p);
            return true;
        }
        return false;
    }

    /** Colisao: perde um coracao inteiro. */
    public void perderVida() {
        meiasVidas = Math.max(0, meiasVidas - 2);
    }

    /** Atingida por um projetil: perde meio coracao. */
    public void perderMeiaVida() {
        if (meiasVidas > 0) meiasVidas--;
    }
}
