package com.marte.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EfeitosVisuaisTest {

    @Test
    void textoSobeEExpira() {
        EfeitosVisuais e = new EfeitosVisuais();
        e.texto(1, 2, "+20");
        assertEquals(1, e.ativos().size());
        e.atualizar(EfeitosVisuais.DURACAO_TEXTO / 2);
        assertEquals(0.5f, e.ativos().get(0).progresso(), 1e-4);
        assertEquals("+20", e.ativos().get(0).texto());
        e.atualizar(EfeitosVisuais.DURACAO_TEXTO);
        assertTrue(e.ativos().isEmpty());
    }

    @Test
    void explosaoTremeACameraEDiminui() {
        EfeitosVisuais e = new EfeitosVisuais();
        assertEquals(0f, e.intensidadeTremor());
        e.explosao(0, 0);
        assertEquals(1f, e.intensidadeTremor(), 1e-5);
        e.atualizar(EfeitosVisuais.DURACAO_TREMOR / 2);
        assertEquals(0.5f, e.intensidadeTremor(), 1e-4);
        e.atualizar(10f);
        assertEquals(0f, e.intensidadeTremor());
        assertTrue(e.ativos().isEmpty());
    }

    @Test
    void limparRemoveTudo() {
        EfeitosVisuais e = new EfeitosVisuais();
        e.brilho(0, 0);
        e.explosao(1, 1);
        e.limpar();
        assertTrue(e.ativos().isEmpty());
        assertEquals(0f, e.intensidadeTremor());
    }
}
