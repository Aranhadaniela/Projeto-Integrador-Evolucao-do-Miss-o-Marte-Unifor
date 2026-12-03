
package com.marte.application;

import com.marte.domain.Asteroide;
import com.marte.domain.Dificuldade;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Passageiro;
import com.marte.domain.Projetil;
import com.marte.domain.RitmoDeTiro;
import com.marte.domain.Tabuleiro;

import java.util.ArrayList;
import java.util.List;

import java.util.Random;
import java.util.function.LongSupplier;

/**
 * Uma partida em andamento: aplica os comandos do jogador (turnos) e avanca os perigos em tempo real.
 * GRASP Controller da camada de aplicacao: a tela so repassa comandos e le o estado. Nao conhece libGDX.
 */
public class Partida {

    public enum ResultadoComando {
        MOVIMENTOU,
        PASSAGEIRO_RESGATADO,
        NENHUM_PASSAGEIRO,
        NAVE_CHEIA,
        COMANDO_INVALIDO,
        ABORTOU,
        PARTIDA_ENCERRADA
    }

    private final Missao missao;
    private final int minX;
    private final int maxX;
    private final int minY;
    private final int maxY;
    private final LongSupplier relogioNanos;
    private final long inicio;
    private final Artilharia artilharia;
    private final ErupcoesDeGas erupcoes;
    private final Escudo escudo = new Escudo();
    private final List<PerigoEmTempoReal> perigos = new ArrayList<>();

    private int pontuacao;
    private int movimentos;
    private boolean encerrada;
    private boolean vitoria;
    private boolean abortada;

    public Partida(
            Missao missao,
            int pontuacaoInicial,
            int minX,
            int maxX,
            int minY,
            int maxY) {
        this(missao, pontuacaoInicial, minX, maxX, minY, maxY, System::nanoTime);
    }

    /** Partida com os parametros do nivel: mapa, pontuacao inicial, ritmo de tiro e gas dos asteroides. */
    public Partida(Missao missao, Dificuldade dificuldade) {
        this(missao, dificuldade, System::nanoTime);
    }

    public Partida(Missao missao, Dificuldade dificuldade, LongSupplier relogioNanos) {
        this(missao, dificuldade.pontuacaoInicial(), dificuldade.tabuleiro(), dificuldade.ritmoDeTiro(),
                dificuldade.asteroidesComGas(), relogioNanos);
    }

    /** O relogio e injetado para a duracao ser testavel de forma deterministica. */
    public Partida(
            Missao missao,
            int pontuacaoInicial,
            int minX,
            int maxX,
            int minY,
            int maxY,
            LongSupplier relogioNanos) {
        this(missao, pontuacaoInicial, new Tabuleiro(minX, maxX, minY, maxY), RitmoDeTiro.NORMAL, false, relogioNanos);
    }

    private Partida(Missao missao, int pontuacaoInicial, Tabuleiro tabuleiro, RitmoDeTiro ritmo,
                    boolean asteroidesComGas, LongSupplier relogioNanos) {
        this.missao = missao;
        this.pontuacao = pontuacaoInicial;
        this.minX = tabuleiro.minX();
        this.maxX = tabuleiro.maxX();
        this.minY = tabuleiro.minY();
        this.maxY = tabuleiro.maxY();
        this.relogioNanos = relogioNanos;
        this.inicio = relogioNanos.getAsLong();
        this.artilharia = new Artilharia(missao, tabuleiro, ritmo, escudo);
        this.erupcoes = asteroidesComGas ? new ErupcoesDeGas(missao, escudo) : null;
        perigos.add(artilharia);
        if (erupcoes != null) perigos.add(erupcoes);
    }

