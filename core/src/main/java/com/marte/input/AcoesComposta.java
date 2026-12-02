package com.marte.input;

import java.util.List;

/** Composite: consulta as fontes em ordem e devolve a primeira acao encontrada. */
public final class AcoesComposta implements FonteDeAcoes {

    private final List<FonteDeAcoes> fontes;

    public AcoesComposta(FonteDeAcoes... fontes) {
        this.fontes = List.of(fontes);
    }

    @Override
    public char proximaAcao() {
        for (FonteDeAcoes f : fontes) {
            char acao = f.proximaAcao();
            if (acao != NENHUMA) return acao;
        }
        return NENHUMA;
    }
}
