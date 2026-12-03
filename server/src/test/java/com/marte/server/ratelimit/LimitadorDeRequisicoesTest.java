package com.marte.server.ratelimit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marte.server.security.FakeClock;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class LimitadorDeRequisicoesTest {

    private final FakeClock clock = new FakeClock(Instant.parse("2026-12-01T10:00:00Z"));
    private final LimitadorDeRequisicoes limitador = new LimitadorDeRequisicoes(3, Duration.ofMinutes(1), clock);

    @Test
    void aceitaAteOLimiteERecusaODepois() {
        for (int i = 0; i < 3; i++) assertTrue(limitador.tentar("1.1.1.1").permitida());
        LimitadorDeRequisicoes.Decisao d = limitador.tentar("1.1.1.1");
        assertFalse(d.permitida());
        assertEquals(60, d.tentarEmSegundos());
    }

    @Test
    void cadaIpTemSeuProprioLimite() {
        for (int i = 0; i < 3; i++) limitador.tentar("1.1.1.1");
        assertFalse(limitador.tentar("1.1.1.1").permitida());
        assertTrue(limitador.tentar("2.2.2.2").permitida());
    }

    @Test
    void novaJanelaLiberaDeNovo() {
        for (int i = 0; i < 4; i++) limitador.tentar("1.1.1.1");
        clock.advance(Duration.ofSeconds(45));
        assertEquals(15, limitador.tentar("1.1.1.1").tentarEmSegundos());
        clock.advance(Duration.ofSeconds(15));
        assertTrue(limitador.tentar("1.1.1.1").permitida());
    }

    @Test
    void limiteInvalidoEhRecusado() {
        assertThrows(IllegalArgumentException.class, () -> new LimitadorDeRequisicoes(0, Duration.ofMinutes(1), clock));
    }
}
