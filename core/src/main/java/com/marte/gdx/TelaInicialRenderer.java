package com.marte.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.marte.application.MonitorServidor;
import com.marte.input.FormularioLogin;
import com.marte.input.FormularioLogin.Campo;
import com.marte.input.MapeadorToqueLogin;
import com.marte.visual.SpriteMarte;

/**
 * Desenha a tela inicial: titulo, botao JOGAR, painel da conta (campos, botoes, servidor online/offline),
 * mensagem e personagens. So le o estado ({@link FormularioLogin}, estado do servidor); as posicoes vem
 * do {@link MapeadorToqueLogin}, o mesmo que traduz os toques.
 */
final class TelaInicialRenderer {

    private static final Color SOMBRA_TITULO = new Color(0.2f, 0.05f, 0.05f, 1f);

    private final Pincel pincel;
    private final SpriteBatch batch;

    // Estado do quadro sendo desenhado.
    private FormularioLogin form;
    private MonitorServidor.Estado estado;
    private float tempo;
    private boolean ocupado;

    TelaInicialRenderer(Pincel pincel) {
        this.pincel = pincel;
        this.batch = pincel.batch();
    }

    void desenhar(FormularioLogin form, MonitorServidor.Estado estado, float tempo, boolean ocupado,
                  String mensagem, boolean mensagemDeErro, boolean tecladoVirtual) {
        this.form = form;
        this.estado = estado;
        this.tempo = tempo;
        this.ocupado = ocupado;
        RecursosVisuais rv = pincel.recursos();
        batch.draw(rv.fundo(), 0, 0, Pincel.LARGURA_MUNDO, Pincel.ALTURA_MUNDO);
        desenharTitulo(rv);
        desenharJogar(rv);
        desenharPainelConta(rv);
        pincel.centralizado(rv.fonte(), mensagem, 0f, Pincel.LARGURA_MUNDO, 106f, mensagemDeErro ? Color.SCARLET : Color.CYAN);
        String ajuda = tecladoVirtual
                ? "Toque em um campo para digitar."
                : "TAB troca de campo, ENTER confirma, ESC joga como convidado.";
        pincel.centralizado(rv.fontePequena(), ajuda, 0f, Pincel.LARGURA_MUNDO, 80f, Color.LIGHT_GRAY);
        desenharPersonagens(rv);
    }

    private void desenharTitulo(RecursosVisuais rv) {
        BitmapFont grande = rv.fonteGrande();
        String titulo = "MISSAO MARTE";
        float tx = (Pincel.LARGURA_MUNDO - pincel.larguraTexto(grande, titulo)) / 2f;
        pincel.texto(grande, titulo, tx + 3f, 593f, SOMBRA_TITULO);
        pincel.texto(grande, titulo, tx, 596f, Pincel.LARANJA);
        float flutua = MathUtils.sin(tempo * 2f) * 6f;
        batch.draw(rv.sprite(SpriteMarte.CHAMA_A), tx - 70f, 545f + flutua, 52f, 52f);
        batch.draw(rv.sprite(SpriteMarte.NAVE), tx - 70f, 545f + flutua, 52f, 52f);
        pincel.centralizado(rv.fonte(), "Resgate a tripulacao perdida em Marte e volte a base em seguranca",
                0f, Pincel.LARGURA_MUNDO, 524f, Pincel.TEXTO_BOTAO);
    }

    /** Botao principal: JOGAR (convidado). */
    private void desenharJogar(RecursosVisuais rv) {
        MapeadorToqueLogin.Area jogar = area(MapeadorToqueLogin.Alvo.CONVIDADO);
        float pulso = 0.85f + 0.15f * MathUtils.sin(tempo * 4f);
        pincel.retangulo(jogar.x() - 3f, jogar.y() - 3f, jogar.largura() + 6f, jogar.altura() + 6f, Color.GOLD, pulso);
        pincel.retangulo(jogar.x(), jogar.y(), jogar.largura(), jogar.altura(), Pincel.BORDA, 1f);
        BitmapFont grande = rv.fonteGrande();
        float escalaOriginal = grande.getData().scaleX;
        grande.getData().setScale(1.8f);
        pincel.centralizado(grande, "JOGAR", jogar.x(), jogar.largura(), jogar.y() + 54f, Color.WHITE);
        grande.getData().setScale(escalaOriginal);
        pincel.centralizado(rv.fontePequena(), "sem conta - ranking local", jogar.x(), jogar.largura(), jogar.y() + 18f,
                Pincel.TEXTO_BOTAO);
    }

