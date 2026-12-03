package com.marte.application;

import java.util.Random;

/** Sorteio de tempos usado pelos perigos em tempo real (um so lugar para a formula). */
final class Sorteio {

    private Sorteio() {
    }

    /** Valor uniforme em [min, max). */
    static float entre(Random r, float min, float max) {
        return min + r.nextFloat() * (max - min);
    }
}
