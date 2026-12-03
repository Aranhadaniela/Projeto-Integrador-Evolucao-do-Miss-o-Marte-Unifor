package com.marte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.marte.input.FonteDeAcoes;

/** Adapter: teclas do libGDX para o vocabulario de acoes do jogo. */
final class TecladoAcoes implements FonteDeAcoes {

    private static boolean tecla(int... teclas) {
        for (int t : teclas) {
            if (Gdx.input.isKeyJustPressed(t)) return true;
        }
        return false;
    }

    @Override
    public char proximaAcao() {
        if (tecla(Input.Keys.ESCAPE, Input.Keys.BACK)) return 'm';
        if (tecla(Input.Keys.G)) return 'g';
        if (tecla(Input.Keys.NUM_1)) return '1';
        if (tecla(Input.Keys.NUM_2)) return '2';
        if (tecla(Input.Keys.NUM_3)) return '3';
        if (tecla(Input.Keys.NUM_4)) return '4';
        if (tecla(Input.Keys.R)) return 'r';
        if (tecla(Input.Keys.W, Input.Keys.UP)) return 'w';
        if (tecla(Input.Keys.S, Input.Keys.DOWN)) return 's';
        if (tecla(Input.Keys.A, Input.Keys.LEFT)) return 'a';
        if (tecla(Input.Keys.D, Input.Keys.RIGHT)) return 'd';
        if (tecla(Input.Keys.C)) return 'c';
        if (tecla(Input.Keys.Q)) return 'q';
        return NENHUMA;
    }
}
