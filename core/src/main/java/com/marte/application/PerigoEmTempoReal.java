package com.marte.application;

import java.util.Random;

/**
 * Um perigo que age com o passar do tempo (nao por turno): disparos das naves atiradoras, gas dos
 * asteroides. A {@link Partida} avanca todos pela mesma interface (polimorfismo, GRASP), entao um
 * perigo novo e uma classe nova, sem mudar a partida nem a tela (OCP).
 */
public interface PerigoEmTempoReal {

    /** Avanca um passo curto de simulacao (ate alguns centesimos de segundo). */
    EventosTempoReal passo(float segundos, Random random);
}
