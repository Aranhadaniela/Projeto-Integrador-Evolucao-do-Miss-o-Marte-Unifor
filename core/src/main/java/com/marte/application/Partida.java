
package com.marte.application;

import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Passageiro;
import com.marte.domain.Projetil;

import java.util.List;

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
    private final Artilharia artilharia;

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
        this.artilharia = new Artilharia(missao, minX, maxX, minY, maxY);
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
     * Avanca o tempo real da partida (disparos das naves atiradoras). Chamado pela interface grafica a
     * cada quadro; o console, que e por turnos, nao chama e por isso nao tem disparos.
     */
    public Artilharia.Eventos avancarTempo(float segundos, Random random) {
        if (encerrada) return Artilharia.Eventos.NENHUM;
        Artilharia.Eventos eventos = artilharia.avancar(segundos, random);
        if (missao.getNave().getVidas() <= 0) encerrada = true;
        return eventos;
    }

    public List<Projetil> getProjeteis() {
        return artilharia.projeteis();
    }

    public boolean prestesAAtirar(Inimigo inimigo) {
        return !encerrada && artilharia.prestesAAtirar(inimigo);
    }

    public boolean isNaveInvulneravel() {
        return artilharia.naveInvulneravel();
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
