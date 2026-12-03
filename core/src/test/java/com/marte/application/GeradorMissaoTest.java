
package com.marte.application;

import com.marte.domain.Asteroide;
import com.marte.domain.Dificuldade;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Passageiro;
import com.marte.domain.TipoInimigo;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GeradorMissaoTest {

    @Test
    void deveGerarQuantidadeCorretaDeElementosNaDificuldadeFacil() {
        verificarGeracao(Dificuldade.FACIL, 5, 2, 2, 20);
    }

    @Test
    void deveGerarQuantidadeCorretaDeElementosNaDificuldadeMedia() {
        verificarGeracao(Dificuldade.MEDIO, 5, 3, 4, 45);
    }

    @Test
    void deveGerarQuantidadeCorretaDeElementosNaDificuldadeDificil() {
        verificarGeracao(Dificuldade.DIFICIL, 5, 3, 5, 50);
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
            int asteroidesEsperados,
            int inimigosEsperados,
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
                asteroidesEsperados,
                missao.getAsteroides().size()
        );

        assertEquals(
                inimigosEsperados,
                missao.getInimigos().size()
        );

        assertEquals(
                pontuacaoEsperada,
                gerador.pontuacaoInicial(dificuldade)
        );
    }

    @Test
    void tiposDeInimigoPorNivel() {
        GeradorMissao g = new GeradorMissao(new Random(3));
        assertTipos(g, Dificuldade.FACIL, TipoInimigo.COMUM, TipoInimigo.PATRULHEIRO);
        assertTipos(g, Dificuldade.MEDIO, TipoInimigo.COMUM, TipoInimigo.PATRULHEIRO,
                TipoInimigo.PERSEGUIDOR, TipoInimigo.PERSEGUIDOR);
    }

    @Test
    void medioTemUmPerseguidorAMaisQueOFacilTemDeInimigos() {
        assertEquals(Dificuldade.FACIL.inimigos() + 2, Dificuldade.MEDIO.inimigos());
        assertEquals(Dificuldade.MEDIO.inimigos() + 1, Dificuldade.DIFICIL.inimigos());
    }

    @Test
    void inimigosNascemLongeDaBase() {
        for (int semente = 0; semente < 50; semente++) {
            Missao m = new Missao(new Nave("A-1", 5));
            new GeradorMissao(new Random(semente)).gerarElementos(m, 5, Dificuldade.DIFICIL);
            for (Inimigo i : m.getInimigos()) {
                assertTrue(Math.abs(i.getX()) + Math.abs(i.getY()) >= GeradorMissao.DISTANCIA_MINIMA_DA_BASE,
                        "semente " + semente);
            }
        }
    }

    private static void assertTipos(GeradorMissao g, Dificuldade d, TipoInimigo... esperados) {
        Missao m = new Missao(new Nave("A-1", 5));
        g.gerarElementos(m, 5, d);
        assertEquals(esperados.length, m.getInimigos().size());
        for (int i = 0; i < esperados.length; i++) {
            assertEquals(esperados[i], m.getInimigos().get(i).getTipo(), d + " inimigo " + i);
        }
    }
}
