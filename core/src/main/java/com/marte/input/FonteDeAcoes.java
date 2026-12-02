package com.marte.input;

/**
 * Strategy: de onde vem a proxima acao do jogador (teclado, toque, ...). Devolve um comando do
 * vocabulario do jogo ('w','a','s','d','c','q','r','1','2','3','g','m') ou {@link #NENHUMA}.
 * Interface pura: as telas dependem dela, nao de dispositivos.
 */
public interface FonteDeAcoes {

    char NENHUMA = 0;

    char proximaAcao();
}
