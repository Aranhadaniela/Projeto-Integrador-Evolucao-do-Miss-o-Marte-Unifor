package com.marte.lwjgl3;

import com.marte.api.ConfigServidor;
import com.marte.plataforma.Plataforma;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Desktop: arquivos no diretorio de trabalho, servidor em localhost, teclado + clique do mouse. */
public class PlataformaDesktop implements Plataforma {
    @Override public Path diretorioBase() { return Paths.get("."); }
    @Override public String urlPadraoServidor() { return ConfigServidor.URL_PADRAO; }
    @Override public boolean usaBotoesVirtuais() { return true; }
    @Override public boolean loginPorToque() { return false; }
}
