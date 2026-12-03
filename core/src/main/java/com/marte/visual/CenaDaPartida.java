package com.marte.visual;

import com.marte.application.Missao;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Estado so de apresentacao de uma partida: posicoes animadas da nave e dos inimigos, direcao da nave,
 * relogio das animacoes e efeitos. O dominio continua discreto; a cena apenas "persegue" o estado dele.
 * Classe pura (sem libGDX), compartilhada pelos renderizadores e testavel sem janela.
 */
public class CenaDaPartida {

    /** Velocidade da animacao de movimento, em casas por segundo. */
    public static final float VELOCIDADE_ANIMACAO = 9f;

    private final EfeitosVisuais efeitos = new EfeitosVisuais();
    private final PosicaoSuave nave = new PosicaoSuave(0, 0, VELOCIDADE_ANIMACAO);
    private final Map<Inimigo, PosicaoSuave> inimigos = new IdentityHashMap<>();
    private float rotacaoNave;
    private float tempo;

    /** Nova partida: tudo comeca parado onde o dominio esta. */
    public void reiniciar(Missao missao) {
        efeitos.limpar();
        Nave n = missao.getNave();
        nave.teleportar(n.getX(), n.getY());
        rotacaoNave = 0f;
        inimigos.clear();
        for (Inimigo i : missao.getInimigos()) {
            inimigos.put(i, new PosicaoSuave(i.getX(), i.getY(), VELOCIDADE_ANIMACAO));
        }
    }

    public void atualizar(float delta, Missao missao) {
        tempo += delta;
        efeitos.atualizar(delta);
        Nave n = missao.getNave();
        nave.irPara(n.getX(), n.getY());
        nave.atualizar(delta);
        for (Inimigo i : missao.getInimigos()) {
            PosicaoSuave p = inimigos.computeIfAbsent(i, k -> new PosicaoSuave(k.getX(), k.getY(), VELOCIDADE_ANIMACAO));
            p.irPara(i.getX(), i.getY());
            p.atualizar(delta);
        }
    }

    /** A nave aponta para a direcao do ultimo movimento ('w','a','s','d'). */
    public void apontarNave(char direcao) {
        rotacaoNave = SpritesDoJogo.rotacaoNave(direcao);
    }

    public PosicaoSuave nave() { return nave; }
    public PosicaoSuave inimigo(Inimigo i) { return inimigos.get(i); }
    public float rotacaoNave() { return rotacaoNave; }
    public float tempo() { return tempo; }
    public EfeitosVisuais efeitos() { return efeitos; }
}
