
package com.marte.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class RankingTest {

    @TempDir
    Path pastaTemporaria;

    @Test
    void deveSalvarECarregarPontuacao() throws Exception {
        Path arquivo = pastaTemporaria.resolve("ranking.json");

        Ranking ranking = new Ranking(arquivo);
        ranking.adicionar("Jonathas", 100);

        Ranking rankingCarregado = new Ranking(arquivo);

        assertEquals(1, rankingCarregado.getResultados().size());
        assertEquals("Jonathas",
                rankingCarregado.getResultados().get(0).piloto());
        assertEquals(100,
                rankingCarregado.getResultados().get(0).pontuacao());
    }

    @Test
    void deveManterApenasCincoMelhoresPontuacoes() throws Exception {
        Path arquivo = pastaTemporaria.resolve("ranking.json");
        Ranking ranking = new Ranking(arquivo);

        ranking.adicionar("Piloto 1", 10);
        ranking.adicionar("Piloto 2", 50);
        ranking.adicionar("Piloto 3", 30);
        ranking.adicionar("Piloto 4", 80);
        ranking.adicionar("Piloto 5", 20);
        ranking.adicionar("Piloto 6", 100);

        assertEquals(5, ranking.getResultados().size());
        assertEquals(100, ranking.getResultados().get(0).pontuacao());
        assertEquals(80, ranking.getResultados().get(1).pontuacao());
    }

    @Test
    void devePreservarBarraInvertidaLiteralAoRecarregar() throws Exception {
        Path arquivo = pastaTemporaria.resolve("ranking.json");

        Ranking ranking = new Ranking(arquivo);
        ranking.adicionar("C:\\nova\\missao", 75);

        Ranking rankingCarregado = new Ranking(arquivo);

        assertEquals("C:\\nova\\missao",
                rankingCarregado.getResultados().get(0).piloto());
    }

    @Test
    void deveLimparRanking() throws Exception {
        Path arquivo = pastaTemporaria.resolve("ranking.json");
        Ranking ranking = new Ranking(arquivo);

        ranking.adicionar("Jonathas", 100);
        ranking.limpar();

        assertTrue(ranking.getResultados().isEmpty());

        Ranking rankingCarregado = new Ranking(arquivo);
        assertTrue(rankingCarregado.getResultados().isEmpty());
    }
}
