package com.marte.server.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenServiceTest {

    private FakeClock clock;
    private JwtTokenService service;

    static String randomSecret() {
        byte[] b = new byte[48];
        new SecureRandom().nextBytes(b);
        return Base64.getEncoder().encodeToString(b);
    }

    @BeforeEach
    void setUp() {
        clock = new FakeClock(Instant.parse("2026-01-01T00:00:00Z"));
        service = new JwtTokenService(randomSecret(), Duration.ofMinutes(10), clock);
    }

    @Test
    void tokenValidoEAceito() {
        String t = service.issue(7, "ana");
        AuthenticatedUser u = service.validate(t).orElseThrow();
        assertEquals(7, u.id());
        assertEquals("ana", u.username());
    }

    @Test
    void tokenExpiradoERecusado() {
        String t = service.issue(7, "ana");
        clock.advance(Duration.ofMinutes(11));
        assertTrue(service.validate(t).isEmpty());
    }

    @Test
    void tokenAdulteradoERecusado() {
        String t = service.issue(7, "ana");
        String adulterado = t.substring(0, t.length() - 2) + (t.endsWith("AA") ? "BB" : "AA");
        assertTrue(service.validate(adulterado).isEmpty());
    }

    @Test
    void tokenAssinadoComOutraChaveERecusado() {
        JwtTokenService outro = new JwtTokenService(randomSecret(), Duration.ofMinutes(10), clock);
        assertTrue(service.validate(outro.issue(7, "ana")).isEmpty());
    }

    @Test
    void lixoNuloOuVazioERecusado() {
        assertTrue(service.validate("lixo").isEmpty());
        assertTrue(service.validate(null).isEmpty());
        assertTrue(service.validate("").isEmpty());
    }

    @Test
    void segredoCurtoOuAusenteFalha() {
        assertThrows(IllegalStateException.class, () -> new JwtTokenService("curto", Duration.ofMinutes(1), clock));
        assertThrows(IllegalStateException.class, () -> new JwtTokenService(null, Duration.ofMinutes(1), clock));
    }

    @Test
    void semSegredoConfiguradoGeraUmAleatorioEFunciona() {
        JwtTokenService semSegredo = new JwtTokenService(new TokenProperties("", 10), clock);
        String token = semSegredo.issue(7L, "ana");
        assertEquals("ana", semSegredo.validate(token).orElseThrow().username());
        assertTrue(service.validate(token).isEmpty(), "outro segredo nao valida");
        // Propriedades deterministicas (comparar dois sorteios poderia, por acaso, falhar).
        for (String ausente : new String[] {null, "", " "}) {
            String gerado = JwtTokenService.segredoOuAleatorio(ausente);
            assertFalse(gerado.isBlank());
            assertTrue(gerado.getBytes(java.nio.charset.StandardCharsets.UTF_8).length >= 32, "forte o bastante");
        }
        assertEquals("configurado", JwtTokenService.segredoOuAleatorio("configurado"));
    }
}
