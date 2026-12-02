package com.marte.application;

import com.marte.api.Session;
import java.util.concurrent.Executor;

/**
 * Controla o envio unico do resultado de cada partida e o texto de status para a tela. A
 * resposta volta pelo executor da thread do jogo; respostas de uma partida anterior (apos
 * reiniciar) sao descartadas. Sem libGDX.
 */
public class EnvioDaPartida {

    private final PublicadorDePartida publicador;
    private final Session session;
    private final Executor threadDoJogo;

    private int geracao;
    private boolean publicada;
    private volatile String status = "";

    public EnvioDaPartida(PublicadorDePartida publicador, Session session, Executor threadDoJogo) {
        this.publicador = publicador;
        this.session = session;
        this.threadDoJogo = threadDoJogo;
    }

    /** Chamar ao iniciar uma nova partida. */
    public void reiniciar() {
        geracao++;
        publicada = false;
        status = "";
    }

    /** Publica uma unica vez quando a partida termina; {@code aoConcluir} roda na thread do jogo. */
    public void publicarSeTerminou(Partida partida, Runnable aoConcluir) {
        if (!partida.isEncerrada() || publicada) return;
        publicada = true;
        final int minhaGeracao = geracao;
        status = session.isLoggedIn()
                ? "Enviando resultado ao servidor..."
                : MensagensPartida.envio(new PublicadorDePartida.Resultado(true, PublicadorDePartida.Envio.NAO_LOGADO, null));
        publicador.publicar(partida.getPontuacao(), partida.getDuracaoSegundos())
                .thenAccept(r -> threadDoJogo.execute(() -> {
                    if (minhaGeracao != geracao) return;
                    status = MensagensPartida.envio(r);
                    aoConcluir.run();
                }));
    }

    public String status() { return status; }
}
