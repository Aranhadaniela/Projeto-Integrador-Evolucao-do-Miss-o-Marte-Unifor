package com.marte.android;

import com.badlogic.gdx.Gdx;
import com.marte.plataforma.Plataforma;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Android: armazenamento do app, servidor no host do emulador (10.0.2.2), botoes por toque. */
public class PlataformaAndroid implements Plataforma {
    @Override public Path diretorioBase() { return Paths.get(Gdx.files.getLocalStoragePath()); }
    @Override public String urlPadraoServidor() { return "http://10.0.2.2:8080"; }
    @Override public boolean usaBotoesVirtuais() { return true; }
    @Override public boolean loginPorToque() { return true; }
}
