package com.marte.lwjgl3;

import com.marte.api.ConfigServidor;
import com.marte.input.EntradaDeTexto;
import com.marte.plataforma.Plataforma;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Desktop: arquivos no diretorio de trabalho, servidor em localhost, teclado + clique do mouse. */
public class PlataformaDesktop implements Plataforma {
    @Override public Path diretorioBase() { return Paths.get("."); }
    @Override public String urlPadraoServidor() { return ConfigServidor.URL_PADRAO; }
    @Override public boolean usaBotoesVirtuais() { return true; }
    /** Desktop digita pelo teclado fisico; nunca chamado porque usaTecladoVirtual() e falso. */
    @Override public EntradaDeTexto entradaDeTexto() { return (titulo, atual, senha, aoConfirmar) -> { }; }
    @Override public boolean usaTecladoVirtual() { return false; }
}
