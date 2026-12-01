package com.marte.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MapeadorToqueTest {

    @Test
    void centroDeCadaBotaoGeraSeuComando() {
        for (MapeadorToque.Botao b : MapeadorToque.botoes()) {
            assertEquals(b.comando(),
                    MapeadorToque.mapear(b.x() + b.largura() / 2, b.y() + b.altura() / 2));
        }
    }

    @Test
    void direcionaisMapeiamParaWasd() {
        assertEquals('w', MapeadorToque.mapear(850, 254));
        assertEquals('s', MapeadorToque.mapear(850, 110));
        assertEquals('a', MapeadorToque.mapear(778, 182));
        assertEquals('d', MapeadorToque.mapear(922, 182));
    }

    @Test
    void botoesDeNivelMenuERanking() {
        assertEquals('1', MapeadorToque.mapear(100, 320));
        assertEquals('2', MapeadorToque.mapear(100, 270));
        assertEquals('3', MapeadorToque.mapear(100, 220));
        assertEquals('g', MapeadorToque.mapear(100, 160));
        assertEquals('m', MapeadorToque.mapear(100, 110));
    }

    @Test
    void botoesLateraisNaoInvademOTabuleiro() {
        // O tabuleiro (raio 5, casas de 46) comeca em x = 227.
        for (MapeadorToque.Botao b : MapeadorToque.botoes()) {
            if (b.x() < 400) assertTrue(b.x() + b.largura() <= 227, b.rotulo());
        }
    }

    @Test
    void toqueNoTabuleiroOuForaNaoGeraComando() {
        assertEquals(MapeadorToque.NENHUM, MapeadorToque.mapear(480, 320));
        assertEquals(MapeadorToque.NENHUM, MapeadorToque.mapear(-5, -5));
        assertEquals(MapeadorToque.NENHUM, MapeadorToque.mapear(850, 182)); // centro do d-pad
    }

    @Test
    void bordaSuperiorDireitaEhExclusiva() {
        assertEquals('w', MapeadorToque.mapear(818, 222));
        assertEquals(MapeadorToque.NENHUM, MapeadorToque.mapear(882, 286));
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
