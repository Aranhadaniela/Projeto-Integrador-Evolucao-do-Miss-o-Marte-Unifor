package com.marte.application;

import java.util.List;
import java.util.Random;
import java.util.function.BooleanSupplier;

/**
 * Avanca o tempo real em passos curtos (para uma bolinha nao "atravessar" a nave em quadros lentos):
 * a cada passo o escudo descansa e todos os perigos agem. Unico lugar com esse laco, usado pela
 * {@link Partida} e pela {@link Artilharia} isolada nos testes.
 */
final class SimuladorTempoReal {

    /** Maior passo de simulacao, em segundos. */
    static final float PASSO_MAXIMO = 0.05f;

    private SimuladorTempoReal() {
    }

    /** Avanca {@code segundos}; para antes se {@code parar} ficar verdadeiro (ex.: nave sem vidas). */
    static EventosTempoReal avancar(float segundos, Random random, Escudo escudo,
                                    List<? extends PerigoEmTempoReal> perigos, BooleanSupplier parar) {
        float restante = Math.max(0f, segundos);
        EventosTempoReal eventos = EventosTempoReal.NENHUM;
        while (restante > 0f && !parar.getAsBoolean()) {
            float passo = Math.min(PASSO_MAXIMO, restante);
            restante -= passo;
            escudo.passarTempo(passo);
            for (PerigoEmTempoReal p : perigos) eventos = eventos.mais(p.passo(passo, random));
        }
        return eventos;
    }
}
