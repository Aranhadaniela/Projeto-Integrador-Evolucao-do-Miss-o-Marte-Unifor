package com.marte.input;

import java.util.function.Consumer;

/** Strategy: como o usuario informa um texto (teclado fisico ja tratado pela tela; teclado virtual do celular aqui). */
public interface EntradaDeTexto {

    /** Pede um texto; {@code aoConfirmar} recebe o valor, e nao e chamado se o usuario cancelar. */
    void pedir(String titulo, String atual, boolean senha, Consumer<String> aoConfirmar);
}
