
package com.marte.application;

import com.marte.domain.Nave;
import com.marte.domain.Passageiro;

import java.util.Random;
import java.util.function.LongSupplier;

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

    /** O relogio e injetado para a duracao ser testavel de forma deterministica. */
    public Partida(
            Missao missao,
            int pontuacaoInicial,
            int minX,
            int maxX,
            int minY,
            int maxY,
            LongSupplier relogioNanos) {

        this.missao = missao;
        this.pontuacao = pontuacaoInicial;
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
        this.relogioNanos = relogioNanos;
        this.inicio = relogioNanos.getAsLong();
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

    /** Verdadeiro se o jogador encerrou a missao com 'q' (nem vitoria nem derrota). */
    public boolean isAbortada() {
        return abortada;
    }

    public long getDuracaoSegundos() {
        return (relogioNanos.getAsLong() - inicio) / 1_000_000_000;
    }
}
