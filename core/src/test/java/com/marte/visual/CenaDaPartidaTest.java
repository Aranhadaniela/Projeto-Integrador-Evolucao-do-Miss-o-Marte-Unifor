package com.marte.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marte.application.Missao;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.TipoInimigo;
import org.junit.jupiter.api.Test;

class CenaDaPartidaTest {

    @Test
    void reiniciarColocaNaveEInimigosOndeODominioEsta() {
        Missao m = new Missao(new Nave("A-1", 5, 3, -2));
        Inimigo i = TipoInimigo.COMUM.criar(1, 1, -5, 5);
        m.addInimigo(i);
        CenaDaPartida cena = new CenaDaPartida();
        cena.reiniciar(m);
        assertEquals(3f, cena.nave().x());
        assertEquals(-2f, cena.nave().y());
        assertEquals(1f, cena.inimigo(i).x());
    }

    @Test
    void naveVisualAlcancaANaveDoDominioAosPoucos() {
        Missao m = new Missao(new Nave("A-1", 5));
        CenaDaPartida cena = new CenaDaPartida();
        cena.reiniciar(m);
        m.getNave().moverComLimites('d', -5, 5, -5, 5);
        cena.atualizar(0.05f, m);
        assertTrue(cena.nave().x() > 0f && cena.nave().x() < 1f, "a meio caminho");
        cena.atualizar(1f, m);
        assertEquals(1f, cena.nave().x());
        assertEquals(1.05f, cena.tempo(), 0.0001f);
    }

    @Test
    void apontaNaDirecaoDoMovimento() {
        CenaDaPartida cena = new CenaDaPartida();
        cena.apontarNave('d');
        assertEquals(SpritesDoJogo.rotacaoNave('d'), cena.rotacaoNave());
    }
}
