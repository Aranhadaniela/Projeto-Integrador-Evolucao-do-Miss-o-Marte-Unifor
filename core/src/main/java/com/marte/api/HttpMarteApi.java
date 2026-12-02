package com.marte.api;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/** Implementacao HTTP (java.net.http, sendAsync). Mantem o token na Session. */
public class HttpMarteApi implements MarteApi {

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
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

    private CompletableFuture<Void> authenticate(String path, String username, String password) {
        String body = "{\"username\":" + quote(username) + ",\"password\":" + quote(password) + "}";
        return send(post(path, body, false)).thenAccept(json -> session.start(json.getString("token"), json.getString("username")));
    }

    private HttpRequest get(String path) {
        return builder(path, true).GET().build();
    }

    private HttpRequest post(String path, String body, boolean auth) {
        return builder(path, auth).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
    }

    private HttpRequest.Builder builder(String path, boolean auth) {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(baseUrl + path)).timeout(Duration.ofSeconds(10));
        if (auth && session.isLoggedIn()) b.header("Authorization", "Bearer " + session.token());
        return b;
    }

    private CompletableFuture<JsonValue> send(HttpRequest request) {
        return http.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .handle((resp, err) -> {
                    if (err != null) {
                        Throwable cause = err instanceof CompletionException && err.getCause() != null ? err.getCause() : err;
                        throw new ApiClientException(0, "falha de conexao: " + cause.getClass().getSimpleName());
                    }
                    JsonValue json = parse(resp.body());
                    if (resp.statusCode() >= 400) {
                        String msg = json != null && json.has("message") ? json.getString("message") : "erro " + resp.statusCode();
                        throw new ApiClientException(resp.statusCode(), msg);
                    }
                    return json;
                });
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
