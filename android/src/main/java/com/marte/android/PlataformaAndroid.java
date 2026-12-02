package com.marte.android;

import com.badlogic.gdx.Gdx;
import android.app.Activity;
import com.marte.input.EntradaDeTexto;
import com.marte.plataforma.Plataforma;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Android: armazenamento do app, servidor no host do emulador (10.0.2.2), botoes por toque. */
public class PlataformaAndroid implements Plataforma {
    private final EntradaDeTexto entrada;

    public PlataformaAndroid(Activity activity) {
        this.entrada = new EntradaTextoAndroid(activity);
    }

    @Override public EntradaDeTexto entradaDeTexto() { return entrada; }
    @Override public Path diretorioBase() { return Paths.get(Gdx.files.getLocalStoragePath()); }
    @Override public String urlPadraoServidor() { return "http://10.0.2.2:8080"; }
    @Override public boolean usaBotoesVirtuais() { return true; }
    @Override public boolean usaTecladoVirtual() { return true; }
}
