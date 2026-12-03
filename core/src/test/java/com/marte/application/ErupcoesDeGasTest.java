package com.marte.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marte.domain.Asteroide;
import com.marte.domain.Dificuldade;
import com.marte.domain.Nave;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Gas dos asteroides instaveis (Muito Dificil), com tempo simulado. */
class ErupcoesDeGasTest {

    /** Nave na base (0,0) e um asteroide em (ax, ay). */
    private static Missao missaoComAsteroide(int ax, int ay) {
        Missao m = new Missao(new Nave("A-1", 6));
        m.addAsteroide(new Asteroide(ax, ay));
        return m;
    }

    /** Avanca ate o asteroide entrar na fase pedida; devolve o tempo gasto. */
    private static float ate(ErupcoesDeGas g, Asteroide a, ErupcoesDeGas.Fase fase, Random r) {
        float t = 0f;
        while (g.fase(a) != fase) {
            g.passo(0.05f, r);
            t += 0.05f;
            if (t > 30f) throw new AssertionError("nunca chegou em " + fase);
        }
        return t;
    }

    @Test
    void cicloTemAvisoAntesDaErupcaoEAPrimeiraDemora() {
        Missao m = missaoComAsteroide(3, 3);
        Asteroide a = m.getAsteroides().get(0);
        ErupcoesDeGas g = new ErupcoesDeGas(m, new Escudo());
        Random r = new Random(5);
        float ateAviso = ate(g, a, ErupcoesDeGas.Fase.AVISO, r);
        assertTrue(ateAviso >= ErupcoesDeGas.PRIMEIRA_MIN - 0.06f, "primeira erupcao cedo demais: " + ateAviso);
        float ateErupcao = ate(g, a, ErupcoesDeGas.Fase.ERUPCAO, r);
        assertEquals(ErupcoesDeGas.AVISO, ateErupcao, 0.06f);
        assertEquals(ErupcoesDeGas.ERUPCAO, ate(g, a, ErupcoesDeGas.Fase.CALMO, r), 0.06f);
    }

    @Test
    void naveNaCasaVizinhaDuranteAErupcaoPerdeMeioCoracao() {
        Missao m = missaoComAsteroide(1, 0); // vizinho a direita da nave
        Asteroide a = m.getAsteroides().get(0);
        Escudo escudo = new Escudo();
        ErupcoesDeGas g = new ErupcoesDeGas(m, escudo);
        Random r = new Random(5);
        ate(g, a, ErupcoesDeGas.Fase.AVISO, r);
        assertEquals(6, m.getNave().getMeiasVidas(), "aviso nao machuca");
        boolean atingiu = false;
        while (g.fase(a) != ErupcoesDeGas.Fase.CALMO || !atingiu) {
            atingiu |= g.passo(0.05f, r).atingidoPorGas();
            escudo.passarTempo(0.05f);
        }
        assertEquals(5, m.getNave().getMeiasVidas(), "uma erupcao tira so meio coracao (escudo)");
    }

    @Test
    void diagonalOuLongeNaoEhAtingido() {
        for (int[] pos : new int[][] {{1, 1}, {2, 0}, {-1, -1}}) {
            Missao m = missaoComAsteroide(pos[0], pos[1]);
            ErupcoesDeGas g = new ErupcoesDeGas(m, new Escudo());
            Random r = new Random(5);
            for (int i = 0; i < 600; i++) g.passo(0.05f, r);
            assertEquals(6, m.getNave().getMeiasVidas(), "asteroide em " + pos[0] + "," + pos[1]);
        }
    }

    @Test
    void vizinhaSoNasQuatroDirecoes() {
        Asteroide a = new Asteroide(0, 0);
        assertTrue(ErupcoesDeGas.vizinha(a, 0, 1));
        assertTrue(ErupcoesDeGas.vizinha(a, -1, 0));
        assertFalse(ErupcoesDeGas.vizinha(a, 1, 1));
        assertFalse(ErupcoesDeGas.vizinha(a, 0, 0));
    }

    @Test
    void gasSoExisteNoMuitoDificil() {
        for (Dificuldade d : Dificuldade.values()) {
            assertEquals(d == Dificuldade.MUITO_DIFICIL, d.asteroidesComGas(), d.name());
        }
        Missao m = missaoComAsteroide(1, 0);
        Partida dificil = new Partida(m, Dificuldade.DIFICIL);
        Random r = new Random(5);
        for (int i = 0; i < 400; i++) dificil.avancarTempo(0.05f, r);
        assertEquals(ErupcoesDeGas.Fase.CALMO, dificil.perigo(ErupcoesDeGas.class)
                .map(g -> g.fase(m.getAsteroides().get(0))).orElse(ErupcoesDeGas.Fase.CALMO));
        assertEquals(6, m.getNave().getMeiasVidas());
    }

    @Test
    void naPartidaMuitoDificilFicarAoLadoDoAsteroideMachuca() {
        Missao m = missaoComAsteroide(0, 1);
        Partida p = new Partida(m, Dificuldade.MUITO_DIFICIL);
        Random r = new Random(5);
        boolean gas = false;
        for (int i = 0; i < 400 && !gas; i++) gas = p.avancarTempo(0.05f, r).atingidoPorGas();
        assertTrue(gas);
        assertTrue(p.isNaveInvulneravel());
        assertEquals(5, p.getMeiasVidas());
    }
}
