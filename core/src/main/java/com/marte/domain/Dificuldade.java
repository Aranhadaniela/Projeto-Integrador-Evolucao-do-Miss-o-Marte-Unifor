package com.marte.domain;

import static com.marte.domain.TipoInimigo.ATIRADOR;
import static com.marte.domain.TipoInimigo.COMUM;
import static com.marte.domain.TipoInimigo.PATRULHEIRO;
import static com.marte.domain.TipoInimigo.PERSEGUIDOR;

import java.util.List;

/**
 * Cada nivel carrega seus parametros: um novo nivel e uma nova constante, sem editar o gerador, a
 * partida nem a tela (OCP). A lista de tipos define quantos inimigos o nivel tem e de que tipo.
 *
 * <p>Sprint 5: o Facil passou a ser o antigo Medio e o Medio o antigo Dificil com mais um perseguidor;
 * o Dificil tem tres naves atiradoras. O Muito Dificil tem mapa maior (15x15), quatro atiradoras com
 * recarga mais curta, asteroides que soltam gas e seis tripulantes. Fora do Facil a base e sorteada.
 */
public enum Dificuldade {
    FACIL("Fácil", '1', 5, 5, 2, 20, false, RitmoDeTiro.NORMAL, false,
            COMUM, PATRULHEIRO),
    MEDIO("Médio", '2', 5, 5, 3, 45, true, RitmoDeTiro.NORMAL, false,
            COMUM, PATRULHEIRO, PERSEGUIDOR, PERSEGUIDOR),
    DIFICIL("Difícil", '3', 5, 5, 3, 50, true, RitmoDeTiro.NORMAL, false,
            COMUM, PATRULHEIRO, ATIRADOR, ATIRADOR, ATIRADOR),
    MUITO_DIFICIL("Muito Difícil", '4', 7, 6, 6, 80, true, RitmoDeTiro.RAPIDO, true,
            COMUM, PATRULHEIRO, ATIRADOR, ATIRADOR, ATIRADOR, ATIRADOR);

    /** Capacidade minima da nave (a da versao-base). */
    private static final int CAPACIDADE_BASE = 5;

    private final String rotulo;
    private final char tecla;
    private final Tabuleiro tabuleiro;
    private final int passageiros;
    private final int asteroides;
    private final int pontuacaoInicial;
    private final boolean baseAleatoria;
    private final RitmoDeTiro ritmoDeTiro;
    private final boolean asteroidesComGas;
    private final List<TipoInimigo> tiposDeInimigo;

    Dificuldade(String rotulo, char tecla, int raio, int passageiros, int asteroides, int pontuacaoInicial,
                boolean baseAleatoria, RitmoDeTiro ritmoDeTiro, boolean asteroidesComGas,
                TipoInimigo... tiposDeInimigo) {
        this.rotulo = rotulo;
        this.tecla = tecla;
        this.tabuleiro = Tabuleiro.quadrado(raio);
        this.passageiros = passageiros;
        this.asteroides = asteroides;
        this.pontuacaoInicial = pontuacaoInicial;
        this.baseAleatoria = baseAleatoria;
        this.ritmoDeTiro = ritmoDeTiro;
        this.asteroidesComGas = asteroidesComGas;
        this.tiposDeInimigo = List.of(tiposDeInimigo);
    }

    public int passageiros() { return passageiros; }
    public int asteroides() { return asteroides; }
    public int inimigos() { return tiposDeInimigo.size(); }
    public int pontuacaoInicial() { return pontuacaoInicial; }
    public Tabuleiro tabuleiro() { return tabuleiro; }
    /** Se a base de pouso (inicio e chegada) e sorteada a cada partida. */
    public boolean baseAleatoria() { return baseAleatoria; }
    public RitmoDeTiro ritmoDeTiro() { return ritmoDeTiro; }
    /** Se os asteroides soltam gas periodicamente (quem estiver ao lado perde meio coracao). */
    public boolean asteroidesComGas() { return asteroidesComGas; }
    /** Tecla e botao que escolhem o nivel ('1'..'4'). */
    public char tecla() { return tecla; }

    /** Cabe toda a tripulacao do nivel: a missao sempre pode ser vencida numa so viagem. */
    public int capacidadeNave() {
        return Math.max(CAPACIDADE_BASE, passageiros);
    }

    /** Tipo do n-esimo inimigo do nivel; alem da tabela, inimigo comum. */
    public TipoInimigo tipoInimigo(int indice) {
        return indice < tiposDeInimigo.size() ? tiposDeInimigo.get(indice) : COMUM;
    }

    /** Nivel escolhido pela tecla/botao, ou {@code null} se a tecla nao for de nivel. */
    public static Dificuldade daTecla(char tecla) {
        for (Dificuldade d : values()) {
            if (d.tecla == tecla) return d;
        }
        return null;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
