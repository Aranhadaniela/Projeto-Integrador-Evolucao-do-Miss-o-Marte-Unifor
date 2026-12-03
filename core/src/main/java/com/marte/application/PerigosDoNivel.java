package com.marte.application;

import com.marte.domain.Dificuldade;
import com.marte.domain.RitmoDeTiro;
import com.marte.domain.Tabuleiro;
import java.util.ArrayList;
import java.util.List;

/**
 * Cria os perigos em tempo real de um nivel (GRASP Creator / Pure Fabrication). E o unico lugar que
 * conhece as classes concretas: um perigo novo entra aqui, sem mudar a {@link Partida} (OCP).
 */
final class PerigosDoNivel {

    private PerigosDoNivel() {
    }

    static List<PerigoEmTempoReal> criar(Missao missao, Dificuldade dificuldade, Escudo escudo) {
        return criar(missao, dificuldade.tabuleiro(), dificuldade.ritmoDeTiro(),
                dificuldade.asteroidesComGas(), escudo);
    }

    static List<PerigoEmTempoReal> criar(Missao missao, Tabuleiro tabuleiro, RitmoDeTiro ritmo,
                                         boolean asteroidesComGas, Escudo escudo) {
        List<PerigoEmTempoReal> perigos = new ArrayList<>();
        perigos.add(new Artilharia(missao, tabuleiro, ritmo, escudo));
        if (asteroidesComGas) perigos.add(new ErupcoesDeGas(missao, escudo));
        return perigos;
    }
}
