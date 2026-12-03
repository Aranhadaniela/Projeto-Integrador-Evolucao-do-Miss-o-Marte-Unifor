package com.marte.application;

import com.marte.domain.Asteroide;
import com.marte.domain.Astronauta;
import com.marte.domain.Dificuldade;
import com.marte.domain.Engenheiro;
import com.marte.domain.Nave;
import com.marte.domain.Professor;
import com.marte.domain.Tabuleiro;

import java.util.Random;

/**
 * Cria missoes a partir do nivel (GRASP Creator: e quem tem os dados para criar a nave, a base e os
 * elementos). O sorteio vem de um {@link Random} injetado, entao os testes sao deterministicos.
 */
public class GeradorMissao {

    /** Distancia (em casas, Manhattan) minima entre a base e um inimigo recem-criado. */
    public static final int DISTANCIA_MINIMA_DA_BASE = 3;
    /** Asteroides nunca ficam colados na base (o gas do Muito Dificil a atingiria). */
    public static final int DISTANCIA_MINIMA_ASTEROIDE_BASE = 2;
    /** A base sorteada fica pelo menos a esta distancia das bordas, para nao comecar encurralado. */
    public static final int MARGEM_DA_BASE = 1;

    private final Random random;

    public GeradorMissao(Random random) {
        this.random = random;
    }

    /**
     * Missao completa do nivel: base (no centro ou sorteada), nave com espaco para toda a tripulacao e
     * os elementos do mapa.
     */
    public Missao criar(Dificuldade dificuldade) {
        Tabuleiro t = dificuldade.tabuleiro();
        int baseX = 0;
        int baseY = 0;
        if (dificuldade.baseAleatoria()) {
            baseX = entre(t.minX() + MARGEM_DA_BASE, t.maxX() - MARGEM_DA_BASE);
            baseY = entre(t.minY() + MARGEM_DA_BASE, t.maxY() - MARGEM_DA_BASE);
        }
        Missao missao = new Missao(new Nave("A-1", dificuldade.capacidadeNave(), baseX, baseY), baseX, baseY);
        gerarElementos(missao, t, dificuldade);
        return missao;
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

    /** Mapa quadrado de raio {@code raio} (usado pelo console, que deixa o jogador escolher o tamanho). */
    public void gerarElementos(Missao missao, int raio, Dificuldade dificuldade) {
        gerarElementos(missao, Tabuleiro.quadrado(raio), dificuldade);
    }

    public void gerarElementos(Missao missao, Tabuleiro t, Dificuldade dificuldade) {

        int totalPassageiros = quantidadePassageiros(dificuldade);
        int asteroides = quantidadeAsteroides(dificuldade);
        int inimigos = quantidadeInimigos(dificuldade);

        while (missao.getPassageiros().size() < totalPassageiros) {
            int x = entre(t.minX(), t.maxX());
            int y = entre(t.minY(), t.maxY());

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
            int x = entre(t.minX(), t.maxX());
            int y = entre(t.minY(), t.maxY());

            if (!missao.posicaoOcupada(x, y) && missao.distanciaDaBase(x, y) >= DISTANCIA_MINIMA_ASTEROIDE_BASE) {
                missao.addAsteroide(new Asteroide(x, y));
            }
        }

        while (missao.getInimigos().size() < inimigos) {
            int x = entre(t.minX(), t.maxX());
            int y = entre(t.minY(), t.maxY());

            // Longe da base: a partida nao comeca com um inimigo colado na nave.
            if (!missao.posicaoOcupada(x, y) && missao.distanciaDaBase(x, y) >= DISTANCIA_MINIMA_DA_BASE) {
                missao.addInimigo(dificuldade.tipoInimigo(missao.getInimigos().size())
                        .criar(x, y, t.minX(), t.maxX()));
            }
        }
    }

    private int entre(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }
}