    public ResultadoComando executarComando(char comando, Random random) {

        if (encerrada) {
            return ResultadoComando.PARTIDA_ENCERRADA;
        }

        Nave nave = missao.getNave();
        char acao = Character.toLowerCase(comando);
        ResultadoComando resultado;

        switch (acao) {
            case 'w':
            case 'a':
            case 's':
            case 'd':
                nave.moverComLimites(
                        acao, minX, maxX, minY, maxY
                );
                pontuacao--;
                movimentos++;
                resultado = ResultadoComando.MOVIMENTOU;
                break;

            case 'c':
                Passageiro passageiro = missao.passageiroNaPosicao();

                if (passageiro == null) {
                    resultado = ResultadoComando.NENHUM_PASSAGEIRO;
                } else if (missao.embarcarPassageiroNaPosicao()) {
                    pontuacao += passageiro.getPontuacao();
                    resultado = ResultadoComando.PASSAGEIRO_RESGATADO;
                } else {
                    resultado = ResultadoComando.NAVE_CHEIA;
                }
                break;

            case 'q':
                encerrada = true;
                abortada = true;
                return ResultadoComando.ABORTOU;

            default:
                resultado = ResultadoComando.COMANDO_INVALIDO;
                break;
        }

        if (resultado == ResultadoComando.COMANDO_INVALIDO) {
            return resultado;
        }

        missao.moverInimigos(random, minX, maxX, minY, maxY);
        if (missao.verificaColisao()) {
            nave.perderVida();
        }

        if (missao.vitoriaAlcancada()) {
            vitoria = true;
            encerrada = true;
        } else if (nave.getVidas() <= 0 || pontuacao <= 0) {
            encerrada = true;
        }

        return resultado;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public int getMovimentos() {
        return movimentos;
    }

    public int getVidas() {
        return missao.getNave().getVidas();
    }

    public boolean isEncerrada() {
        return encerrada;
    }

    public boolean isVitoria() {
        return vitoria;
    }

    /**
     * Avanca o tempo real da partida: todos os perigos (disparos, gas) em passos curtos, com um unico
     * escudo de invulnerabilidade. Chamado pela interface grafica a cada quadro; o console, que e por
     * turnos, nao chama e por isso nao tem disparos nem gas.
     */
    public EventosTempoReal avancarTempo(float segundos, Random random) {
        if (encerrada) return EventosTempoReal.NENHUM;
        float restante = Math.max(0f, segundos);
        EventosTempoReal eventos = EventosTempoReal.NENHUM;
        while (restante > 0f && !encerrada) {
            float passo = Math.min(Artilharia.PASSO_MAXIMO, restante);
            restante -= passo;
            escudo.passarTempo(passo);
            for (PerigoEmTempoReal p : perigos) eventos = eventos.mais(p.passo(passo, random));
            if (missao.getNave().getVidas() <= 0) encerrada = true;
        }
        return eventos;
    }

    /** Fase do gas de um asteroide (sempre CALMO nos niveis sem asteroides instaveis). */
    public ErupcoesDeGas.Fase faseDoGas(Asteroide a) {
        return erupcoes == null ? ErupcoesDeGas.Fase.CALMO : erupcoes.fase(a);
    }

    public float progressoDoGas(Asteroide a) {
        return erupcoes == null ? 0f : erupcoes.progresso(a);
    }

    public List<Projetil> getProjeteis() {
        return artilharia.projeteis();
    }

    public boolean prestesAAtirar(Inimigo inimigo) {
        return !encerrada && artilharia.prestesAAtirar(inimigo);
    }

    public boolean isNaveInvulneravel() {
        return escudo.ativo();
    }

    public int getMeiasVidas() {
        return missao.getNave().getMeiasVidas();
    }

    Artilharia artilharia() {
        return artilharia;
    }

    /** Verdadeiro se o jogador encerrou a missao com 'q' (nem vitoria nem derrota). */
    public boolean isAbortada() {
        return abortada;
    }

    public long getDuracaoSegundos() {
        return (relogioNanos.getAsLong() - inicio) / 1_000_000_000;
    }
}
