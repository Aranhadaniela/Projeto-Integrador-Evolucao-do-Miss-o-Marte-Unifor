package com.marte.application;

import com.marte.domain.RitmoDeTiro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marte.domain.Asteroide;
import com.marte.domain.Dificuldade;
import com.marte.domain.Inimigo;
import com.marte.domain.Nave;
import com.marte.domain.Projetil;
import com.marte.domain.TipoInimigo;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Disparos em tempo real do modo Dificil, com tempo simulado (sem janela). */
class ArtilhariaTest {

    private static Missao missaoComAtirador(int x, int y) {
        Missao m = new Missao(new Nave("A-1", 5));
        m.addInimigo(TipoInimigo.ATIRADOR.criar(x, y, -5, 5));
        return m;
    }

    private static Artilharia artilharia(Missao m) {
        return new Artilharia(m, -5, 5, -5, 5);
    }

    /** Avanca ate o primeiro disparo e devolve quanto tempo levou. */
    private static float ateDisparar(Artilharia a, Random r) {
        float t = 0f;
        while (a.projeteis().isEmpty()) {
            a.avancar(0.05f, r);
            t += 0.05f;
            if (t > 10f) throw new AssertionError("nao disparou");
        }
        return t;
    }

    @Test
    void semAtiradoresNaoHaDisparos() {
        Missao m = new Missao(new Nave("A-1", 5));
        m.addInimigo(TipoInimigo.PERSEGUIDOR.criar(0, -4, -5, 5));
        Artilharia a = artilharia(m);
        assertEquals(0, a.avancar(30f, new Random(1)).disparos());
        assertTrue(a.projeteis().isEmpty());
    }

    @Test
    void primeiroDisparoDemoraAlgunsSegundos() {
        Artilharia a = artilharia(missaoComAtirador(0, -4));
        float t = ateDisparar(a, new Random(7));
        assertTrue(t >= RitmoDeTiro.NORMAL.primeiroTiroMin() - 0.06f, "cedo demais: " + t);
        assertTrue(t <= RitmoDeTiro.NORMAL.primeiroTiroMax() + 0.06f, "tarde demais: " + t);
    }

    @Test
    void avisaAntesDeAtirar() {
        Missao m = missaoComAtirador(0, -4);
        Inimigo atirador = m.getInimigos().get(0);
        Artilharia a = artilharia(m);
        Random r = new Random(7);
        boolean avisou = false;
        while (a.projeteis().isEmpty()) {
            avisou |= a.prestesAAtirar(atirador);
            a.avancar(0.05f, r);
        }
        assertTrue(avisou);
    }

    @Test
    void naveParadaEAtingidaEPerdeMeioCoracao() {
        Missao m = missaoComAtirador(0, -4);
        Artilharia a = artilharia(m);
        Random r = new Random(7);
        ateDisparar(a, r);
        EventosTempoReal e = a.avancar(2f, r);
        assertTrue(e.atingiu());
        assertEquals(5, m.getNave().getMeiasVidas());
        assertEquals(3, m.getNave().getVidas(), "meio coracao perdido ainda mostra 3 coracoes arredondados");
        assertTrue(a.naveInvulneravel());
    }

    @Test
    void moverParaOLadoDesviaDoDisparo() {
        Missao m = missaoComAtirador(0, -4);
        Artilharia a = artilharia(m);
        Random r = new Random(7);
        ateDisparar(a, r);
        m.getNave().moverComLimites('d', -5, 5, -5, 5); // sai da linha de tiro
        a.avancar(RitmoDeTiro.NORMAL.recargaMin() - 0.5f, r);  // tempo da bolinha atravessar, sem novo tiro
        assertEquals(6, m.getNave().getMeiasVidas());
    }

    @Test
    void asteroideBloqueiaODisparo() {
        Missao m = missaoComAtirador(0, -4);
        m.addAsteroide(new Asteroide(0, -2));
        Artilharia a = artilharia(m);
        a.avancar(20f, new Random(7));
        assertEquals(6, m.getNave().getMeiasVidas());
    }

