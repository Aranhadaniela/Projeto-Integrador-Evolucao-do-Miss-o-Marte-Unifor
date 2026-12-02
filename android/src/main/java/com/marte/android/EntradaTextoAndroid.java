package com.marte.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.text.InputType;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import com.badlogic.gdx.Gdx;
import com.marte.input.EntradaDeTexto;
import java.util.function.Consumer;

/**
 * Teclado virtual do Android. Dialogo proprio (em vez do getTextInput do libGDX) para desligar o modo de
 * teclado em tela cheia da paisagem, que escondia o botao OK. Campo de senha oculta a digitacao.
 */
public class EntradaTextoAndroid implements EntradaDeTexto {

    private final Activity activity;

    public EntradaTextoAndroid(Activity activity) {
        this.activity = activity;
    }

    @Override
    public void pedir(String titulo, String atual, boolean senha, Consumer<String> aoConfirmar) {
        activity.runOnUiThread(() -> {
            EditText campo = new EditText(activity);
            campo.setSingleLine(true);
            campo.setText(atual);
            campo.setSelection(campo.getText().length());
            campo.setInputType(InputType.TYPE_CLASS_TEXT
                    | (senha ? InputType.TYPE_TEXT_VARIATION_PASSWORD : InputType.TYPE_TEXT_VARIATION_NORMAL));
            campo.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI | EditorInfo.IME_ACTION_DONE);

            AlertDialog dialogo = new AlertDialog.Builder(activity)
                    .setTitle(titulo)
                    .setView(campo)
                    .setPositiveButton("OK", (d, w) -> {
                        String texto = campo.getText().toString();
                        Gdx.app.postRunnable(() -> aoConfirmar.accept(texto));
                    })
                    .setNegativeButton("Cancelar", (DialogInterface d, int w) -> { })
                    .create();
            campo.setOnEditorActionListener((v, acao, evento) -> {
                dialogo.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                return true;
            });
            dialogo.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
            dialogo.show();
        });
    }
}
