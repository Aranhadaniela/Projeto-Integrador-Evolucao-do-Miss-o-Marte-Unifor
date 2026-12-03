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

    /** Atingido por um disparo; mostra os coracoes restantes, com meio coracao. */
    public static String atingido(int meiasVidas) {
        return "Atingido por um disparo! Vida: " + coracoes(meiasVidas) + " coracoes";
    }

    static String coracoes(int meiasVidas) {
        return (meiasVidas / 2) + (meiasVidas % 2 == 1 ? ",5" : "");
    }

    public static String inicio() { return "Resgate a tripulacao e volte a base de pouso. Cuidado com os perigos!"; }
    public static String movimento() { return "Nave em movimento."; }
    public static String semPassageiro() { return "Nao existe passageiro nesta posicao."; }
    public static String naveCheia() { return "A nave esta cheia!"; }
    public static String abortada() { return "Missao encerrada pelo jogador."; }
    public static String vitoria() { return "Vitoria! Todos resgatados. Pressione R para jogar novamente."; }
    public static String derrota() { return "Derrota! Pressione R para tentar novamente."; }
    public static String voltarABase() { return "Todos a bordo! Volte para a base de pouso."; }

    /** Pegou o gas de um asteroide instavel (modo Muito Dificil). */
    public static String atingidoPorGas(int meiasVidas) {
        return "Gas toxico do asteroide! Vida: " + coracoes(meiasVidas) + " coracoes";
    }

    /** Titulo do painel de fim de partida. */
    public static String tituloFim(Partida p) {
        if (p.isVitoria()) return "MISSAO CUMPRIDA!";
        if (p.isAbortada()) return "MISSAO ABORTADA";
        return "MISSAO FRACASSADA";
    }

    /** Linha de resumo do painel de fim de partida. */
    public static String resumoFim(Partida p, int resgatados) {
        return "Pontos: " + p.getPontuacao()
                + "   Movimentos: " + p.getMovimentos()
                + "   Resgatados: " + resgatados
                + "   Tempo: " + p.getDuracaoSegundos() + "s";
    }

    /** Dica exibida quando a nave esta sobre um passageiro. */
    public static String dicaEmbarque(Passageiro p) {
        return "C: embarcar " + p.getNome() + " (" + p.getTipo() + ", +" + p.getPontuacao() + ")";
    }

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

    /** Aviso quando o servidor recusa o token: a partida segue como convidado. */
    public static String sessaoExpirada() { return "Sessao expirada, entre novamente (MENU). Jogando como convidado."; }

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
