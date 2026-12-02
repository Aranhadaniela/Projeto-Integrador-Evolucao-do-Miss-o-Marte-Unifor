package com.marte.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

class ComportamentoInimigoTest {

    private static final int MIN = -5;
    private static final int MAX = 5;

    @Test
    void perseguidorAproximaSeDaNaveSoACadaSegundoTurno() {
        Nave nave = new Nave("A-1", 5); // em (0,0)
        Inimigo e = TipoInimigo.PERSEGUIDOR.criar(4, 0, MIN, MAX);
        Random r = new Random(1);

        e.mover(nave, r, MIN, MAX, MIN, MAX);
        assertEquals(4, e.getX(), "primeiro turno: descansa");
        e.mover(nave, r, MIN, MAX, MIN, MAX);
        assertEquals(3, e.getX(), "segundo turno: anda uma casa em direcao a nave");
        assertEquals(0, e.getY());
    }

    @Test
    void perseguidorUsaOEixoDeMaiorDistancia() {
        Nave nave = new Nave("A-1", 5);
        Inimigo e = TipoInimigo.PERSEGUIDOR.criar(1, 4, MIN, MAX);
        Random r = new Random(1);
        e.mover(nave, r, MIN, MAX, MIN, MAX);
        e.mover(nave, r, MIN, MAX, MIN, MAX);
        assertEquals(1, e.getX());
        assertEquals(3, e.getY());
    }

    @Test
    void patrulheiroInverteOSentidoNosLimites() {
        Inimigo e = TipoInimigo.PATRULHEIRO.criar(4, 2, MIN, MAX);
        Nave nave = new Nave("A-1", 5);
        Random r = new Random(1);
        int[] esperado = {5, 4, 3};
        for (int x : esperado) {
            e.mover(nave, r, MIN, MAX, MIN, MAX);
            assertEquals(x, e.getX());
            assertEquals(2, e.getY());
        }
    }

    @Test
    void inimigoNuncaSaiDoTabuleiro() {
        Nave nave = new Nave("A-1", 5);
        Random r = new Random(7);
        for (TipoInimigo tipo : TipoInimigo.values()) {
            Inimigo e = tipo.criar(MAX, MAX, MIN, MAX);
            for (int i = 0; i < 200; i++) {
                e.mover(nave, r, MIN, MAX, MIN, MAX);
                assertTrue(e.getX() >= MIN && e.getX() <= MAX && e.getY() >= MIN && e.getY() <= MAX);
            }
        }
    }

    @Test
    void inimigoComumMantemOMovimentoDaVersaoBase() {
        // Mesma semente: o comportamento aleatorio deve produzir a mesma trajetoria que o Inimigo antigo.
        Inimigo novo = new Inimigo(0, 0);
        int x = 0;
        int y = 0;
        Random a = new Random(42);
        Random b = new Random(42);
        for (int i = 0; i < 50; i++) {
            novo.mover(a, MIN, MAX, MIN, MAX);
            switch (b.nextInt(4)) {
                case 0: if (x < MAX) x++; break;
                case 1: if (x > MIN) x--; break;
                case 2: if (y < MAX) y++; break;
                default: if (y > MIN) y--; break;
            }
            assertEquals(x, novo.getX());
            assertEquals(y, novo.getY());
        }
    }
}
