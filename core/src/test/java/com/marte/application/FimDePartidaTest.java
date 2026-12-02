package com.marte.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marte.domain.Engenheiro;
import com.marte.domain.Nave;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Estados de fim de partida usados pelo painel final da interface grafica. */
class FimDePartidaTest {

    private static Partida partidaSemPerigos(Missao missao) {
        long[] agora = {0};
        return new Partida(missao, 20, -5, 5, -5, 5, () -> agora[0]);
    }

    @Test
    void abortarEncerraSemVitoria() {
        Partida p = partidaSemPerigos(new Missao(new Nave("A-1", 5)));
        p.executarComando('q', new Random(1));
        assertTrue(p.isEncerrada());
        assertTrue(p.isAbortada());
        assertFalse(p.isVitoria());
        assertEquals("MISSAO ABORTADA", MensagensPartida.tituloFim(p));
    }

    @Test
    void vitoriaTemTituloDeMissaoCumprida() {
        Missao m = new Missao(new Nave("A-1", 5));
        m.addPassageiro(new Engenheiro("Eng. 1", 1, 0));
        Partida p = partidaSemPerigos(m);
        p.executarComando('d', new Random(1));
        p.executarComando('c', new Random(1));
        p.executarComando('a', new Random(1));
        assertTrue(p.isVitoria());
        assertFalse(p.isAbortada());
        assertEquals("MISSAO CUMPRIDA!", MensagensPartida.tituloFim(p));
        assertEquals("Pontos: 33   Movimentos: 2   Resgatados: 1   Tempo: 0s", MensagensPartida.resumoFim(p, 1));
    }

    @Test
    void derrotaPorPontuacaoTemTituloDeFracasso() {
        Missao m = new Missao(new Nave("A-1", 5));
        m.addPassageiro(new Engenheiro("Eng. 1", 5, 5));
        Partida p = new Partida(m, 1, -5, 5, -5, 5);
        p.executarComando('d', new Random(1));
        assertTrue(p.isEncerrada());
        assertFalse(p.isVitoria());
        assertEquals("MISSAO FRACASSADA", MensagensPartida.tituloFim(p));
    }

    @Test
    void dicaDeEmbarqueMostraNomeTipoEPontos() {
        assertEquals("C: embarcar Eng. 1 (Engenheiro, +15)",
                MensagensPartida.dicaEmbarque(new Engenheiro("Eng. 1", 0, 0)));
    }
}
