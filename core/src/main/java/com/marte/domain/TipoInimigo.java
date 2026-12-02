package com.marte.domain;

import java.util.function.BiFunction;

/** Factory Method: cada tipo sabe criar o inimigo com o seu comportamento (sem switch por tipo). */
public enum TipoInimigo {
    COMUM((minX, maxX) -> new MovimentoAleatorio()),
    PATRULHEIRO(MovimentoPatrulha::new),
    PERSEGUIDOR((minX, maxX) -> new MovimentoPerseguidor());

    private final BiFunction<Integer, Integer, ComportamentoInimigo> comportamento;

    TipoInimigo(BiFunction<Integer, Integer, ComportamentoInimigo> comportamento) {
        this.comportamento = comportamento;
    }

    public Inimigo criar(int x, int y, int minX, int maxX) {
        return new Inimigo(x, y, this, comportamento.apply(minX, maxX));
    }
}
