
package com.marte.application;

import com.marte.domain.Astronauta;
import com.marte.domain.Nave;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class PartidaTest {

    @Test
    void deveMovimentarNaveEDiminuirPontuacao() {
        Nave nave = new Nave("A-1", 4);
        Missao missao = new Missao(nave);
        missao.addPassageiro(new Astronauta("Maria", 2, 2));

        Partida partida = new Partida(missao, 30, -5, 5, -5, 5);

        Partida.ResultadoComando resultado =
                partida.executarComando('w', new Random(1));

        assertEquals(Partida.ResultadoComando.MOVIMENTOU, resultado);
        assertEquals(-1, nave.getY());
        assertEquals(29, partida.getPontuacao());
        assertEquals(1, partida.getMovimentos());
    }

    @Test
    void deveResgatarPassageiroEAdicionarPontuacao() {
        Nave nave = new Nave("A-1", 4);
        Missao missao = new Missao(nave);
        missao.addPassageiro(new Astronauta("Maria", 0, 0));

        Partida partida = new Partida(missao, 30, -5, 5, -5, 5);

        Partida.ResultadoComando resultado =
                partida.executarComando('c', new Random(1));

        assertEquals(
                Partida.ResultadoComando.PASSAGEIRO_RESGATADO,
                resultado
        );
        assertEquals(50, partida.getPontuacao());
        assertEquals(1, nave.getPassageiros().size());
        assertTrue(partida.isVitoria());
        assertTrue(partida.isEncerrada());
    }

    @Test
    void deveInformarQuandoNaoExistePassageiroNaPosicao() {
        Nave nave = new Nave("A-1", 4);
        Missao missao = new Missao(nave);
        missao.addPassageiro(new Astronauta("Maria", 2, 2));

        Partida partida = new Partida(missao, 30, -5, 5, -5, 5);

        Partida.ResultadoComando resultado =
                partida.executarComando('c', new Random(1));

        assertEquals(
                Partida.ResultadoComando.NENHUM_PASSAGEIRO,
                resultado
        );
        assertEquals(30, partida.getPontuacao());
    }

    @Test
    void deveEncerrarPartidaQuandoPilotoAbortar() {
        Nave nave = new Nave("A-1", 4);
        Missao missao = new Missao(nave);
        missao.addPassageiro(new Astronauta("Maria", 2, 2));

        Partida partida = new Partida(missao, 30, -5, 5, -5, 5);

        Partida.ResultadoComando resultado =
                partida.executarComando('q', new Random(1));

        assertEquals(Partida.ResultadoComando.ABORTOU, resultado);
        assertTrue(partida.isEncerrada());

        assertEquals(
                Partida.ResultadoComando.PARTIDA_ENCERRADA,
                partida.executarComando('w', new Random(1))
        );
    }

    @Test
    void naoDeveMoverNaveComComandoInvalido() {
        Nave nave = new Nave("A-1", 4);
        Missao missao = new Missao(nave);
        missao.addPassageiro(new Astronauta("Maria", 2, 2));

        Partida partida = new Partida(missao, 30, -5, 5, -5, 5);

        Partida.ResultadoComando resultado =
                partida.executarComando('x', new Random(1));

        assertEquals(
                Partida.ResultadoComando.COMANDO_INVALIDO,
                resultado
        );
        assertEquals(0, nave.getX());
        assertEquals(0, nave.getY());
        assertEquals(30, partida.getPontuacao());
        assertEquals(0, partida.getMovimentos());
    }

    @Test
    void duracaoUsaORelogioInjetado() {
        long[] agora = {0L};
        Partida partida = new Partida(new Missao(new com.marte.domain.Nave("A-1", 5)), 30, -5, 5, -5, 5, () -> agora[0]);

        agora[0] = 7_000_000_000L;

        assertEquals(7, partida.getDuracaoSegundos());
    }
}
