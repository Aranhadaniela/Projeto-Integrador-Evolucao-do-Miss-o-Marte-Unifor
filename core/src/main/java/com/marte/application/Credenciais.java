package com.marte.application;

/** Checagem de preenchimento do formulario de login (o servidor valida o restante). */
public record Credenciais(String usuario, String senha) {

    public boolean completa() {
        return usuario != null && !usuario.isEmpty() && senha != null && !senha.isEmpty();
    }
}
