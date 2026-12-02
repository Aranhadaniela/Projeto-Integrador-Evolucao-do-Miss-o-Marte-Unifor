package com.marte.application;

import com.marte.domain.Passageiro;

/** Textos exibidos ao jogador para cada resultado. Sem libGDX, entao e testavel. */
public final class MensagensPartida {

    private MensagensPartida() {}

    public static String resgate(Passageiro p) {
        return "Resgatou " + p.getNome() + " (+" + p.getPontuacao() + " pts)";
    }

    public static String colisao(int vidas) {
        return "Colisao! Vidas restantes: " + vidas;
    }

    public static String movimento() { return "Nave em movimento."; }
    public static String semPassageiro() { return "Nao existe passageiro nesta posicao."; }
    public static String naveCheia() { return "A nave esta cheia!"; }
    public static String abortada() { return "Missao encerrada pelo jogador."; }
    public static String vitoria() { return "Vitoria! Todos resgatados. Pressione R para jogar novamente."; }
    public static String derrota() { return "Derrota! Pressione R para tentar novamente."; }
    public static String voltarABase() { return "Todos a bordo! Volte para a base (0,0)."; }

    public static String envio(PublicadorDePartida.Resultado r) {
        switch (r.envio()) {
            case ENVIADO:
                return "Resultado enviado ao ranking global.";
            case FALHOU:
                return "Salvo localmente. Servidor: " + r.mensagemErro();
            default:
                return "Resultado salvo no ranking local (convidado).";
        }
    }

    public static String credenciaisIncompletas() { return "Preencha usuario e senha."; }

    /** Texto do erro de login/cadastro; status 0 = servidor inalcancavel. */
    public static String erroDeLogin(Throwable erro) {
        Throwable causa = erro;
        while (causa.getCause() != null && !(causa instanceof com.marte.api.ApiClientException)) {
            causa = causa.getCause();
        }
        if (causa instanceof com.marte.api.ApiClientException a && a.status() == 0) {
            return "Servidor indisponivel. Voce pode jogar como convidado (ESC).";
        }
        return causa.getMessage() != null ? causa.getMessage() : "Falha na operacao.";
    }
}
