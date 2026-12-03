package com.marte.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marte.domain.Dificuldade;
import com.marte.domain.Tabuleiro;
import com.marte.input.MapeadorToque;
import org.junit.jupiter.api.Test;

class GeometriaTabuleiroTest {

    @Test
    void mapa11x11MantemACasaDe44EAPosicaoOriginal() {
        GeometriaTabuleiro g = new GeometriaTabuleiro(Tabuleiro.quadrado(5));
        assertEquals(44f, g.casa());
        assertEquals(238f, g.telaX(-5));
        assertEquals(40f, g.telaY(5), "linha de baixo");
        assertEquals(40f + 10 * 44f, g.telaY(-5), "linha de cima");
    }

    @Test
    void mapa15x15CabeNaMesmaAreaComCasasMenores() {
        GeometriaTabuleiro g = new GeometriaTabuleiro(Dificuldade.MUITO_DIFICIL.tabuleiro());
        assertEquals(32f, g.casa());
        assertTrue(g.inicioX() >= MapeadorToque.TABULEIRO_ESQUERDA);
        assertTrue(g.inicioX() + g.largura() <= MapeadorToque.TABULEIRO_DIREITA);
        assertTrue(g.inicioY() + g.altura() <= 530f, "nao invade a mensagem de status");
        assertTrue(g.sprite() < g.casa());
    }

    @Test
    void todosOsNiveisCabemEntreOsControles() {
        for (Dificuldade d : Dificuldade.values()) {
            GeometriaTabuleiro g = new GeometriaTabuleiro(d.tabuleiro());
            assertTrue(g.inicioX() >= MapeadorToque.TABULEIRO_ESQUERDA, d.name());
            assertTrue(g.inicioX() + g.largura() <= MapeadorToque.TABULEIRO_DIREITA, d.name());
        }
    }

    @Test
    void posicaoFracionariaInterpolaEntreCasas() {
        GeometriaTabuleiro g = new GeometriaTabuleiro(Tabuleiro.quadrado(5));
        assertEquals((g.telaX(0) + g.telaX(1)) / 2f, g.telaX(0.5f), 0.001f);
    }
}
