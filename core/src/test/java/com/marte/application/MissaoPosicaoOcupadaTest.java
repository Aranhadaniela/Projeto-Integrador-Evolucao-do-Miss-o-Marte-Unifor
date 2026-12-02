package com.marte.application;

import com.marte.domain.Asteroide;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Professor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MissaoPosicaoOcupadaTest {

    @Test
    void reconheceNaveEElementosComoOcupados() {
        Missao m = new Missao(new Nave("A-1", 5));
        m.addPassageiro(new Professor("P", 1, 1));
        m.addAsteroide(new Asteroide(2, 2));
        m.addInimigo(new Inimigo(3, 3));

        assertTrue(m.posicaoOcupada(0, 0));
        assertTrue(m.posicaoOcupada(1, 1));
        assertTrue(m.posicaoOcupada(2, 2));
        assertTrue(m.posicaoOcupada(3, 3));
        assertFalse(m.posicaoOcupada(-4, 4));
    }
}
