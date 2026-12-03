package com.marte.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MapeadorToqueTest {

    private static MapeadorToque.Botao botao(char c) {
        return MapeadorToque.botoes().stream().filter(b -> b.comando() == c).findFirst().orElseThrow();
    }

    @Test
    void centroDeCadaBotaoGeraSeuComando() {
        for (MapeadorToque.Botao b : MapeadorToque.botoes()) {
            assertEquals(b.comando(),
                    MapeadorToque.mapear(b.x() + b.largura() / 2, b.y() + b.altura() / 2));
        }
    }

    @Test
    void setasFicamNoCantoInferiorEsquerdoEmCruz() {
        for (char c : new char[] {'w', 'a', 's', 'd'}) {
            MapeadorToque.Botao b = botao(c);
            assertTrue(b.x() + b.largura() <= MapeadorToque.TABULEIRO_ESQUERDA, c + " a esquerda do tabuleiro");
            assertTrue(b.y() + b.altura() <= 240f, c + " na parte de baixo");
        }
        assertTrue(botao('w').y() > botao('a').y() && botao('a').y() > botao('s').y(), "W acima, S abaixo");
        assertTrue(botao('a').x() < botao('w').x() && botao('w').x() < botao('d').x(), "A esquerda, D direita");
        assertEquals(MapeadorToque.NENHUM, MapeadorToque.mapear(114f, 126f), "centro da cruz");
    }

    @Test
    void acoesCRQFicamNoCantoInferiorDireito() {
        for (char c : new char[] {'c', 'r', 'q'}) {
            MapeadorToque.Botao b = botao(c);
            assertTrue(b.x() >= MapeadorToque.TABULEIRO_DIREITA, c + " a direita do tabuleiro");
            assertTrue(b.y() + b.altura() <= 140f, c + " na parte de baixo");
            assertTrue(!b.dica().isEmpty(), c + " mostra o nome da acao");
        }
        assertTrue(botao('c').largura() * botao('c').altura() > botao('r').largura() * botao('r').altura(),
                "embarcar e o maior");
    }

    @Test
    void nivelRankingEMenuFicamNoAltoDaDireita() {
        for (char c : new char[] {'1', '2', '3', '4', 'g', 'm'}) {
            MapeadorToque.Botao b = botao(c);
            assertTrue(b.x() >= MapeadorToque.TABULEIRO_DIREITA && b.y() >= 240f, String.valueOf(c));
            assertTrue(b.y() + b.altura() <= 540f, c + " abaixo da mensagem de status");
        }
        assertTrue(botao('1').y() > botao('2').y() && botao('3').y() > botao('4').y(), "niveis em ordem");
    }

    @Test
    void botoesNaoInvademOTabuleiro() {
        for (MapeadorToque.Botao b : MapeadorToque.botoes()) {
            boolean esquerda = b.x() + b.largura() <= MapeadorToque.TABULEIRO_ESQUERDA;
            boolean direita = b.x() >= MapeadorToque.TABULEIRO_DIREITA;
            assertTrue(esquerda || direita, b.rotulo());
        }
    }

    @Test
    void botoesSaoGrandesParaODedo() {
        for (MapeadorToque.Botao b : MapeadorToque.botoes()) {
            assertTrue(b.altura() >= 44f && b.largura() >= 44f, b.rotulo());
        }
    }

    @Test
    void toqueNoTabuleiroOuForaNaoGeraComando() {
        assertEquals(MapeadorToque.NENHUM, MapeadorToque.mapear(480, 320));
        assertEquals(MapeadorToque.NENHUM, MapeadorToque.mapear(-5, -5));
    }

    @Test
    void bordaSuperiorDireitaEhExclusiva() {
        MapeadorToque.Botao w = botao('w');
        assertEquals('w', MapeadorToque.mapear(w.x(), w.y()));
        assertEquals(MapeadorToque.NENHUM, MapeadorToque.mapear(w.x() + w.largura(), w.y() + w.altura()));
    }

    @Test
    void botoesNaoSeSobrepoemNemSaemDoMundo() {
        var l = MapeadorToque.botoes();
        for (int i = 0; i < l.size(); i++) {
            var a = l.get(i);
            assertTrue(a.x() >= 0 && a.y() >= 0 && a.x() + a.largura() <= 960 && a.y() + a.altura() <= 640);
            for (int j = i + 1; j < l.size(); j++) {
                var b = l.get(j);
                boolean sobrepoe = a.x() < b.x() + b.largura() && b.x() < a.x() + a.largura()
                        && a.y() < b.y() + b.altura() && b.y() < a.y() + a.altura();
                assertTrue(!sobrepoe, a.rotulo() + " x " + b.rotulo());
            }
        }
    }
}
