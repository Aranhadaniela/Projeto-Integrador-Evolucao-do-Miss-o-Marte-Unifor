package com.marte.application;

import com.marte.domain.Nave;

/**
 * Invulnerabilidade curta depois de um acerto, compartilhada por todos os perigos em tempo real: um
 * disparo e o gas no mesmo instante tiram so meio coracao. Unico dono da regra "pode levar dano agora?"
 * (GRASP Information Expert); quem causa dano so pede {@link #atingir(Nave)}.
 */
public class Escudo {

    /** Depois de um acerto, a nave fica este tempo sem levar outro. */
    public static final float DURACAO = 1.2f;

    private float restante;

    /** Tira meio coracao se a nave nao estiver protegida; devolve se o acerto contou. */
    public boolean atingir(Nave nave) {
        if (restante > 0f) return false;
        nave.perderMeiaVida();
        restante = DURACAO;
        return true;
    }

    public void passarTempo(float segundos) {
        restante = Math.max(0f, restante - segundos);
    }

    public boolean ativo() {
        return restante > 0f;
    }
}