    /** Painel opcional: conta para o ranking global e endereco do servidor. */
    private void desenharPainelConta(RecursosVisuais rv) {
        BitmapFont font = rv.fonte();
        BitmapFont pequena = rv.fontePequena();
        pincel.retangulo(260f, 120f, 440f, 278f, Pincel.PAINEL, 1f);
        pincel.retangulo(260f, 396f, 440f, 2f, Pincel.BORDA, 1f);
        pincel.retangulo(260f, 120f, 440f, 2f, Pincel.BORDA, 1f);
        pincel.texto(font, "RANKING GLOBAL (opcional)", 280f, 388f, Pincel.LARANJA);
        pincel.texto(pequena, form.modoRegistro() ? "criar conta" : "entrar", 600f, 386f, Color.LIGHT_GRAY);

        for (MapeadorToqueLogin.Area a : MapeadorToqueLogin.areas()) {
            Campo campo = campoDe(a.alvo());
            if (a.alvo() == MapeadorToqueLogin.Alvo.CONVIDADO) continue;
            if (campo != null && campo != Campo.MODO) {
                pincel.retangulo(a.x(), a.y(), a.largura(), a.altura(), Color.BLACK, 0.55f);
            } else {
                pincel.retangulo(a.x(), a.y(), a.largura(), a.altura(), Pincel.BORDA,
                        a.alvo() == MapeadorToqueLogin.Alvo.CONFIRMAR ? 0.9f : 0.45f);
            }
            if (campo != null && campo == form.foco()) {
                pincel.retangulo(a.x(), a.y(), a.largura(), 2f, Color.GOLD, 1f);
                pincel.retangulo(a.x(), a.y() + a.altura() - 2f, a.largura(), 2f, Color.GOLD, 1f);
            }
        }

        boolean cursor = ((int) (tempo * 2f)) % 2 == 0 && !ocupado;
        MapeadorToqueLogin.Area u = area(MapeadorToqueLogin.Alvo.USUARIO);
        MapeadorToqueLogin.Area s = area(MapeadorToqueLogin.Alvo.SENHA);
        pincel.texto(font, "Usuario: " + form.usuario() + cursor(Campo.USUARIO, cursor), u.x() + 12f, u.y() + 32f, Color.WHITE);
        pincel.texto(font, "Senha:   " + form.senhaMascarada() + cursor(Campo.SENHA, cursor), s.x() + 12f, s.y() + 32f, Color.WHITE);
        MapeadorToqueLogin.Area c = area(MapeadorToqueLogin.Alvo.CONFIRMAR);
        MapeadorToqueLogin.Area m = area(MapeadorToqueLogin.Alvo.ALTERNAR_MODO);
        pincel.centralizado(font, form.modoRegistro() ? "CADASTRAR" : "ENTRAR", c.x(), c.largura(), c.y() + 33f, Color.WHITE);
        pincel.centralizado(font, form.modoRegistro() ? "Ja tenho conta" : "Criar conta", m.x(), m.largura(), m.y() + 33f,
                Pincel.TEXTO_BOTAO);
        desenharServidor(pequena, cursor);
    }

    /** Campo do servidor: endereco (editavel) e se esta no ar. */
    private void desenharServidor(BitmapFont f, boolean cursor) {
        MapeadorToqueLogin.Area a = area(MapeadorToqueLogin.Alvo.SERVIDOR);
        pincel.texto(f, "Servidor: " + form.servidor() + cursor(Campo.SERVIDOR, cursor), a.x() + 12f, a.y() + 38f,
                Color.LIGHT_GRAY);
        String texto;
        Color cor;
        switch (estado) {
            case ONLINE:
                texto = "online - pode entrar ou criar conta";
                cor = Pincel.VERDE;
                break;
            case OFFLINE:
                texto = "offline - so da para jogar como convidado";
                cor = Pincel.VERMELHO;
                break;
            default:
                texto = "verificando...";
                cor = Color.LIGHT_GRAY;
                break;
        }
        pincel.retangulo(a.x() + 12f, a.y() + 10f, 10f, 10f, cor, 1f);
        pincel.texto(f, texto, a.x() + 30f, a.y() + 20f, cor);
        pincel.texto(f, "alterar", a.x() + a.largura() - pincel.larguraTexto(f, "alterar") - 10f, a.y() + 20f, Color.GRAY);
    }

    private void desenharPersonagens(RecursosVisuais rv) {
        SpriteMarte[] tripulacao = {SpriteMarte.ASTRONAUTA, SpriteMarte.ENGENHEIRO, SpriteMarte.PROFESSOR,
                SpriteMarte.ALIENIGENA, SpriteMarte.OVNI, SpriteMarte.NAVE_INIMIGA};
        for (int i = 0; i < tripulacao.length; i++) {
            float pulo = Math.abs(MathUtils.sin(tempo * 3f + i)) * 6f;
            float x = i < 3 ? 40f + i * 56f : 750f + (i - 3) * 56f;
            batch.draw(rv.sprite(tripulacao[i]), x, 14f + pulo, 44f, 44f);
        }
    }

    private String cursor(Campo campo, boolean piscando) {
        return form.foco() == campo && piscando ? "_" : "";
    }

    /** Campo do formulario correspondente a uma area de toque (null para botoes de acao). */
    private static Campo campoDe(MapeadorToqueLogin.Alvo alvo) {
        switch (alvo) {
            case USUARIO: return Campo.USUARIO;
            case SENHA: return Campo.SENHA;
            case ALTERNAR_MODO: return Campo.MODO;
            case SERVIDOR: return Campo.SERVIDOR;
            default: return null;
        }
    }

    private static MapeadorToqueLogin.Area area(MapeadorToqueLogin.Alvo alvo) {
        for (MapeadorToqueLogin.Area a : MapeadorToqueLogin.areas()) {
            if (a.alvo() == alvo) return a;
        }
        throw new IllegalArgumentException(alvo.name());
    }

}
