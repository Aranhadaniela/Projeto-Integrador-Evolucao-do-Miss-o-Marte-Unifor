
package com.marte.application;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Ranking {

    private static final int LIMITE = 5;

    private final Path arquivo;
    private final List<Resultado> resultados = new ArrayList<>();

    public Ranking(Path arquivo) throws IOException {
        this.arquivo = arquivo;
        carregar();
    }

    public void adicionar(String piloto, int pontuacao) throws IOException {
        resultados.add(new Resultado(piloto, pontuacao));

        resultados.sort(
            Comparator.comparingInt(Resultado::pontuacao).reversed()
        );

        if (resultados.size() > LIMITE) {
            resultados.subList(LIMITE, resultados.size()).clear();
        }

        salvar();
    }

    public List<Resultado> getResultados() {
        return Collections.unmodifiableList(resultados);
    }

    public void limpar() throws IOException {
        resultados.clear();
        salvar();
    }

    private void carregar() throws IOException {
        if (!Files.exists(arquivo)) {
            return;
        }

        String json = Files.readString(arquivo, StandardCharsets.UTF_8);

        Pattern pattern = Pattern.compile(
            "\\{\\s*\"piloto\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"\\s*,\\s*\"pontuacao\"\\s*:\\s*(-?\\d+)\\s*\\}"
        );

        Matcher matcher = pattern.matcher(json);

        while (matcher.find()) {
            String piloto = desescapar(matcher.group(1));
            int pontuacao = Integer.parseInt(matcher.group(2));

            resultados.add(new Resultado(piloto, pontuacao));
        }

        resultados.sort(
            Comparator.comparingInt(Resultado::pontuacao).reversed()
        );

        if (resultados.size() > LIMITE) {
            resultados.subList(LIMITE, resultados.size()).clear();
        }
    }

    private void salvar() throws IOException {
        StringBuilder json = new StringBuilder("[\n");

        for (int i = 0; i < resultados.size(); i++) {
            Resultado resultado = resultados.get(i);

            json.append("  {\"piloto\": \"")
                .append(escapar(resultado.piloto()))
                .append("\", \"pontuacao\": ")
                .append(resultado.pontuacao())
                .append("}");

            if (i < resultados.size() - 1) {
                json.append(",");
            }

            json.append("\n");
        }

        json.append("]\n");

        Files.writeString(arquivo, json.toString(), StandardCharsets.UTF_8);
    }

    private String escapar(String texto) {
        return texto.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }

    private String desescapar(String texto) {
        StringBuilder resultado = new StringBuilder();

        for (int i = 0; i < texto.length(); i++) {
            char atual = texto.charAt(i);

            if (atual == '\\' && i + 1 < texto.length()) {
                char proximo = texto.charAt(++i);

                switch (proximo) {
                    case '"':
                        resultado.append('"');
                        break;
                    case '\\':
                        resultado.append('\\');
                        break;
                    case 'n':
                        resultado.append('\n');
                        break;
                    case 'r':
                        resultado.append('\r');
                        break;
                    default:
                        resultado.append('\\').append(proximo);
                        break;
                }
            } else {
                resultado.append(atual);
            }
        }

        return resultado.toString();
    }

    public record Resultado(String piloto, int pontuacao) {
    }
}
