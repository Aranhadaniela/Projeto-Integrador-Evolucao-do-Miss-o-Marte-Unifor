
package com.marte.application;

import com.marte.domain.Asteroide;
import com.marte.domain.Astronauta;
import com.marte.domain.Dificuldade;
import com.marte.domain.Engenheiro;
import com.marte.domain.Professor;
import com.marte.domain.TipoInimigo;

import java.util.Random;

public class GeradorMissao {

    /** Distancia (em casas, Manhattan) minima entre a base e um inimigo recem-criado. */
    public static final int DISTANCIA_MINIMA_DA_BASE = 3;

    private final Random random;

    public GeradorMissao(Random random) {
        this.random = random;
    }

    public int quantidadePassageiros(Dificuldade dificuldade) {
        return dificuldade.passageiros();
    }

    public int quantidadeAsteroides(Dificuldade dificuldade) {
        return dificuldade.asteroides();
    }

    public int quantidadeInimigos(Dificuldade dificuldade) {
        return dificuldade.inimigos();
    }

    public int pontuacaoInicial(Dificuldade dificuldade) {
        return dificuldade.pontuacaoInicial();
    }

    public void gerarElementos(
            Missao missao,
            int raio,
            Dificuldade dificuldade) {

        int totalPassageiros = quantidadePassageiros(dificuldade);
        int asteroides = quantidadeAsteroides(dificuldade);
        int inimigos = quantidadeInimigos(dificuldade);

        while (missao.getPassageiros().size() < totalPassageiros) {
            int x = coordenada(raio);
            int y = coordenada(raio);

            if (missao.posicaoOcupada(x, y)) {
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

        while (missao.getAsteroides().size() < asteroides) {
            int x = coordenada(raio);
            int y = coordenada(raio);

            if (!missao.posicaoOcupada(x, y)) {
                missao.addAsteroide(new Asteroide(x, y));
            }
        }

        while (missao.getInimigos().size() < inimigos) {
            int x = coordenada(raio);
            int y = coordenada(raio);

            // Longe da base: a partida nao comeca com um inimigo colado na nave.
            if (!missao.posicaoOcupada(x, y) && Math.abs(x) + Math.abs(y) >= DISTANCIA_MINIMA_DA_BASE) {
                missao.addInimigo(dificuldade.tipoInimigo(missao.getInimigos().size()).criar(x, y, -raio, raio));
            }
        }
    }

    private int coordenada(int raio) {
        return random.nextInt(raio * 2 + 1) - raio;
    }
}
