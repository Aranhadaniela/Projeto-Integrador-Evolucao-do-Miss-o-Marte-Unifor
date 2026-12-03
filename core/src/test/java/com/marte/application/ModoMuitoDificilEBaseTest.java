package com.marte.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marte.domain.Asteroide;
import com.marte.domain.Dificuldade;
import com.marte.domain.Inimigo;
import com.marte.domain.Passageiro;
import com.marte.domain.Tabuleiro;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Nivel Muito Dificil e base de pouso sorteada (todos os niveis menos o Facil). */
class ModoMuitoDificilEBaseTest {

    @Test
    void muitoDificilTemMapa15x15SeisTripulantesEQuatroAtiradoras() {
        Dificuldade d = Dificuldade.MUITO_DIFICIL;
        assertEquals(15, d.tabuleiro().colunas());
        assertEquals(15, d.tabuleiro().linhas());
        assertEquals(Dificuldade.DIFICIL.passageiros() + 1, d.passageiros());
        assertEquals(Dificuldade.DIFICIL.inimigos() + 1, d.inimigos());
        assertTrue(d.ritmoDeTiro().recargaMax() < Dificuldade.DIFICIL.ritmoDeTiro().recargaMin(),
                "atira com mais frequencia que o Dificil");

        Missao m = new GeradorMissao(new Random(4)).criar(d);
        assertEquals(6, m.getPassageiros().size());
        assertEquals(6, m.getNave().getCapacidade(), "cabe toda a tripulacao");
        Tabuleiro t = d.tabuleiro();
        for (Passageiro p : m.getPassageiros()) assertTrue(t.contem(p.getX(), p.getY()));
        for (Asteroide a : m.getAsteroides()) assertTrue(t.contem(a.getX(), a.getY()));
        for (Inimigo i : m.getInimigos()) assertTrue(t.contem(i.getX(), i.getY()));
    }

    @Test
    void outrosNiveisContinuamComMapa11x11() {
        for (Dificuldade d : new Dificuldade[] {Dificuldade.FACIL, Dificuldade.MEDIO, Dificuldade.DIFICIL}) {
            assertEquals(11, d.tabuleiro().colunas(), d.name());
            assertEquals(5, d.capacidadeNave(), d.name());
        }
    }

    @Test
    void facilMantemABaseNoCentro() {
        for (int semente = 0; semente < 30; semente++) {
            Missao m = new GeradorMissao(new Random(semente)).criar(Dificuldade.FACIL);
            assertEquals(0, m.getBaseX());
            assertEquals(0, m.getBaseY());
        }
    }

    @Test
    void foraDoFacilABaseEhSorteadaLongeDaBordaENaveComecaNela() {
        for (Dificuldade d : new Dificuldade[] {Dificuldade.MEDIO, Dificuldade.DIFICIL, Dificuldade.MUITO_DIFICIL}) {
            Set<String> bases = new HashSet<>();
            Tabuleiro t = d.tabuleiro();
            for (int semente = 0; semente < 40; semente++) {
                Missao m = new GeradorMissao(new Random(semente)).criar(d);
                int bx = m.getBaseX();
                int by = m.getBaseY();
                bases.add(bx + "," + by);
                assertTrue(bx > t.minX() && bx < t.maxX() && by > t.minY() && by < t.maxY(), d + " base na borda");
                assertEquals(bx, m.getNave().getX());
                assertEquals(by, m.getNave().getY());
                for (Inimigo i : m.getInimigos()) {
                    assertTrue(m.distanciaDaBase(i.getX(), i.getY()) >= GeradorMissao.DISTANCIA_MINIMA_DA_BASE);
                }
                for (Asteroide a : m.getAsteroides()) {
                    assertTrue(m.distanciaDaBase(a.getX(), a.getY()) >= GeradorMissao.DISTANCIA_MINIMA_ASTEROIDE_BASE);
                }
                for (Passageiro p : m.getPassageiros()) assertFalse(p.getX() == bx && p.getY() == by, "passageiro na base");
            }
            assertTrue(bases.size() > 10, d + ": a base deveria variar (" + bases.size() + " posicoes)");
        }
    }

    @Test
    void vitoriaEhVoltarParaABaseSorteadaNaoParaOCentro() {
        Missao m = new Missao(new com.marte.domain.Nave("A-1", 5, 2, -3), 2, -3);
        assertTrue(m.vitoriaAlcancada(), "sem passageiros e na base");
        m.getNave().moverComLimites('a', -5, 5, -5, 5);
        assertFalse(m.vitoriaAlcancada());
    }

    @Test
    void teclaEscolheONivel() {
        assertEquals(Dificuldade.FACIL, Dificuldade.daTecla('1'));
        assertEquals(Dificuldade.MUITO_DIFICIL, Dificuldade.daTecla('4'));
        assertNull(Dificuldade.daTecla('9'));
    }

    @Test
    void partidaUsaOsParametrosDoNivel() {
        Missao m = new Missao(new com.marte.domain.Nave("A-1", 6, 5, 0), 5, 0);
        m.addPassageiro(new com.marte.domain.Professor("Prof. 0", -7, -7));
        Partida p = new Partida(m, Dificuldade.MUITO_DIFICIL);
        assertEquals(Dificuldade.MUITO_DIFICIL.pontuacaoInicial(), p.getPontuacao());
        // A nave passa da borda do mapa 11x11 (x = 5) e para na do 15x15 (x = 7).
        for (int i = 0; i < 4; i++) p.executarComando('d', new Random(2));
        assertEquals(7, m.getNave().getX());
    }
}
