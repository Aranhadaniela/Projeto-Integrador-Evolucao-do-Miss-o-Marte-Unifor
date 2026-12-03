package com.marte.visual;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Efeitos passageiros da tela (texto flutuante de pontos, explosao de colisao, tremor da camera).
 * Guarda apenas tempo e posicao (em casas do tabuleiro); quem desenha e a tela. Sem libGDX.
 */
public class EfeitosVisuais {

    public enum Tipo { TEXTO, EXPLOSAO, BRILHO }

    /** Um efeito ativo. {@link #progresso()} vai de 0 (inicio) a 1 (fim). */
    public static final class Efeito {
        private final Tipo tipo;
        private final float x;
        private final float y;
        private final String texto;
        private final float duracao;
        private float idade;

        Efeito(Tipo tipo, float x, float y, String texto, float duracao) {
            this.tipo = tipo;
            this.x = x;
            this.y = y;
            this.texto = texto;
            this.duracao = duracao;
        }

        public Tipo tipo() { return tipo; }
        public float x() { return x; }
        public float y() { return y; }
        public String texto() { return texto; }
        public float progresso() { return Math.min(1f, idade / duracao); }
    }

    static final float DURACAO_TEXTO = 1.1f;
    static final float DURACAO_EXPLOSAO = 0.6f;
    static final float DURACAO_BRILHO = 0.8f;
    static final float DURACAO_TREMOR = 0.35f;

    private final List<Efeito> ativos = new ArrayList<>();
    private float tremor;

    public void texto(float x, float y, String texto) {
        ativos.add(new Efeito(Tipo.TEXTO, x, y, texto, DURACAO_TEXTO));
    }

    /** Explosao na casa e tremor de camera. */
    public void explosao(float x, float y) {
        ativos.add(new Efeito(Tipo.EXPLOSAO, x, y, "", DURACAO_EXPLOSAO));
        tremor = DURACAO_TREMOR;
    }

    public void brilho(float x, float y) {
        ativos.add(new Efeito(Tipo.BRILHO, x, y, "", DURACAO_BRILHO));
    }

    public void atualizar(float delta) {
        float d = Math.max(0f, delta);
        tremor = Math.max(0f, tremor - d);
        Iterator<Efeito> it = ativos.iterator();
        while (it.hasNext()) {
            Efeito e = it.next();
            e.idade += d;
            if (e.idade >= e.duracao) it.remove();
        }
    }

    /** Intensidade do tremor de camera, de 0 (parada) a 1 (impacto agora). */
    public float intensidadeTremor() {
        return tremor / DURACAO_TREMOR;
    }

    public List<Efeito> ativos() {
        return Collections.unmodifiableList(ativos);
    }

    public void limpar() {
        ativos.clear();
        tremor = 0f;
    }
}
