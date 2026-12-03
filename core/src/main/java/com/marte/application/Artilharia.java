package com.marte.application;

import com.marte.domain.Asteroide;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Projetil;
import com.marte.domain.RitmoDeTiro;
import com.marte.domain.Tabuleiro;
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
 * de cada tiro, recarga, nao atira de perto, poucas bolinhas ao mesmo tempo, invulnerabilidade curta
 * apos um acerto ({@link Escudo}) e asteroides bloqueiam as bolinhas. O ritmo vem do nivel
 * ({@link RitmoDeTiro}). Sem libGDX: o tempo e passado por quem chama.
 */
public class Artilharia implements PerigoEmTempoReal {

    /** Velocidade da bolinha, em casas por segundo. */
    public static final float VELOCIDADE = 3.2f;
    /** Distancia (em casas) entre o centro da bolinha e o da nave para contar acerto. */
    public static final float RAIO_ACERTO = 0.4f;
    /** Quanto tempo antes do disparo a atiradora fica "carregando" (aviso visual). */
    public static final float AVISO = 0.7f;
    public static final float RECARGA_MIN = RitmoDeTiro.NORMAL.recargaMin();
    public static final float RECARGA_MAX = RitmoDeTiro.NORMAL.recargaMax();
    public static final float PRIMEIRO_TIRO_MIN = RitmoDeTiro.NORMAL.primeiroTiroMin();
    public static final float PRIMEIRO_TIRO_MAX = RitmoDeTiro.NORMAL.primeiroTiroMax();
    /** Atiradora nao dispara se estiver a menos casas (Manhattan) que isto da nave. */
    public static final int DISTANCIA_MINIMA = 2;
    public static final int MAX_PROJETEIS = RitmoDeTiro.NORMAL.maxProjeteis();
    /** Maior passo de simulacao, para a bolinha nao "atravessar" a nave em quadros lentos. */
    static final float PASSO_MAXIMO = 0.05f;
    /** Se nao pode atirar quando a recarga acaba, tenta de novo depois deste tempo. */
    static final float NOVA_TENTATIVA = 0.4f;

    private final Missao missao;
    private final Tabuleiro tabuleiro;
    private final RitmoDeTiro ritmo;
    private final Escudo escudo;
    private final Map<Inimigo, Float> recarga = new IdentityHashMap<>();
    private final List<Projetil> projeteis = new ArrayList<>();

    /** Artilharia com ritmo normal e escudo proprio (uso isolado e testes). */
    public Artilharia(Missao missao, int minX, int maxX, int minY, int maxY) {
        this(missao, new Tabuleiro(minX, maxX, minY, maxY), RitmoDeTiro.NORMAL, new Escudo());
    }

    public Artilharia(Missao missao, Tabuleiro tabuleiro, RitmoDeTiro ritmo, Escudo escudo) {
        this.missao = missao;
        this.tabuleiro = tabuleiro;
        this.ritmo = ritmo;
        this.escudo = escudo;
    }

    /**
     * Avanca {@code segundos} sozinha, em passos curtos, cuidando tambem do escudo. Usado quando a
     * artilharia e o unico perigo (testes); dentro da {@link Partida} quem avanca e {@link #passo}.
     */
    public EventosTempoReal avancar(float segundos, Random random) {
        float restante = Math.max(0f, segundos);
        EventosTempoReal eventos = EventosTempoReal.NENHUM;
        while (restante > 0f) {
            float passo = Math.min(PASSO_MAXIMO, restante);
            restante -= passo;
            escudo.passarTempo(passo);
            eventos = eventos.mais(passo(passo, random));
        }
        return eventos;
    }

    @Override
    public EventosTempoReal passo(float segundos, Random random) {
        int disparos = recarregarEDisparar(segundos, random);
        boolean atingiu = moverProjeteis(segundos);
        return disparos == 0 && !atingiu ? EventosTempoReal.NENHUM : new EventosTempoReal(disparos, atingiu, false);
    }

    private int recarregarEDisparar(float passo, Random random) {
        int disparos = 0;
        for (Inimigo i : missao.getInimigos()) {
            if (!i.getTipo().atira()) continue;
            float t = recarga.computeIfAbsent(i,
                    k -> sortear(random, ritmo.primeiroTiroMin(), ritmo.primeiroTiroMax())) - passo;
            if (t <= 0f) {
                if (podeAtirar(i)) {
                    disparar(i);
                    disparos++;
                    t = sortear(random, ritmo.recargaMin(), ritmo.recargaMax());
                } else {
                    t = NOVA_TENTATIVA;
                }
            }
            recarga.put(i, t);
        }
        return disparos;
    }

    private boolean moverProjeteis(float passo) {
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
                atingiu |= escudo.atingir(nave);
            }
        }
        return atingiu;
    }

    private boolean podeAtirar(Inimigo i) {
        Nave n = missao.getNave();
        int distancia = Math.abs(n.getX() - i.getX()) + Math.abs(n.getY() - i.getY());
        return projeteis.size() < ritmo.maxProjeteis() && distancia >= DISTANCIA_MINIMA;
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
        return p.getX() < tabuleiro.minX() - 0.5f || p.getX() > tabuleiro.maxX() + 0.5f
                || p.getY() < tabuleiro.minY() - 0.5f || p.getY() > tabuleiro.maxY() + 0.5f;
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
        return escudo.ativo();
    }

    public List<Projetil> projeteis() {
        return Collections.unmodifiableList(projeteis);
    }

    /** Coloca um projetil diretamente (usado nos testes para cenarios deterministicos). */
    void adicionar(Projetil p) {
        projeteis.add(p);
    }
}
