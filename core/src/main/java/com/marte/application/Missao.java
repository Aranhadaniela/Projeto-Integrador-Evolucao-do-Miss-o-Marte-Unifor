
package com.marte.application;

import com.marte.domain.Asteroide;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Passageiro;

import java.util.ArrayList;
import java.util.Collections;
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

    public Nave getNave() {
        return nave;
    }

    public List<Passageiro> getPassageiros() {
        return Collections.unmodifiableList(passageiros);
    }

    public List<Asteroide> getAsteroides() {
        return Collections.unmodifiableList(asteroides);
    }

    public List<Inimigo> getInimigos() {
        return Collections.unmodifiableList(inimigos);
    }

    public void addPassageiro(Passageiro passageiro) {
        passageiros.add(passageiro);
    }

    public void addAsteroide(Asteroide asteroide) {
        asteroides.add(asteroide);
    }

    public void addInimigo(Inimigo inimigo) {
        inimigos.add(inimigo);
    }

    public boolean verificaColisao() {

        for (Asteroide asteroide : asteroides) {
            if (asteroide.colideCom(nave)) {
                return true;
            }
        }

        for (Inimigo inimigo : inimigos) {
            if (inimigo.colideCom(nave)) {
                return true;
            }
        }

        return false;
    }

    public void moverInimigos(
            Random random,
            int minX,
            int maxX,
            int minY,
            int maxY) {

        for (Inimigo inimigo : inimigos) {
            int[] destino = inimigo.proximaPosicao(nave, random, minX, maxX, minY, maxY);
            if (!outroInimigoEm(inimigo, destino[0], destino[1])) {
                inimigo.irPara(destino[0], destino[1]);
            }
        }
    }

    /**
     * Dois inimigos nunca dividem a mesma casa: se o destino ja esta ocupado por outro, este espera
     * o turno. Sem isso, dois perseguidores que se encontram passam a andar juntos e um "some" embaixo
     * do outro.
     */
    private boolean outroInimigoEm(Inimigo quem, int x, int y) {
        for (Inimigo outro : inimigos) {
            if (outro != quem && outro.ocupa(x, y)) return true;
        }
        return false;
    }

    public Passageiro passageiroNaPosicao() {

        for (Passageiro passageiro : passageiros) {
            if (passageiro.getX() == nave.getX()
                    && passageiro.getY() == nave.getY()) {
                return passageiro;
            }
        }

        return null;
    }

    public boolean embarcarPassageiroNaPosicao() {

        Iterator<Passageiro> iterator = passageiros.iterator();

        while (iterator.hasNext()) {
            Passageiro passageiro = iterator.next();

            if (passageiro.getX() == nave.getX()
                    && passageiro.getY() == nave.getY()) {

                boolean embarcou = nave.embarcar(passageiro);

                if (embarcou) {
                    iterator.remove();
                }

                return embarcou;
            }
        }

        return false;
    }

    public boolean todosEmbarcados() {
        return passageiros.isEmpty();
    }

    public boolean vitoriaAlcancada() {
        return todosEmbarcados()
                && nave.getX() == 0
                && nave.getY() == 0;
    }

    /** Verdadeiro se a nave ou qualquer elemento da missao ocupa a celula (x, y). */
    public boolean posicaoOcupada(int x, int y) {
        if (nave.getX() == x && nave.getY() == y) return true;
        for (Passageiro p : passageiros) if (p.getX() == x && p.getY() == y) return true;
        for (Asteroide a : asteroides) if (a.getX() == x && a.getY() == y) return true;
        for (Inimigo i : inimigos) if (i.getX() == x && i.getY() == y) return true;
        return false;
    }
}
