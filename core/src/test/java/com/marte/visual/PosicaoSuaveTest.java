package com.marte.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PosicaoSuaveTest {

    @Test
    void deslizaAteOAlvoSemPassarDele() {
        PosicaoSuave p = new PosicaoSuave(0, 0, 10f);
        p.irPara(1, 0);
        p.atualizar(0.05f);
        assertEquals(0.5f, p.x(), 1e-5);
        assertTrue(p.emMovimento());
        p.atualizar(1f);
        assertEquals(1f, p.x(), 1e-5);
        assertEquals(0f, p.y(), 1e-5);
        assertFalse(p.emMovimento());
    }

    @Test
    void saltoGrandeTeleportaEmVezDeAnimar() {
        PosicaoSuave p = new PosicaoSuave(-5, -5, 10f);
        p.irPara(0, 0);
        assertEquals(0f, p.x());
        assertEquals(0f, p.y());
        assertFalse(p.emMovimento());
    }

    @Test
    void deltaNegativoNaoAnda() {
        PosicaoSuave p = new PosicaoSuave(0, 0, 10f);
        p.irPara(0, 1);
        p.atualizar(-1f);
        assertEquals(0f, p.y());
    }
}
