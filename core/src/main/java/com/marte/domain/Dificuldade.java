package com.marte.domain;

import static com.marte.domain.TipoInimigo.COMUM;
import static com.marte.domain.TipoInimigo.PATRULHEIRO;
import static com.marte.domain.TipoInimigo.PERSEGUIDOR;

/** Cada nivel carrega seus parametros: um novo nivel e uma nova constante, sem editar o gerador. */
public enum Dificuldade {
    FACIL("Fácil", 4, 1, 30, COMUM),
    MEDIO("Médio", 5, 2, 20, COMUM, PATRULHEIRO),
    DIFICIL("Difícil", 5, 3, 45, COMUM, PATRULHEIRO, PERSEGUIDOR);

    private final String rotulo;
    private final int passageiros;
    private final int perigos;
    private final int pontuacaoInicial;
    private final TipoInimigo[] tiposDeInimigo;

    Dificuldade(String rotulo, int passageiros, int perigos, int pontuacaoInicial, TipoInimigo... tiposDeInimigo) {
        this.rotulo = rotulo;
        this.passageiros = passageiros;
        this.perigos = perigos;
        this.pontuacaoInicial = pontuacaoInicial;
        this.tiposDeInimigo = tiposDeInimigo;
    }

    public int passageiros() { return passageiros; }
    public int perigos() { return perigos; }
    public int pontuacaoInicial() { return pontuacaoInicial; }

    /** Tipo do n-esimo inimigo do nivel; alem da tabela, inimigo comum. */
    public TipoInimigo tipoInimigo(int indice) {
        return indice < tiposDeInimigo.length ? tiposDeInimigo[indice] : COMUM;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
