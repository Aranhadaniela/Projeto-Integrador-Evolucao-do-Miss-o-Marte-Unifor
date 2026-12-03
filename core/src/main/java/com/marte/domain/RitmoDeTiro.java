package com.marte.domain;

/**
 * Ritmo das naves atiradoras de um nivel (segundos e quantidade). Fica no nivel ({@link Dificuldade})
 * para que um nivel novo mude o ritmo sem editar a artilharia (OCP).
 */
public record RitmoDeTiro(float recargaMin, float recargaMax, float primeiroTiroMin, float primeiroTiroMax,
                          int maxProjeteis) {

    /** Ritmo do Dificil. */
    public static final RitmoDeTiro NORMAL = new RitmoDeTiro(3.0f, 4.5f, 2.5f, 4.5f, 3);
    /** Muito Dificil: recarga ~40% mais curta e uma bolinha a mais em voo. */
    public static final RitmoDeTiro RAPIDO = new RitmoDeTiro(1.8f, 2.8f, 2.0f, 3.5f, 4);
}
