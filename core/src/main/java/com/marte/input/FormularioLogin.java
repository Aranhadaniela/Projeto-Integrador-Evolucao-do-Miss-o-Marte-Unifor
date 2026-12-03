package com.marte.input;

import com.marte.application.Credenciais;

/**
 * Estado do formulario da tela inicial: usuario, senha, endereco do servidor, campo em foco e modo
 * (entrar ou criar conta). Valida o que e digitado (so ASCII imprimivel, com limite de tamanho). A
 * tela so desenha e repassa teclas e toques. Classe pura, testada sem libGDX.
 */
public class FormularioLogin {

    public enum Campo { USUARIO, SENHA, MODO, SERVIDOR }

    public static final int MAX_USUARIO = 20;
    public static final int MAX_SENHA = 72;
    public static final int MAX_SERVIDOR = 100;

    private final StringBuilder usuario = new StringBuilder();
    private final StringBuilder senha = new StringBuilder();
    private final StringBuilder servidor = new StringBuilder();
    private Campo foco = Campo.USUARIO;
    private boolean modoRegistro;

    public FormularioLogin(String servidorAtual) {
        definirServidor(servidorAtual);
    }

    public void proximoFoco() {
        foco = Campo.values()[(foco.ordinal() + 1) % Campo.values().length];
    }

    public void focoAnterior() {
        int n = Campo.values().length;
        foco = Campo.values()[(foco.ordinal() + n - 1) % n];
    }

    public void focar(Campo campo) {
        foco = campo;
    }

    public Campo foco() {
        return foco;
    }

    /** Tecla digitada no campo em foco ('\b' apaga). Devolve se a tecla foi usada. */
    public boolean digitar(char c) {
        if (foco == Campo.MODO) {
            if (c == ' ') alternarModo();
            return true;
        }
        StringBuilder campo = campo(foco);
        if (c == '\b') {
            if (campo.length() > 0) campo.setLength(campo.length() - 1);
            return true;
        }
        if (aceita(c) && campo.length() < limite(foco)) {
            campo.append(c);
            return true;
        }
        return false;
    }

    /** Substitui o campo inteiro (teclado virtual do celular), filtrando os caracteres. */
    public void preencher(Campo alvo, String texto) {
        StringBuilder campo = campo(alvo);
        campo.setLength(0);
        for (char c : texto.toCharArray()) {
            if (aceita(c) && campo.length() < limite(alvo)) campo.append(c);
        }
    }

    public void alternarModo() {
        modoRegistro = !modoRegistro;
    }

    public boolean modoRegistro() {
        return modoRegistro;
    }

    public Credenciais credenciais() {
        return new Credenciais(usuario.toString(), senha.toString());
    }

    /** A senha nunca fica guardada depois de uma tentativa. */
    public void limparSenha() {
        senha.setLength(0);
    }

    public void definirServidor(String url) {
        servidor.setLength(0);
        if (url != null) preencher(Campo.SERVIDOR, url);
    }

    public String usuario() { return usuario.toString(); }
    public String senhaMascarada() { return "*".repeat(senha.length()); }
    public String servidor() { return servidor.toString(); }

    /** Texto atual do campo (a senha vem vazia: o teclado virtual nao deve mostra-la). */
    public String textoPara(Campo c) {
        return c == Campo.SENHA ? "" : campo(c).toString();
    }

    private StringBuilder campo(Campo c) {
        switch (c) {
            case SENHA: return senha;
            case SERVIDOR: return servidor;
            default: return usuario;
        }
    }

    private static int limite(Campo c) {
        switch (c) {
            case SENHA: return MAX_SENHA;
            case SERVIDOR: return MAX_SERVIDOR;
            default: return MAX_USUARIO;
        }
    }

    private static boolean aceita(char c) {
        return c >= 32 && c < 127;
    }
}
