package com.marte.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marte.input.FormularioLogin.Campo;
import org.junit.jupiter.api.Test;

class FormularioLoginTest {

    @Test
    void digitaNoCampoEmFocoEApaga() {
        FormularioLogin f = new FormularioLogin("http://localhost:8080");
        for (char c : "ana".toCharArray()) f.digitar(c);
        f.proximoFoco();
        for (char c : "segredo1".toCharArray()) f.digitar(c);
        f.digitar('\b');
        assertEquals("ana", f.usuario());
        assertEquals("*******", f.senhaMascarada());
        assertEquals("segredo", f.credenciais().senha());
        assertTrue(f.credenciais().completa());
    }

    @Test
    void focoCircula() {
        FormularioLogin f = new FormularioLogin("");
        assertEquals(Campo.USUARIO, f.foco());
        f.focoAnterior();
        assertEquals(Campo.SERVIDOR, f.foco());
        f.proximoFoco();
        f.proximoFoco();
        assertEquals(Campo.SENHA, f.foco());
    }

    @Test
    void limitesECaracteresInvalidos() {
        FormularioLogin f = new FormularioLogin("");
        for (int i = 0; i < 30; i++) f.digitar('a');
        assertEquals(FormularioLogin.MAX_USUARIO, f.usuario().length());
        assertFalse(f.digitar('ç'), "so ASCII");
        f.preencher(Campo.SERVIDOR, " 10.0.0.2:8080\n");
        assertEquals(" 10.0.0.2:8080", f.servidor(), "quebra de linha do teclado virtual e descartada");
    }

    @Test
    void espacoNoModoAlternaENaoDigita() {
        FormularioLogin f = new FormularioLogin("");
        f.focar(Campo.MODO);
        assertTrue(f.digitar(' '));
        assertTrue(f.modoRegistro());
        assertEquals("", f.usuario());
    }

    @Test
    void senhaNaoEhDevolvidaParaOTecladoVirtualEPodeSerLimpa() {
        FormularioLogin f = new FormularioLogin("http://x");
        f.preencher(Campo.SENHA, "segredo1");
        assertEquals("", f.textoPara(Campo.SENHA));
        assertEquals("http://x", f.textoPara(Campo.SERVIDOR));
        f.limparSenha();
        assertFalse(f.credenciais().completa());
    }
}
