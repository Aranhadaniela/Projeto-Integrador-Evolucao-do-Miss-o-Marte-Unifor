package com.marte.api;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Implementacao HTTP (HttpURLConnection, assincrona; funciona no desktop e no Android). Mantem o token
 * na Session e, quando o servidor recusa o token (401), encerra a sessao por {@link Session#expirar()}.
 */
public class HttpMarteApi implements MarteApi {

    private final String baseUrl;
    private final Session session;

    public HttpMarteApi(String baseUrl, Session session) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.session = session;
    }

    @Override
    public CompletableFuture<Void> register(String username, String password) {
        return authenticate("/api/auth/register", username, password);
    }

    @Override
    public CompletableFuture<Void> login(String username, String password) {
        return authenticate("/api/auth/login", username, password);
    }

    @Override
    public void logout() {
        session.end();
    }

    @Override
    public CompletableFuture<MatchRecord> submitMatch(int score, long durationSeconds) {
        String body = "{\"score\":" + score + ",\"durationSeconds\":" + durationSeconds + "}";
        return send(post("/api/matches", body, true)).thenApply(HttpMarteApi::toMatch);
    }

    @Override
    public CompletableFuture<List<MatchRecord>> myMatches(int limit) {
        return send(get("/api/matches/me?limit=" + limit)).thenApply(json -> {
            List<MatchRecord> list = new ArrayList<>();
            for (JsonValue v = json.child; v != null; v = v.next) list.add(toMatch(v));
            return list;
        });
    }

    @Override
    public CompletableFuture<List<RankingEntry>> ranking(int limit) {
        return send(get("/api/ranking?limit=" + limit)).thenApply(json -> {
            List<RankingEntry> list = new ArrayList<>();
            for (JsonValue v = json.child; v != null; v = v.next) {
                list.add(new RankingEntry(v.getInt("position"), v.getString("username"), v.getInt("bestScore")));
            }
            return list;
        });
    }

    @Override
    public CompletableFuture<Boolean> servidorOnline() {
        return send(new Req("GET", "/actuator/health", null, false))
                .handle((json, erro) -> erro == null && json != null && "UP".equals(json.getString("status", "")));
    }

    public String baseUrl() {
        return baseUrl;
    }

    private CompletableFuture<Void> authenticate(String path, String username, String password) {
        String body = "{\"username\":" + quote(username) + ",\"password\":" + quote(password) + "}";
        return send(post(path, body, false)).thenAccept(json -> session.start(json.getString("token"), json.getString("username")));
    }

    private record Req(String method, String path, String body, boolean auth) {
    }

    private Req get(String path) {
        return new Req("GET", path, null, true);
    }

    private Req post(String path, String body, boolean auth) {
        return new Req("POST", path, body, auth);
    }

    private CompletableFuture<JsonValue> send(Req req) {
        return CompletableFuture.supplyAsync(() -> {
            int status;
            String corpo;
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(baseUrl + req.path()).openConnection();
                try {
                    c.setConnectTimeout(5000);
                    c.setReadTimeout(10000);
                    c.setRequestMethod(req.method());
                    if (req.auth() && session.isLoggedIn()) c.setRequestProperty("Authorization", "Bearer " + session.token());
                    if (req.body() != null) {
                        c.setDoOutput(true);
                        c.setRequestProperty("Content-Type", "application/json");
                        try (OutputStream out = c.getOutputStream()) {
                            out.write(req.body().getBytes(StandardCharsets.UTF_8));
                        }
                    }
                    status = c.getResponseCode();
                    InputStream in = status >= 400 ? c.getErrorStream() : c.getInputStream();
                    corpo = in == null ? "" : lerTudo(in);
                } finally {
                    c.disconnect();
                }
            } catch (IOException | RuntimeException e) {
                throw new ApiClientException(0, "falha de conexao: " + e.getClass().getSimpleName());
            }
            JsonValue json = parse(corpo);
            if (status == 401 && req.auth()) {
                // Token recusado em qualquer chamada autenticada (envio, historico...): um unico ponto
                // encerra a sessao e avisa a tela, em vez de cada chamador tratar o caso.
                session.expirar();
            }
            if (status >= 400) {
                String msg = json != null && json.has("message") ? json.getString("message") : "erro " + status;
                throw new ApiClientException(status, msg);
            }
            return json;
        });
    }

    private static String lerTudo(InputStream in) throws IOException {
        try (in) {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] b = new byte[4096];
            int n;
            while ((n = in.read(b)) > 0) buf.write(b, 0, n);
            return buf.toString(StandardCharsets.UTF_8);
        }
    }

    private static JsonValue parse(String body) {
        if (body == null || body.isBlank()) return null;
        try {
            return new JsonReader().parse(body);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static MatchRecord toMatch(JsonValue v) {
        return new MatchRecord(v.getLong("id"), v.getInt("score"), v.getLong("durationSeconds"), v.getString("playedAt"));
    }

    private static String quote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c)); else sb.append(c);
                }
            }
        }
        return sb.append('"').toString();
    }
}
