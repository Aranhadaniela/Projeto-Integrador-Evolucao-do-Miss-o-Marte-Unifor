package com.marte.application;

/**
 * O que aconteceu em um avanco de tempo real: disparos e acertos na nave, por origem. A tela usa para
 * tocar sons e mostrar efeitos; nao contem regra.
 */
public record EventosTempoReal(int disparos, boolean atingidoPorDisparo, boolean atingidoPorGas) {

    public static final EventosTempoReal NENHUM = new EventosTempoReal(0, false, false);

    /** Se a nave perdeu meia vida neste avanco, por qualquer perigo. */
    public boolean atingiu() {
        return atingidoPorDisparo || atingidoPorGas;
    }

    /** Junta os eventos de dois perigos do mesmo avanco. */
    public EventosTempoReal mais(EventosTempoReal outro) {
        return new EventosTempoReal(disparos + outro.disparos,
                atingidoPorDisparo || outro.atingidoPorDisparo,
                atingidoPorGas || outro.atingidoPorGas);
    }
}
