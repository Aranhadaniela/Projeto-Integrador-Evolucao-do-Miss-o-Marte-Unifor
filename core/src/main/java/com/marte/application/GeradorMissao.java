
package com.marte.application;

import com.marte.domain.Asteroide;
import com.marte.domain.Astronauta;
import com.marte.domain.Dificuldade;
import com.marte.domain.Engenheiro;
import com.marte.domain.Professor;
import com.marte.domain.TipoInimigo;

import java.util.Random;

public class GeradorMissao {

    private final Random random;

    public GeradorMissao(Random random) {
        this.random = random;
    }

    public int quantidadePassageiros(Dificuldade dificuldade) {
        return dificuldade.passageiros();
    }

    public int quantidadePerigos(Dificuldade dificuldade) {
        return dificuldade.perigos();
    }

    public int pontuacaoInicial(Dificuldade dificuldade) {
        return dificuldade.pontuacaoInicial();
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

        while (missao.getAsteroides().size() < perigos) {
            int x = coordenada(raio);
            int y = coordenada(raio);

            if (!missao.posicaoOcupada(x, y)) {
                missao.addAsteroide(new Asteroide(x, y));
            }
        }

        while (missao.getInimigos().size() < perigos) {
            int x = coordenada(raio);
            int y = coordenada(raio);

            if (!missao.posicaoOcupada(x, y)) {
                missao.addInimigo(dificuldade.tipoInimigo(missao.getInimigos().size()).criar(x, y, -raio, raio));
            }
        }
    }

    private int coordenada(int raio) {
        return random.nextInt(raio * 2 + 1) - raio;
    }
}