    @Test
    void invulnerabilidadeEvitaDoisAcertosSeguidos() {
        Missao m = new Missao(new Nave("A-1", 5));
        Artilharia a = artilharia(m);
        a.adicionar(new Projetil(0f, -0.5f, 0f, 1f));
        a.adicionar(new Projetil(0f, -0.9f, 0f, 1f));
        a.avancar(1f, new Random(1));
        assertEquals(5, m.getNave().getMeiasVidas());
    }

    @Test
    void naoAtiraDePerto() {
        Missao m = missaoComAtirador(0, -1);
        Artilharia a = artilharia(m);
        assertEquals(0, a.avancar(10f, new Random(7)).disparos());
    }

    @Test
    void bolinhaSaiDoTabuleiroESome() {
        Missao m = new Missao(new Nave("A-1", 5));
        Artilharia a = artilharia(m);
        a.adicionar(new Projetil(3f, 3f, 3f, 0f));
        a.avancar(2f, new Random(1));
        assertTrue(a.projeteis().isEmpty());
    }

    @Test
    void nuncaMaisQueOLimiteDeBolinhas() {
        Missao m = new Missao(new Nave("A-1", 5));
        for (int i = -5; i <= 5; i += 2) m.addInimigo(TipoInimigo.ATIRADOR.criar(i, 5, -5, 5));
        Artilharia a = artilharia(m);
        Random r = new Random(3);
        for (int i = 0; i < 400; i++) {
            a.avancar(0.05f, r);
            assertTrue(a.projeteis().size() <= RitmoDeTiro.NORMAL.maxProjeteis());
        }
    }

    @Test
    void ficarParadoAteOFimLevaADerrota() {
        Missao m = missaoComAtirador(0, -4);
        Partida p = new Partida(m, 50, -5, 5, -5, 5);
        Random r = new Random(7);
        for (int i = 0; i < 2000 && !p.isEncerrada(); i++) p.avancarTempo(0.05f, r);
        assertTrue(p.isEncerrada());
        assertFalse(p.isVitoria());
        assertEquals(0, p.getMeiasVidas());
        assertSame(EventosTempoReal.NENHUM, p.avancarTempo(1f, r), "depois do fim o tempo para");
    }

    @Test
    void navesAtiradorasSoNoDificilENoMuitoDificil() {
        for (Dificuldade d : Dificuldade.values()) {
            int atiradores = 0;
            for (int i = 0; i < d.inimigos(); i++) if (d.tipoInimigo(i).atira()) atiradores++;
            int esperado = d == Dificuldade.DIFICIL ? 3 : (d == Dificuldade.MUITO_DIFICIL ? 4 : 0);
            assertEquals(esperado, atiradores, d.name());
        }
    }

    @Test
    void ritmoRapidoAtiraMaisVezesQueONormal() {
        assertEquals(disparosEm60s(com.marte.domain.RitmoDeTiro.NORMAL) < disparosEm60s(com.marte.domain.RitmoDeTiro.RAPIDO),
                true);
    }

    private static int disparosEm60s(com.marte.domain.RitmoDeTiro ritmo) {
        Missao m = missaoComAtirador(0, -6);
        Artilharia a = new Artilharia(m, com.marte.domain.Tabuleiro.quadrado(7), ritmo, new Escudo());
        Random r = new Random(11);
        int total = 0;
        for (int i = 0; i < 1200; i++) total += a.avancar(0.05f, r).disparos();
        return total;
    }

    @Test
    void colisaoTiraUmCoracaoEDisparoMeio() {
        Nave n = new Nave("A-1", 5);
        n.perderMeiaVida();
        assertEquals(5, n.getMeiasVidas());
        n.perderVida();
        assertEquals(3, n.getMeiasVidas());
        assertEquals(2, n.getVidas());
        n.perderVida();
        n.perderVida();
        assertEquals(0, n.getMeiasVidas());
        assertEquals(0, n.getVidas());
    }

    @Test
    void mensagemMostraMeioCoracao() {
        assertEquals("Atingido por um disparo! Vida: 2,5 coracoes", MensagensPartida.atingido(5));
        assertEquals("Atingido por um disparo! Vida: 2 coracoes", MensagensPartida.atingido(4));
    }
}
