package com.marte.server.ratelimit;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Limite de requisicoes por chave (ex.: IP) em janela fixa: no maximo {@code limite} pedidos a cada
 * {@code janela}. Classe pura (sem Spring/web) com relogio injetado, testada sem servidor. Guarda so
 * contadores em memoria; janelas vencidas sao descartadas para o mapa nao crescer sem fim.
 */
public class LimitadorDeRequisicoes {

    /** Resultado de uma tentativa: se foi aceita e, se nao, em quantos segundos tentar de novo. */
    public record Decisao(boolean permitida, long tentarEmSegundos) {
    }

    private record Janela(long inicioMillis, int pedidos) {
    }

    private static final int LIMPAR_ACIMA_DE = 10_000;

    private final int limite;
    private final long janelaMillis;
    private final Clock clock;
    private final Map<String, Janela> janelas = new ConcurrentHashMap<>();

    public LimitadorDeRequisicoes(int limite, Duration janela, Clock clock) {
        if (limite < 1) throw new IllegalArgumentException("limite deve ser >= 1");
        this.limite = limite;
        this.janelaMillis = janela.toMillis();
        this.clock = clock;
    }

    public Decisao tentar(String chave) {
        long agora = clock.millis();
        if (janelas.size() > LIMPAR_ACIMA_DE) {
            janelas.values().removeIf(j -> agora - j.inicioMillis() >= janelaMillis);
        }
        Janela j = janelas.compute(chave, (k, atual) ->
                atual == null || agora - atual.inicioMillis() >= janelaMillis
                        ? new Janela(agora, 1)
                        : new Janela(atual.inicioMillis(), atual.pedidos() + 1));
        if (j.pedidos() <= limite) return new Decisao(true, 0);
        long restante = j.inicioMillis() + janelaMillis - agora;
        return new Decisao(false, Math.max(1, (restante + 999) / 1000));
    }
}
