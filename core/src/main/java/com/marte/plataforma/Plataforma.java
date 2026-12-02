package com.marte.plataforma;

import java.nio.file.Path;

/**
 * Pontos em que desktop e celular diferem. Cada launcher (lwjgl3, android) fornece sua implementacao
 * e o core nao precisa perguntar "em qual plataforma estou?". Interface pura: sem libGDX nem Android.
 */
public interface Plataforma {

    /** Diretorio gravavel para ranking local e arquivo de configuracao. */
    Path diretorioBase();

    /** Endereco do servidor usado quando nem o ambiente nem o arquivo o definem. */
    String urlPadraoServidor();

    /** Se a interface deve oferecer botoes virtuais acionaveis por toque/clique. */
    boolean usaBotoesVirtuais();

    /** Se um toque na tela de login entra como convidado (celular nao tem teclado fisico). */
    boolean loginPorToque();
}
