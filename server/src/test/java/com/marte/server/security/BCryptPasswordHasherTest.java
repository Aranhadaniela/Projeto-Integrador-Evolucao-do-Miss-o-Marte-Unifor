package com.marte.server.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BCryptPasswordHasherTest {
    private final PasswordHasher hasher = new BCryptPasswordHasher();

    @Test
    void hashNaoEIgualASenhaEVerificacaoFunciona() {
        String raw = "senha-de-teste-1";
        String hash = hasher.hash(raw);
        assertNotEquals(raw, hash);
        assertFalse(hash.contains(raw));
        assertTrue(hasher.matches(raw, hash));
        assertFalse(hasher.matches("outra-coisa", hash));
    }

    @Test
    void mesmaSenhaGeraHashesDiferentesPorCausaDoSal() {
        assertNotEquals(hasher.hash("abc12345"), hasher.hash("abc12345"));
    }
}
