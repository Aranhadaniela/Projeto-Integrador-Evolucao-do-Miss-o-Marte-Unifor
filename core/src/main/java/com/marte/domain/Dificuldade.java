package com.marte.domain;

import static com.marte.domain.TipoInimigo.ATIRADOR;
import static com.marte.domain.TipoInimigo.COMUM;
import static com.marte.domain.TipoInimigo.PATRULHEIRO;
import static com.marte.domain.TipoInimigo.PERSEGUIDOR;

import java.util.List;

/**
 * Cada nivel carrega seus parametros: um novo nivel e uma nova constante, sem editar o gerador.
 * A lista de tipos define quantos inimigos o nivel tem e de que tipo.
 *
 * <p>Rebalanceado na Sprint 5: o Facil passou a ser o antigo Medio e o Medio o antigo Dificil com
 * mais um perseguidor; o Dificil tem tres naves atiradoras (perseguem e disparam em tempo real).
 */
public enum Dificuldade {
    FACIL("Fácil", 5, 2, 20, COMUM, PATRULHEIRO),
    MEDIO("Médio", 5, 3, 45, COMUM, PATRULHEIRO, PERSEGUIDOR, PERSEGUIDOR),
    DIFICIL("Difícil", 5, 3, 50, COMUM, PATRULHEIRO, ATIRADOR, ATIRADOR, ATIRADOR);

    private final String rotulo;
    private final int passageiros;
    private final int asteroides;
    private final int pontuacaoInicial;
    private final List<TipoInimigo> tiposDeInimigo;

    Dificuldade(String rotulo, int passageiros, int asteroides, int pontuacaoInicial, TipoInimigo... tiposDeInimigo) {
        this.rotulo = rotulo;
        this.passageiros = passageiros;
        this.asteroides = asteroides;
        this.pontuacaoInicial = pontuacaoInicial;
        this.tiposDeInimigo = List.of(tiposDeInimigo);
    }

    public int passageiros() { return passageiros; }
    public int asteroides() { return asteroides; }
    public int inimigos() { return tiposDeInimigo.size(); }
    public int pontuacaoInicial() { return pontuacaoInicial; }

    /** Tipo do n-esimo inimigo do nivel; alem da tabela, inimigo comum. */
    public TipoInimigo tipoInimigo(int indice) {
        return indice < tiposDeInimigo.size() ? tiposDeInimigo.get(indice) : COMUM;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
