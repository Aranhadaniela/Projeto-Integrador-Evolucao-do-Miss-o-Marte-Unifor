package com.marte.application;

import com.marte.api.MarteApi;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

/**
 * Diz se o servidor esta no ar, perguntando de tempos em tempos (health check). A resposta chega
 * assincrona e volta pelo executor da thread do jogo; respostas de uma verificacao antiga (por exemplo,
 * de um endereco que ja foi trocado) sao descartadas. Sem libGDX: testado sem janela nem rede.
 */
public class MonitorServidor {

    public enum Estado { VERIFICANDO, ONLINE, OFFLINE }

    /** De quanto em quanto tempo (s) volta a perguntar. */
    public static final float INTERVALO = 5f;

    private final Supplier<MarteApi> api;
    private final Executor threadDoJogo;

    private float tempo;
    private float proxima;
    private int geracao;
    private Estado estado = Estado.VERIFICANDO;

    /** {@code api} e um fornecedor porque a API e recriada quando o jogador troca o endereco. */
    public MonitorServidor(Supplier<MarteApi> api, Executor threadDoJogo) {
        this.api = api;
        this.threadDoJogo = threadDoJogo;
    }

    /** Chamar a cada quadro; nao pergunta enquanto {@code pausado} (ex.: login em andamento). */
    public void atualizar(float delta, boolean pausado) {
        tempo += delta;
        if (tempo >= proxima && !pausado) verificarAgora();
    }

    public void verificarAgora() {
        proxima = tempo + INTERVALO;
        final int minha = ++geracao;
        if (estado != Estado.ONLINE) estado = Estado.VERIFICANDO;
        api.get().servidorOnline().thenAccept(ok -> threadDoJogo.execute(() -> {
            if (minha == geracao) estado = Boolean.TRUE.equals(ok) ? Estado.ONLINE : Estado.OFFLINE;
        }));
    }

    /** O endereco mudou: o estado anterior nao vale mais. */
    public void enderecoMudou() {
        estado = Estado.VERIFICANDO;
        verificarAgora();
    }

    public Estado estado() {
        return estado;
    }
}
