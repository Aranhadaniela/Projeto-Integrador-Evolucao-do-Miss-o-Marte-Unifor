package com.marte.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marte.domain.Astronauta;
import com.marte.domain.Engenheiro;
import com.marte.domain.Passageiro;
import com.marte.domain.Professor;
import com.marte.domain.TipoInimigo;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SpritesDoJogoTest {

    @Test
    void cadaTipoDePassageiroTemSeuPersonagem() {
        assertEquals(SpriteMarte.ASTRONAUTA, SpritesDoJogo.passageiro(new Astronauta("a", 0, 0)));
        assertEquals(SpriteMarte.ENGENHEIRO, SpritesDoJogo.passageiro(new Engenheiro("e", 0, 0)));
        assertEquals(SpriteMarte.PROFESSOR, SpritesDoJogo.passageiro(new Professor("p", 0, 0)));
        assertEquals(SpriteMarte.ASTRONAUTA, SpritesDoJogo.passageiro(new Passageiro("x", "Turista", 0, 0)));
    }

    @Test
    void inimigosDiferentesTemSpritesENomesDiferentes() {
        Set<SpriteMarte> sprites = new HashSet<>();
        Set<String> nomes = new HashSet<>();
        for (TipoInimigo t : TipoInimigo.values()) {
            sprites.add(SpritesDoJogo.inimigo(t));
            nomes.add(SpritesDoJogo.nomeInimigo(t));
        }
        assertEquals(TipoInimigo.values().length, sprites.size());
        assertEquals(TipoInimigo.values().length, nomes.size());
    }

    @Test
    void naveApontaParaADirecaoDoMovimento() {
        assertEquals(0f, SpritesDoJogo.rotacaoNave('w'));
        assertEquals(90f, SpritesDoJogo.rotacaoNave('a'));
        assertEquals(180f, SpritesDoJogo.rotacaoNave('S'));
        assertEquals(270f, SpritesDoJogo.rotacaoNave('d'));
    }

    @Test
    void naveInimigaMiraNoAlvo() {
        assertEquals(0f, SpritesDoJogo.rotacaoMirando(0f, -1f), 1e-4, "alvo abaixo: sprite como desenhado");
        assertEquals(180f, SpritesDoJogo.rotacaoMirando(0f, 1f), 1e-4, "alvo acima");
        assertEquals(90f, SpritesDoJogo.rotacaoMirando(1f, 0f), 1e-4, "alvo a direita");
    }

    @Test
    void variacaoDeTerrenoFicaNoIntervaloEVaria() {
        Set<Integer> vistas = new HashSet<>();
        for (int x = -5; x <= 5; x++) {
            for (int y = -5; y <= 5; y++) {
                int v = SpritesDoJogo.variacaoTerreno(x, y, 4);
                assertTrue(v >= 0 && v < 4);
                assertEquals(v, SpritesDoJogo.variacaoTerreno(x, y, 4), "estavel");
                vistas.add(v);
            }
        }
        assertNotEquals(1, vistas.size());
    }
}
