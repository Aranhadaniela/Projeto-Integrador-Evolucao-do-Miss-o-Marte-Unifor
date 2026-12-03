
package com.marte.application;

import com.marte.domain.Dificuldade;
import com.marte.domain.Nave;
import com.marte.domain.Passageiro;
import com.marte.domain.RitmoDeTiro;
import com.marte.domain.Tabuleiro;

import java.util.List;
import java.util.Optional;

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
    private final Tabuleiro tabuleiro;
    private final LongSupplier relogioNanos;
    private final long inicio;
    private final Escudo escudo;
    private final List<PerigoEmTempoReal> perigos;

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
        this(missao, dificuldade.pontuacaoInicial(), dificuldade.tabuleiro(), new Escudo(), relogioNanos,
                escudo -> PerigosDoNivel.criar(missao, dificuldade, escudo));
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
        this(missao, pontuacaoInicial, new Tabuleiro(minX, maxX, minY, maxY), new Escudo(), relogioNanos,
                escudo -> PerigosDoNivel.criar(missao, new Tabuleiro(minX, maxX, minY, maxY),
                        RitmoDeTiro.NORMAL, false, escudo));
    }

    /** Os perigos sao criados fora (por {@link PerigosDoNivel}) e compartilham o mesmo escudo. */
    private Partida(Missao missao, int pontuacaoInicial, Tabuleiro tabuleiro, Escudo escudo,
                    LongSupplier relogioNanos,
                    java.util.function.Function<Escudo, List<PerigoEmTempoReal>> criarPerigos) {
        this.missao = missao;
        this.pontuacao = pontuacaoInicial;
        this.tabuleiro = tabuleiro;
        this.relogioNanos = relogioNanos;
        this.inicio = relogioNanos.getAsLong();
        this.escudo = escudo;
        this.perigos = List.copyOf(criarPerigos.apply(escudo));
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
                nave.moverComLimites(acao, tabuleiro);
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

        missao.moverInimigos(random, tabuleiro);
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
        EventosTempoReal eventos = SimuladorTempoReal.avancar(segundos, random, escudo, perigos,
                () -> missao.getNave().getVidas() <= 0);
        if (missao.getNave().getVidas() <= 0) encerrada = true;
        return eventos;
    }

    /**
     * O perigo deste tipo, se o nivel o tiver (ex.: {@code ErupcoesDeGas} so no Muito Dificil). Quem
     * desenha um perigo especifico pergunta por ele; a partida nao precisa de um metodo por perigo.
     */
    public <T extends PerigoEmTempoReal> Optional<T> perigo(Class<T> tipo) {
        for (PerigoEmTempoReal p : perigos) {
            if (tipo.isInstance(p)) return Optional.of(tipo.cast(p));
        }
        return Optional.empty();
    }

    public Tabuleiro getTabuleiro() {
        return tabuleiro;
    }

    public boolean isNaveInvulneravel() {
        return escudo.ativo();
    }

    public int getMeiasVidas() {
        return missao.getNave().getMeiasVidas();
    }

    /** Verdadeiro se o jogador encerrou a missao com 'q' (nem vitoria nem derrota). */
    public boolean isAbortada() {
        return abortada;
    }

    public long getDuracaoSegundos() {
        return (relogioNanos.getAsLong() - inicio) / 1_000_000_000;
    }
}
