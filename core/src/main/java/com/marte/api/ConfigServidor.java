package com.marte.api;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

/**
 * Resolve o endereco do servidor sem recompilar. Ordem: variavel de ambiente MARTE_SERVER_URL,
 * depois a chave server.url do arquivo local marte-client.properties (nao versionado), depois o
 * padrao http://localhost:8080. Classe pura: sem libGDX.
 */
public final class ConfigServidor {

    public static final String URL_PADRAO = "http://localhost:8080";
    public static final String VARIAVEL = "MARTE_SERVER_URL";
    public static final String CHAVE = "server.url";

    private ConfigServidor() {
    }

    public static String resolverUrl(Map<String, String> ambiente, Path arquivo) {
        return resolverUrl(ambiente, arquivo, URL_PADRAO);
    }

    public static String resolverUrl(Map<String, String> ambiente, Path arquivo, String padrao) {
        String env = ambiente.get(VARIAVEL);
        if (env != null && !env.isBlank()) return env.trim();
        if (arquivo != null && Files.isRegularFile(arquivo)) {
            Properties p = new Properties();
            try (Reader r = Files.newBufferedReader(arquivo)) {
                p.load(r);
            } catch (IOException e) {
                return padrao;
            }
            String v = p.getProperty(CHAVE);
            if (v != null && !v.isBlank()) return v.trim();
        }
        return padrao;
    }

    /**
     * Normaliza o endereco digitado pelo jogador: acrescenta {@code http://} se faltar e tira a barra
     * final. Devolve {@code null} se nao parecer um endereco (vazio, com espacos, sem host).
     */
    public static String normalizarUrl(String digitado) {
        if (digitado == null) return null;
        String u = digitado.trim();
        if (u.isEmpty() || u.contains(" ")) return null;
        String esquema = u.startsWith("https://") ? "https://" : "http://";
        String host = u.startsWith(esquema) ? u.substring(esquema.length()) : u;
        while (host.endsWith("/")) host = host.substring(0, host.length() - 1);
        return host.isEmpty() || host.startsWith(":") || host.contains("://") ? null : esquema + host;
    }

    /** Grava o endereco em {@code server.url} do arquivo, preservando as outras chaves. */
    public static void salvarUrl(Path arquivo, String url) throws IOException {
        Properties p = new Properties();
        if (Files.isRegularFile(arquivo)) {
            try (Reader r = Files.newBufferedReader(arquivo)) {
                p.load(r);
            }
        }
        p.setProperty(CHAVE, url);
        if (arquivo.getParent() != null) Files.createDirectories(arquivo.getParent());
        try (Writer w = Files.newBufferedWriter(arquivo)) {
            p.store(w, "Missao Marte - endereco do servidor (editado pelo jogo)");
        }
    }
}
