package com.marte.domain;

public enum Dificuldade {
    FACIL, MEDIO, DIFICIL;

    @Override
    public String toString() {
        switch (this) {
            case FACIL: return "Fácil";
            case DIFICIL: return "Difícil";
            default: return "Médio";
        }
    }
}
