package com.marte.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MensagensPartidaTest {

    @Test
    void descreveCadaResultadoDeEnvio() {
        var enviado = new PublicadorDePartida.Resultado(true, PublicadorDePartida.Envio.ENVIADO, null);
        var falhou = new PublicadorDePartida.Resultado(true, PublicadorDePartida.Envio.FALHOU, "servidor indisponivel");
        var convidado = new PublicadorDePartida.Resultado(true, PublicadorDePartida.Envio.NAO_LOGADO, null);

        assertEquals("Resultado enviado ao ranking global.", MensagensPartida.envio(enviado));
        assertEquals("Salvo localmente. Servidor: servidor indisponivel", MensagensPartida.envio(falhou));
        assertEquals("Resultado salvo no ranking local (convidado).", MensagensPartida.envio(convidado));
    }

    @Test
    void colisaoInformaVidas() {
        assertEquals("Colisao! Vidas restantes: 2", MensagensPartida.colisao(2));
    }
}
