package com.marte.application;

import com.marte.domain.Asteroide;
import com.marte.domain.Nave;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Random;

/**
 * Asteroides instaveis do modo Muito Dificil: de tempos em tempos cada um solta gas toxico pelos
 * quatro lados. Quem estiver numa casa vizinha (cima, baixo, esquerda ou direita) durante a erupcao
 * perde meio coracao.
 *
 * <p>Ciclo de cada asteroide: CALMO (tempo sorteado) -> AVISO (o asteroide incha e borbulha) -> ERUPCAO
 * (gas nas casas vizinhas) -> CALMO. Sempre da para escapar: a primeira erupcao demora, ha aviso antes
 * de cada uma, os asteroides nao ficam em sincronia e o {@link Escudo} evita acertos seguidos.
 */
public class ErupcoesDeGas implements PerigoEmTempoReal {

    public enum Fase { CALMO, AVISO, ERUPCAO }

    public static final float CALMO_MIN = 2.5f;
    public static final float CALMO_MAX = 4.5f;
    /** A primeira erupcao de cada asteroide so vem depois deste tempo minimo. */
    public static final float PRIMEIRA_MIN = 3.0f;
    public static final float AVISO = 1.0f;
    public static final float ERUPCAO = 0.9f;

    private static final class Estado {
        Fase fase = Fase.CALMO;
        float restante;
        float duracao;

        Estado(float primeira) {
            restante = primeira;
            duracao = primeira;
        }
    }

    private final Missao missao;
    private final Escudo escudo;
    private final Map<Asteroide, Estado> estados = new IdentityHashMap<>();

    public ErupcoesDeGas(Missao missao, Escudo escudo) {
        this.missao = missao;
        this.escudo = escudo;
    }

    @Override
    public EventosTempoReal passo(float segundos, Random random) {
        boolean atingiu = false;
        Nave nave = missao.getNave();
        for (Asteroide a : missao.getAsteroides()) {
            Estado e = estados.computeIfAbsent(a,
                    k -> new Estado(sortear(random, PRIMEIRA_MIN, PRIMEIRA_MIN + CALMO_MAX)));
            e.restante -= segundos;
            if (e.restante <= 0f) proximaFase(e, random);
            if (e.fase == Fase.ERUPCAO && vizinha(a, nave.getX(), nave.getY())) {
                atingiu |= escudo.atingir(nave);
            }
        }
        return atingiu ? new EventosTempoReal(0, false, true) : EventosTempoReal.NENHUM;
    }

    private static void proximaFase(Estado e, Random random) {
        switch (e.fase) {
            case CALMO:
                e.fase = Fase.AVISO;
                e.duracao = AVISO;
                break;
            case AVISO:
                e.fase = Fase.ERUPCAO;
                e.duracao = ERUPCAO;
                break;
            default:
                e.fase = Fase.CALMO;
                e.duracao = sortear(random, CALMO_MIN, CALMO_MAX);
                break;
        }
        e.restante = e.duracao;
    }

    /** Casa (x, y) e uma das quatro vizinhas do asteroide (onde o gas chega). */
    public static boolean vizinha(Asteroide a, int x, int y) {
        return Math.abs(a.getX() - x) + Math.abs(a.getY() - y) == 1;
    }

    public Fase fase(Asteroide a) {
        Estado e = estados.get(a);
        return e == null ? Fase.CALMO : e.fase;
    }

    /** Quanto da fase atual ja passou (0 a 1), para a animacao. */
    public float progresso(Asteroide a) {
        Estado e = estados.get(a);
        if (e == null || e.duracao <= 0f) return 0f;
        return Math.min(1f, Math.max(0f, 1f - e.restante / e.duracao));
    }

    private static float sortear(Random r, float min, float max) {
        return min + r.nextFloat() * (max - min);
    }
}
