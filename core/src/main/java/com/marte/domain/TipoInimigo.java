package com.marte.domain;

import java.util.function.BiFunction;

/** Factory Method: cada tipo sabe criar o inimigo com o seu comportamento (sem switch por tipo). */
public enum TipoInimigo {
    COMUM((minX, maxX) -> new MovimentoAleatorio(), false),
    PATRULHEIRO(MovimentoPatrulha::new, false),
    PERSEGUIDOR((minX, maxX) -> new MovimentoPerseguidor(), false),
    /** Nave caçadora: persegue como o perseguidor e dispara projeteis em tempo real. */
    ATIRADOR((minX, maxX) -> new MovimentoPerseguidor(), true);

    private final BiFunction<Integer, Integer, ComportamentoInimigo> comportamento;
    private final boolean atira;

    TipoInimigo(BiFunction<Integer, Integer, ComportamentoInimigo> comportamento, boolean atira) {
        this.comportamento = comportamento;
        this.atira = atira;
    }

    public Inimigo criar(int x, int y, int minX, int maxX) {
        return new Inimigo(x, y, this, comportamento.apply(minX, maxX));
    }

    /** Se inimigos deste tipo disparam projeteis. */
    public boolean atira() {
        return atira;
    }
}
