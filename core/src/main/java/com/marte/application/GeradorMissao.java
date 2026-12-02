
package com.marte.application;

import com.marte.domain.Asteroide;
import com.marte.domain.Astronauta;
import com.marte.domain.Dificuldade;
import com.marte.domain.Engenheiro;
import com.marte.domain.Passageiro;
import com.marte.domain.Professor;
import com.marte.domain.TipoInimigo;

import java.util.Random;

public class GeradorMissao {

    /** Tipo do n-esimo inimigo fora do nivel facil; indices alem da tabela sao comuns. */
    private static final TipoInimigo[] SEQUENCIA_TIPOS =
            {TipoInimigo.COMUM, TipoInimigo.PATRULHEIRO, TipoInimigo.PERSEGUIDOR};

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
                missao.addInimigo(tipoInimigo(dificuldade, missao.getInimigos().size()).criar(x, y, -raio, raio));
            }
        }
    }

    /** Facil: so comuns (comportamento da versao-base). Medio: o segundo e patrulheiro. Dificil: comum, patrulheiro e perseguidor. */
    public TipoInimigo tipoInimigo(Dificuldade dificuldade, int indice) {
        if (dificuldade == Dificuldade.FACIL || indice >= SEQUENCIA_TIPOS.length) return TipoInimigo.COMUM;
        return SEQUENCIA_TIPOS[indice];
    }

    private int coordenada(int raio) {
        return random.nextInt(raio * 2 + 1) - raio;
    }
}
