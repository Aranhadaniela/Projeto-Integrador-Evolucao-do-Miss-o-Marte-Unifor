package com.marte.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SpriteMarteTest {

    @Test
    void todasAsGradesSaoRetangularesEUsamSoCoresDaPaleta() {
        for (SpriteMarte s : SpriteMarte.values()) {
            for (int y = 0; y < s.altura(); y++) {
                assertEquals(s.largura(), s.linha(y).length(), s + " linha " + y);
                for (int x = 0; x < s.largura(); x++) {
                    s.cor(x, y); // lanca excecao se o caractere nao estiver na paleta
                }
            }
        }
    }

    @Test
    void personagensEObjetosDoTabuleiroTem16x16() {
        for (SpriteMarte s : SpriteMarte.values()) {
            if (s == SpriteMarte.CORACAO || s == SpriteMarte.BOLA) continue;
            assertEquals(16, s.largura(), s.name());
            assertEquals(16, s.altura(), s.name());
        }
    }

    @Test
    void coracaoTemLarguraParParaDesenharMeioCoracao() {
        assertEquals(0, SpriteMarte.CORACAO.largura() % 2);
    }

    @Test
    void pontoTransparenteEContornoOpaco() {
        assertEquals(SpriteMarte.TRANSPARENTE, SpriteMarte.NAVE.cor(0, 0));
        int contorno = SpriteMarte.NAVE.cor(7, 0);
        assertNotEquals(SpriteMarte.TRANSPARENTE, contorno);
        assertEquals(0xff, contorno & 0xff, "alfa opaco");
    }

    @Test
    void cadaSpriteTemPixelsVisiveis() {
        for (SpriteMarte s : SpriteMarte.values()) {
            int visiveis = 0;
            for (int y = 0; y < s.altura(); y++)
                for (int x = 0; x < s.largura(); x++)
                    if (s.cor(x, y) != SpriteMarte.TRANSPARENTE) visiveis++;
            assertTrue(visiveis > 0, s.name());
        }
    }
}
