package com.marte.domain;

/** Factory Method: cria o inimigo com o comportamento correspondente ao tipo. */
public enum TipoInimigo {
    COMUM, PATRULHEIRO, PERSEGUIDOR;

    public Inimigo criar(int x, int y, int minX, int maxX) {
        switch (this) {
            case PATRULHEIRO: return new Inimigo(x, y, this, new MovimentoPatrulha(minX, maxX));
            case PERSEGUIDOR: return new Inimigo(x, y, this, new MovimentoPerseguidor());
            default: return new Inimigo(x, y, this, new MovimentoAleatorio());
        }
    }
}
