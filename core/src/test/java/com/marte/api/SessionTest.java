package com.marte.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class SessionTest {

    @Test
    void expirarEncerraEAvisaUmaVez() {
        Session s = new Session();
        AtomicInteger avisos = new AtomicInteger();
        s.aoExpirar(avisos::incrementAndGet);
        s.start("t", "ana");

        s.expirar();
        s.expirar();

        assertFalse(s.isLoggedIn());
        assertEquals(1, avisos.get());
    }

    @Test
    void semSessaoOuDepoisDeRemoverNaoAvisa() {
        Session s = new Session();
        AtomicInteger avisos = new AtomicInteger();
        Runnable ouvinte = avisos::incrementAndGet;
        s.aoExpirar(ouvinte);
        s.expirar(); // convidado: nada a encerrar

        s.removerOuvinte(ouvinte);
        s.start("t", "ana");
        s.expirar();

        assertEquals(0, avisos.get());
    }
}
