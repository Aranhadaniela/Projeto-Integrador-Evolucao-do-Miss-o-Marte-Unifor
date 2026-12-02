package com.marte.input;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AcoesCompostaTest {

    @Test
    void devolvePrimeiraAcaoNaOrdemDasFontes() {
        FonteDeAcoes teclado = () -> 'w';
        FonteDeAcoes toque = () -> 'd';
        assertEquals('w', new AcoesComposta(teclado, toque).proximaAcao());
    }

    @Test
    void usaProximaFonteQuandoAAnteriorNaoTemAcao() {
        FonteDeAcoes vazia = () -> FonteDeAcoes.NENHUMA;
        FonteDeAcoes toque = () -> 'd';
        assertEquals('d', new AcoesComposta(vazia, toque).proximaAcao());
    }

    @Test
    void semAcoesDevolveNenhuma() {
        assertEquals(FonteDeAcoes.NENHUMA, new AcoesComposta(() -> FonteDeAcoes.NENHUMA).proximaAcao());
    }
}
