package com.marte.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.marte.domain.Inimigo;
import com.marte.domain.MovimentoPerseguidor;
import com.marte.domain.Nave;
import com.marte.domain.TipoInimigo;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Dois inimigos nunca podem ocupar a mesma casa (antes um "sumia" embaixo do outro). */
class InimigosNaoSeSobrepoemTest {

    private static Inimigo atirador(int x, int y) {
        return new Inimigo(x, y, TipoInimigo.ATIRADOR, new MovimentoPerseguidor());
    }

    @Test
    void quemChegaDepoisEsperaQuandoODestinoEstaOcupado() {
        Missao missao = new Missao(new Nave("A-1", 3));
        Inimigo a = atirador(2, 1); // quer ir para (1,1)
        Inimigo b = atirador(1, 2); // tambem quer ir para (1,1)
        missao.addInimigo(a);
        missao.addInimigo(b);

        Random r = new Random(1);
        missao.moverInimigos(r, -5, 5, -5, 5); // perseguidores descansam no primeiro turno
        missao.moverInimigos(r, -5, 5, -5, 5);

        assertEquals(1, a.getX());
        assertEquals(1, a.getY());
        assertEquals(1, b.getX());
        assertEquals(2, b.getY());
    }

    @Test
    void tresAtiradoresNuncaDividemACasa() {
        Nave nave = new Nave("A-1", 3);
        Missao missao = new Missao(nave);
        missao.addInimigo(atirador(5, 5));
        missao.addInimigo(atirador(5, 4));
        missao.addInimigo(atirador(4, 5));

        Random r = new Random(7);
        char[] rota = {'d', 'd', 's', 's', 'a', 'w', 'd', 's'};
        for (int turno = 0; turno < 200; turno++) {
            nave.moverComLimites(rota[turno % rota.length], -5, 5, -5, 5);
            missao.moverInimigos(r, -5, 5, -5, 5);
            Set<String> casas = new HashSet<>();
            for (Inimigo i : missao.getInimigos()) {
                assertFalse(!casas.add(i.getX() + "," + i.getY()),
                        "dois inimigos na mesma casa no turno " + turno);
            }
        }
    }
}
