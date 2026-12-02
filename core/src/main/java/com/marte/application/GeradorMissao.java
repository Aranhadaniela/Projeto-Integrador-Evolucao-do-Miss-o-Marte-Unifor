
package com.marte.application;

import com.marte.domain.Asteroide;
import com.marte.domain.Astronauta;
import com.marte.domain.Dificuldade;
import com.marte.domain.Engenheiro;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Passageiro;
import com.marte.domain.Professor;
import com.marte.domain.TipoInimigo;

import java.util.Random;

public class GeradorMissao {

    private final Random random;

    public GeradorMissao(Random random) {
        this.random = random;
    }

    public int quantidadePassageiros(Dificuldade dificuldade) {
        return dificuldade == Dificuldade.FACIL ? 4 : 5;
    }

    public int quantidadePerigos(Dificuldade dificuldade) {
        if (dificuldade == Dificuldade.FACIL) {
            return 1;
        }

        return dificuldade == Dificuldade.DIFICIL ? 3 : 2;
    }

    public int pontuacaoInicial(Dificuldade dificuldade) {
        if (dificuldade == Dificuldade.FACIL) {
            return 30;
        }

        return dificuldade == Dificuldade.DIFICIL ? 45 : 20;
    }

    public void gerarElementos(
            Missao missao,
            int raio,
            Dificuldade dificuldade) {

        int totalPassageiros = quantidadePassageiros(dificuldade);
        int perigos = quantidadePerigos(dificuldade);

        while (missao.getPassageiros().size() < totalPassageiros) {
            int x = coordenada(raio);
            int y = coordenada(raio);

            if (posicaoOcupada(missao, x, y)) {
                continue;
            }

            int indice = missao.getPassageiros().size();

            if (indice % 5 == 4) {
                missao.addPassageiro(
                        new Astronauta("Ast. Maria", x, y)
                );
            } else if (indice % 2 == 1) {
                missao.addPassageiro(
                        new Engenheiro("Eng. " + indice, x, y)
                );
            } else {
                missao.addPassageiro(
                        new Professor("Prof. " + indice, x, y)
                );
            }
        }

        while (missao.getAsteroides().size() < perigos) {
            int x = coordenada(raio);
            int y = coordenada(raio);

            if (!posicaoOcupada(missao, x, y)) {
                missao.addAsteroide(new Asteroide(x, y));
            }
        }

        while (missao.getInimigos().size() < perigos) {
            int x = coordenada(raio);
            int y = coordenada(raio);

            if (!posicaoOcupada(missao, x, y)) {
                missao.addInimigo(tipoInimigo(dificuldade, missao.getInimigos().size()).criar(x, y, -raio, raio));
            }
        }
    }

    /** Facil: so comuns (comportamento da versao-base). Medio: o segundo e patrulheiro. Dificil: comum, patrulheiro e perseguidor. */
    public TipoInimigo tipoInimigo(Dificuldade dificuldade, int indice) {
        if (dificuldade == Dificuldade.FACIL) return TipoInimigo.COMUM;
        if (indice == 1) return TipoInimigo.PATRULHEIRO;
        if (indice == 2) return TipoInimigo.PERSEGUIDOR;
        return TipoInimigo.COMUM;
    }

    private int coordenada(int raio) {
        return random.nextInt(raio * 2 + 1) - raio;
    }

    private boolean posicaoOcupada(Missao missao, int x, int y) {
        Nave nave = missao.getNave();

        if (nave.getX() == x && nave.getY() == y) {
            return true;
        }

        for (Passageiro passageiro : missao.getPassageiros()) {
            if (passageiro.getX() == x && passageiro.getY() == y) {
                return true;
            }
        }

        for (Asteroide asteroide : missao.getAsteroides()) {
            if (asteroide.getX() == x && asteroide.getY() == y) {
                return true;
            }
        }

        for (Inimigo inimigo : missao.getInimigos()) {
            if (inimigo.getX() == x && inimigo.getY() == y) {
                return true;
            }
        }

        return false;
    }
}
