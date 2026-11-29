package com.marte.domain;

import com.marte.application.Missao;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MissaoTest {

    @Test
    void deveEmbarcarPassageiroNaMesmaPosicao() {
        Nave nave = new Nave("A-1", 3);
        nave.moverComLimites('d', -5, 5, -5, 5);
        Missao missao = new Missao(nave);
        missao.addPassageiro(new Astronauta("Ast. Maria", 1, 0));

        assertTrue(missao.embarcarPassageiroNaPosicao());
        assertTrue(missao.todosEmbarcados());
        assertEquals(1, nave.getPassageiros().size());
    }

    @Test
    void deveDetectarColisaoComAsteroide() {
        Nave nave = new Nave("A-1", 3);
        nave.moverComLimites('s', -5, 5, -5, 5);
        Missao missao = new Missao(nave);
        missao.addAsteroide(new Asteroide(0, 1));

        assertTrue(missao.verificaColisao());
        assertFalse(missao.vitoriaAlcancada());
    }

    @Test
void deveReconhecerVitoriaQuandoNaveRetornaABase() {
    Nave nave = new Nave("A-1", 3);
    Missao missao = new Missao(nave);

    // Sem passageiros restantes e na posição inicial.
    assertTrue(missao.vitoriaAlcancada());

    // Fora da posição inicial, ainda não venceu.
    nave.moverComLimites('d', -5, 5, -5, 5);
    assertFalse(missao.vitoriaAlcancada());
}

@Test
void naoDeveEmbarcarPassageiroQuandoNaveEstiverCheia() {
    Nave nave = new Nave("A-1", 1);

    Passageiro primeiro = new Astronauta("Maria", 0, 0);
    Passageiro segundo = new Engenheiro("Joao", 0, 0);

    assertTrue(nave.embarcar(primeiro));
    assertFalse(nave.embarcar(segundo));

    assertEquals(1, nave.getPassageiros().size());
}

}
