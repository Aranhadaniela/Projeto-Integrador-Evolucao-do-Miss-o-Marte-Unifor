package com.marte.application;

import com.marte.domain.Asteroide;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Passageiro;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Missao {
    private final Nave nave;
    private final List<Passageiro> passageiros = new ArrayList<>();
    private final List<Asteroide> asteroides = new ArrayList<>();
    private final List<Inimigo> inimigos = new ArrayList<>();

    public Missao(Nave nave) {
        this.nave = nave;
    }

public Nave getNave() { return nave; }
public List<Passageiro> getPassageiros() { return java.util.Collections.unmodifiableList(passageiros); }
public List<Asteroide> getAsteroides() { return java.util.Collections.unmodifiableList(asteroides); }
public List<Inimigo> getInimigos() { return java.util.Collections.unmodifiableList(inimigos); }

    public void addPassageiro(Passageiro p) { passageiros.add(p); }
    public void addAsteroide(Asteroide a) { asteroides.add(a); }
    public void addInimigo(Inimigo i) { inimigos.add(i); }

    public boolean verificaColisao() {
        for (Asteroide a : asteroides) if (a.colideCom(nave)) return true;
        for (Inimigo i : inimigos) if (i.colideCom(nave)) return true;
        return false;
    }

    public void moverInimigos(Random random, int minX, int maxX, int minY, int maxY) {
        for (Inimigo i : inimigos) i.mover(random, minX, maxX, minY, maxY);
    }

    public Passageiro passagemNaPosicao() {
        for (Passageiro p : passageiros) {
            if (p.getX() == nave.getX() && p.getY() == nave.getY()) return p;
        }
        return null;
    }

    public boolean embarcarPassageiroNaPosicao() {
        Iterator<Passageiro> it = passageiros.iterator();
        while (it.hasNext()) {
            Passageiro p = it.next();
            if (p.getX() == nave.getX() && p.getY() == nave.getY()) {
                boolean ok = nave.embarcar(p);
                if (ok) it.remove();
                return ok;
            }
        }
        return false;
    }

    public boolean todosEmbarcados() { return passageiros.isEmpty(); }

    public boolean vitoriaAlcancada() {
        return todosEmbarcados() && nave.getX() == 0 && nave.getY() == 0;
    }
}
