
package com.marte.application;

import com.marte.domain.Asteroide;
import com.marte.domain.Dificuldade;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Passageiro;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GeradorMissaoTest {

    @Test
    void deveGerarQuantidadeCorretaDeElementosNaDificuldadeFacil() {
        verificarGeracao(Dificuldade.FACIL, 4, 1, 30);
    }

    @Test
    void deveGerarQuantidadeCorretaDeElementosNaDificuldadeMedia() {
        verificarGeracao(Dificuldade.MEDIO, 5, 2, 20);
    }

    @Test
    void deveGerarQuantidadeCorretaDeElementosNaDificuldadeDificil() {
        verificarGeracao(Dificuldade.DIFICIL, 5, 3, 45);
    }

    @Test
    void naoDeveColocarElementosNaMesmaPosicao() {
        Nave nave = new Nave("A-1", 5);
        Missao missao = new Missao(nave);

        GeradorMissao gerador = new GeradorMissao(new Random(10));
        gerador.gerarElementos(missao, 10, Dificuldade.DIFICIL);

        Set<String> posicoes = new HashSet<>();

        assertTrue(posicoes.add("0,0"));

        for (Passageiro passageiro : missao.getPassageiros()) {
            assertTrue(posicoes.add(
                    passageiro.getX() + "," + passageiro.getY()
            ));
        }

        for (Asteroide asteroide : missao.getAsteroides()) {
            assertTrue(posicoes.add(
                    asteroide.getX() + "," + asteroide.getY()
            ));
        }

        for (Inimigo inimigo : missao.getInimigos()) {
            assertTrue(posicoes.add(
                    inimigo.getX() + "," + inimigo.getY()
            ));
        }
    }

    private void verificarGeracao(
            Dificuldade dificuldade,
            int passageirosEsperados,
            int perigosEsperados,
            int pontuacaoEsperada) {

        GeradorMissao gerador = new GeradorMissao(new Random(10));
        Nave nave = new Nave("A-1", 5);
        Missao missao = new Missao(nave);

        gerador.gerarElementos(missao, 10, dificuldade);

        assertEquals(
                passageirosEsperados,
                missao.getPassageiros().size()
        );

        assertEquals(
                perigosEsperados,
                missao.getAsteroides().size()
        );

        assertEquals(
                perigosEsperados,
                missao.getInimigos().size()
        );

        assertEquals(
                pontuacaoEsperada,
                gerador.pontuacaoInicial(dificuldade)
        );
    }

    @Test
    void facilTemSoInimigosComunsEDificilTemTodosOsTipos() {
        GeradorMissao g = new GeradorMissao(new Random(3));

        Missao facil = new Missao(new Nave("A-1", 5));
        g.gerarElementos(facil, 5, Dificuldade.FACIL);
        for (Inimigo i : facil.getInimigos()) {
            assertEquals(com.marte.domain.TipoInimigo.COMUM, i.getTipo());
        }

        Missao dificil = new Missao(new Nave("A-1", 5));
        g.gerarElementos(dificil, 5, Dificuldade.DIFICIL);
        assertEquals(com.marte.domain.TipoInimigo.COMUM, dificil.getInimigos().get(0).getTipo());
        assertEquals(com.marte.domain.TipoInimigo.PATRULHEIRO, dificil.getInimigos().get(1).getTipo());
        assertEquals(com.marte.domain.TipoInimigo.PERSEGUIDOR, dificil.getInimigos().get(2).getTipo());
    }
}
