package com.marte.application;

import static org.junit.jupiter.api.Assertions.*;

import com.marte.api.Session;
import com.marte.application.PublicadorDePartidaTest.ApiFalsa;
import com.marte.api.MatchRecord;
import com.marte.domain.Nave;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EnvioDaPartidaTest {

    @TempDir Path dir;

    private Partida encerrada() {
        Partida p = new Partida(new Missao(new Nave("A-1", 5)), 30, -5, 5, -5, 5);
        p.executarComando('q', new java.util.Random(1));
        return p;
    }

    @Test
    void convidadoPublicaUmaVezESinalizaConclusao() throws Exception {
        EnvioDaPartida envio = new EnvioDaPartida(
                new PublicadorDePartida(new Ranking(dir.resolve("r.json")), new ApiFalsa(), new Session()),
                new Session(), Runnable::run);
        AtomicInteger conclusoes = new AtomicInteger();
        Partida partida = encerrada();

        envio.publicarSeTerminou(partida, conclusoes::incrementAndGet);
        envio.publicarSeTerminou(partida, conclusoes::incrementAndGet);

        assertEquals(1, conclusoes.get());
        assertEquals("Resultado salvo no ranking local (convidado).", envio.status());
    }

    @Test
    void respostaDePartidaAnteriorEDescartadaAposReiniciar() throws Exception {
        Session s = new Session();
        s.start("t", "ana");
        ApiFalsa api = new ApiFalsa();
        api.resposta = new CompletableFuture<>();
        EnvioDaPartida envio = new EnvioDaPartida(
                new PublicadorDePartida(new Ranking(dir.resolve("r.json")), api, s), s, Runnable::run);

        envio.publicarSeTerminou(encerrada(), () -> fail("nao deve concluir"));
        assertEquals("Enviando resultado ao servidor...", envio.status());
        envio.reiniciar();
        api.resposta.complete(new MatchRecord(1, 0, 0, "x"));

        assertEquals("", envio.status());
    }

    @Test
    void partidaEmAndamentoNaoPublica() throws Exception {
        EnvioDaPartida envio = new EnvioDaPartida(
                new PublicadorDePartida(new Ranking(dir.resolve("r.json")), new ApiFalsa(), new Session()),
                new Session(), Runnable::run);

        envio.publicarSeTerminou(new Partida(new Missao(new Nave("A-1", 5)), 30, -5, 5, -5, 5), () -> fail());

        assertEquals("", envio.status());
    }
}
