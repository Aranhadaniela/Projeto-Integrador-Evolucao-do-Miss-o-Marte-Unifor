package com.marte.application;

import com.marte.domain.Asteroide;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Projetil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Disparos das naves atiradoras, em tempo real. Cada atiradora recarrega, avisa que vai atirar e
 * dispara uma bolinha na direcao em que a nave do jogador esta naquele instante; a bolinha segue reta,
 * entao quem se move desvia e quem fica parado e atingido. Cada acerto tira meio coracao.
 *
 * <p>Regras para sempre haver chance de vencer: primeiro tiro so depois de alguns segundos, aviso antes
 * de cada tiro, recarga longa, nao atira de perto, poucas bolinhas ao mesmo tempo, invulnerabilidade
 * curta apos um acerto e asteroides bloqueiam as bolinhas. Sem libGDX: o tempo e passado por quem chama.
 */
public class Artilharia {

    /** Velocidade da bolinha, em casas por segundo. */
    public static final float VELOCIDADE = 3.2f;
    /** Distancia (em casas) entre o centro da bolinha e o da nave para contar acerto. */
    public static final float RAIO_ACERTO = 0.4f;
    /** Quanto tempo antes do disparo a atiradora fica "carregando" (aviso visual). */
    public static final float AVISO = 0.7f;
    public static final float RECARGA_MIN = 3.0f;
    public static final float RECARGA_MAX = 4.5f;
    public static final float PRIMEIRO_TIRO_MIN = 2.5f;
    public static final float PRIMEIRO_TIRO_MAX = 4.5f;
    /** Depois de um acerto, a nave fica este tempo sem levar outro. */
    public static final float INVULNERAVEL = 1.2f;
    /** Atiradora nao dispara se estiver a menos casas (Manhattan) que isto da nave. */
    public static final int DISTANCIA_MINIMA = 2;
    public static final int MAX_PROJETEIS = 3;
    /** Maior passo de simulacao, para a bolinha nao "atravessar" a nave em quadros lentos. */
    static final float PASSO_MAXIMO = 0.05f;
    /** Se nao pode atirar quando a recarga acaba, tenta de novo depois deste tempo. */
    static final float NOVA_TENTATIVA = 0.4f;

    /** O que aconteceu em um avanco de tempo (para a tela tocar sons e mostrar efeitos). */
    public record Eventos(int disparos, boolean atingiu) {
        public static final Eventos NENHUM = new Eventos(0, false);
    }

    private final Missao missao;
    private final int minX;
    private final int maxX;
    private final int minY;
    private final int maxY;
    private final Map<Inimigo, Float> recarga = new IdentityHashMap<>();
    private final List<Projetil> projeteis = new ArrayList<>();
    private float invulneravel;

    public Artilharia(Missao missao, int minX, int maxX, int minY, int maxY) {
        this.missao = missao;
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
    }

    /** Avanca {@code segundos} de jogo: recargas, disparos, movimento e acertos. */
    public Eventos avancar(float segundos, Random random) {
        float restante = Math.max(0f, segundos);
        int disparos = 0;
        boolean atingiu = false;
        while (restante > 0f) {
            float passo = Math.min(PASSO_MAXIMO, restante);
            restante -= passo;
            disparos += recarregarEDisparar(passo, random);
            atingiu |= moverProjeteis(passo);
        }
        return new Eventos(disparos, atingiu);
    }

    private int recarregarEDisparar(float passo, Random random) {
        int disparos = 0;
        for (Inimigo i : missao.getInimigos()) {
            if (!i.getTipo().atira()) continue;
            float t = recarga.computeIfAbsent(i, k -> sortear(random, PRIMEIRO_TIRO_MIN, PRIMEIRO_TIRO_MAX)) - passo;
            if (t <= 0f) {
                if (podeAtirar(i)) {
                    disparar(i);
                    disparos++;
                    t = sortear(random, RECARGA_MIN, RECARGA_MAX);
                } else {
                    t = NOVA_TENTATIVA;
                }
            }
            recarga.put(i, t);
        }
        return disparos;
    }

    private boolean moverProjeteis(float passo) {
        invulneravel = Math.max(0f, invulneravel - passo);
        Nave nave = missao.getNave();
        boolean atingiu = false;
        Iterator<Projetil> it = projeteis.iterator();
        while (it.hasNext()) {
            Projetil p = it.next();
            p.avancar(passo);
            if (foraDoTabuleiro(p) || asteroideEm(p.casaX(), p.casaY())) {
                it.remove();
            } else if (p.atinge(nave.getX(), nave.getY(), RAIO_ACERTO)) {
                it.remove();
                if (invulneravel <= 0f) {
                    nave.perderMeiaVida();
                    invulneravel = INVULNERAVEL;
                    atingiu = true;
                }
            }
        }
        return atingiu;
    }

    private boolean podeAtirar(Inimigo i) {
        Nave n = missao.getNave();
        int distancia = Math.abs(n.getX() - i.getX()) + Math.abs(n.getY() - i.getY());
        return projeteis.size() < MAX_PROJETEIS && distancia >= DISTANCIA_MINIMA;
    }

    private void disparar(Inimigo i) {
        Nave n = missao.getNave();
        float dx = n.getX() - i.getX();
        float dy = n.getY() - i.getY();
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        float vx = dx / len * VELOCIDADE;
        float vy = dy / len * VELOCIDADE;
        projeteis.add(new Projetil(i.getX(), i.getY(), vx, vy));
    }

    private boolean foraDoTabuleiro(Projetil p) {
        return p.getX() < minX - 0.5f || p.getX() > maxX + 0.5f
                || p.getY() < minY - 0.5f || p.getY() > maxY + 0.5f;
    }

    private boolean asteroideEm(int x, int y) {
        for (Asteroide a : missao.getAsteroides()) {
            if (a.getX() == x && a.getY() == y) return true;
        }
        return false;
    }

    private static float sortear(Random r, float min, float max) {
        return min + r.nextFloat() * (max - min);
    }

    /** Verdadeiro durante o aviso que antecede o disparo desta atiradora. */
    public boolean prestesAAtirar(Inimigo i) {
        Float t = recarga.get(i);
        return t != null && i.getTipo().atira() && t <= AVISO && podeAtirar(i);
    }

    public boolean naveInvulneravel() {
        return invulneravel > 0f;
    }

    public List<Projetil> projeteis() {
        return Collections.unmodifiableList(projeteis);
    }

    /** Coloca um projetil diretamente (usado nos testes para cenarios deterministicos). */
    void adicionar(Projetil p) {
        projeteis.add(p);
    }
}
