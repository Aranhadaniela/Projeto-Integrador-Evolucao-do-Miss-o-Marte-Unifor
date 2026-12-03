package com.marte.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigServidorTest {

    @Test
    void padraoPersonalizado() {
        assertEquals("http://10.0.2.2:8080",
                ConfigServidor.resolverUrl(Map.of(), null, "http://10.0.2.2:8080"));
    }

    @TempDir
    Path dir;

    @Test
    void padraoQuandoNadaConfigurado() {
        assertEquals("http://localhost:8080",
                ConfigServidor.resolverUrl(Map.of(), dir.resolve("nao-existe.properties")));
    }

    @Test
    void lerDoArquivo() throws IOException {
        Path f = dir.resolve("c.properties");
        Files.writeString(f, "server.url=http://exemplo.test:9000\n");
        assertEquals("http://exemplo.test:9000", ConfigServidor.resolverUrl(Map.of(), f));
    }

    @Test
    void ambienteTemPrioridadeSobreArquivo() throws IOException {
        Path f = dir.resolve("c.properties");
        Files.writeString(f, "server.url=http://arquivo.test\n");
        assertEquals("http://env.test",
                ConfigServidor.resolverUrl(Map.of("MARTE_SERVER_URL", "http://env.test"), f));
    }

    @Test
    void valorEmBrancoCaiNoPadrao() throws IOException {
        Path f = dir.resolve("c.properties");
        Files.writeString(f, "server.url=  \n");
        assertEquals(ConfigServidor.URL_PADRAO,
                ConfigServidor.resolverUrl(Map.of("MARTE_SERVER_URL", " "), f));
    }

    @Test
    void normalizaEnderecoDigitado() {
        assertEquals("http://192.168.0.10:8080", ConfigServidor.normalizarUrl(" 192.168.0.10:8080/ "));
        assertEquals("https://marte.exemplo.com", ConfigServidor.normalizarUrl("https://marte.exemplo.com"));
        assertEquals(null, ConfigServidor.normalizarUrl(""));
        assertEquals(null, ConfigServidor.normalizarUrl("http://"));
        assertEquals(null, ConfigServidor.normalizarUrl("meu servidor"));
    }

    @Test
    void salvaERereOEnderecoPreservandoOutrasChaves() throws IOException {
        Path arq = dir.resolve("sub").resolve("marte-client.properties");
        ConfigServidor.salvarUrl(arq, "http://10.0.0.5:8080");
        assertEquals("http://10.0.0.5:8080", ConfigServidor.resolverUrl(Map.of(), arq));
        Files.writeString(arq, Files.readString(arq) + "outra=1\n");
        ConfigServidor.salvarUrl(arq, "http://10.0.0.6:8080");
        assertEquals("http://10.0.0.6:8080", ConfigServidor.resolverUrl(Map.of(), arq));
        assertEquals(true, Files.readString(arq).contains("outra=1"));
    }
}
