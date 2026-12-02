package com.marte.plataforma;

import com.marte.input.EntradaDeTexto;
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

    /** Se o texto do login e informado pelo teclado virtual do aparelho (celular nao tem teclado fisico). */
    boolean usaTecladoVirtual();

    /** Como o texto do login e pedido quando {@link #usaTecladoVirtual()} e verdadeiro. */
    EntradaDeTexto entradaDeTexto();
}
