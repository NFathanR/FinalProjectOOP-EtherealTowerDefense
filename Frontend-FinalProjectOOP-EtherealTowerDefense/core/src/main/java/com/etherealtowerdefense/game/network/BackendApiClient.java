package com.etherealtowerdefense.game.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class BackendApiClient {

    public static final String DEFAULT_BASE_URL = "http://localhost:8080";

    private final String baseUrl;

    public BackendApiClient() {
        this(DEFAULT_BASE_URL);
    }

    public BackendApiClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public record LeaderboardRow(long rank, String username, int score, int wave) { }

    public record ScorePayload(boolean newBest, int bestScore, int bestWave, long rank) { }

    public interface ResultHandler<T> {
        void onSuccess(T value);
        void onError(ApiException error);
    }

    public void register(String username, String password, ResultHandler<Void> handler) {
        String body = "{\"username\":\"" + escape(username) + "\",\"password\":\"" + escape(password) + "\"}";
        runAsync(() -> {
            HttpResponse res = request("POST", "/api/auth/register", null, body);
            if (res.code >= 200 && res.code < 300) {
                return null;
            }
            throw new ApiException(res.code, extractMessage(res.body));
        }, handler);
    }

    public void login(String username, String password, ResultHandler<LoginResult> handler) {
        String body = "{\"username\":\"" + escape(username) + "\",\"password\":\"" + escape(password) + "\"}";
        runAsync(() -> {
            HttpResponse res = request("POST", "/api/auth/login", null, body);
            if (res.code < 200 || res.code >= 300) {
                throw new ApiException(res.code, extractMessage(res.body));
            }
            JsonValue json = new JsonReader().parse(res.body);
            String token = json.getString("token");
            String name = json.getString("username");
            return new LoginResult(token, name);
        }, handler);
    }

    public record LoginResult(String token, String username) { }

    public void fetchMyScore(String token, ResultHandler<ScorePayload> handler) {
        runAsync(() -> parseScore(request("GET", "/api/scores/me", token, null)), handler);
    }

    public void submitScore(String token, int score, int wave, ResultHandler<ScorePayload> handler) {
        String body = "{\"score\":" + score + ",\"wave\":" + wave + "}";
        runAsync(() -> parseScore(request("POST", "/api/scores", token, body)), handler);
    }

    public void fetchLeaderboard(int limit, ResultHandler<List<LeaderboardRow>> handler) {
        runAsync(() -> {
            HttpResponse res = request("GET", "/api/leaderboard?limit=" + limit, null, null);
            if (res.code < 200 || res.code >= 300) {
                throw new ApiException(res.code, extractMessage(res.body));
            }
            JsonValue root = new JsonReader().parse(res.body);
            List<LeaderboardRow> rows = new ArrayList<>();
            if (root.isArray()) {
                for (JsonValue item : root) {
                    rows.add(new LeaderboardRow(
                        item.getLong("rank"),
                        item.getString("username"),
                        item.getInt("score"),
                        item.getInt("wave")
                    ));
                }
            }
            return rows;
        }, handler);
    }

    public boolean ping() {
        try {
            HttpResponse res = request("GET", "/api/leaderboard?limit=1", null, null);
            return res.code >= 200 && res.code < 300;
        } catch (Exception e) {
            return false;
        }
    }

    private ScorePayload parseScore(HttpResponse res) throws ApiException {
        if (res.code == 404) {
            return new ScorePayload(false, 0, 0, 0);
        }
        if (res.code < 200 || res.code >= 300) {
            throw new ApiException(res.code, extractMessage(res.body));
        }
        JsonValue json = new JsonReader().parse(res.body);
        return new ScorePayload(
            json.getBoolean("newBest", false),
            json.getInt("bestScore"),
            json.getInt("bestWave"),
            json.getLong("rank")
        );
    }

    private static <T> void runAsync(Callable<T> work, ResultHandler<T> handler) {
        new Thread(() -> {
            try {
                T value = work.call();
                Gdx.app.postRunnable(() -> handler.onSuccess(value));
            } catch (ApiException e) {
                Gdx.app.postRunnable(() -> handler.onError(e));
            } catch (Exception e) {
                Gdx.app.postRunnable(() -> handler.onError(
                    new ApiException(0, e.getMessage() == null ? "Koneksi gagal" : e.getMessage())));
            }
        }, "BackendApi").start();
    }

    @FunctionalInterface
    private interface Callable<T> {
        T call() throws Exception;
    }

    private HttpResponse request(String method, String path, String bearerToken, String jsonBody) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) URI.create(baseUrl + path).toURL().openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(8000);
        conn.setRequestProperty("Accept", "application/json");
        if (bearerToken != null && !bearerToken.isBlank()) {
            conn.setRequestProperty("Authorization", "Bearer " + bearerToken);
        }
        if (jsonBody != null) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            byte[] bytes = jsonBody.getBytes(StandardCharsets.UTF_8);
            try (OutputStream out = conn.getOutputStream()) {
                out.write(bytes);
            }
        }
        int code = conn.getResponseCode();
        String body;
        try (InputStream in = code >= 400 ? conn.getErrorStream() : conn.getInputStream()) {
            body = in == null ? "" : new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        conn.disconnect();
        return new HttpResponse(code, body);
    }

    private static String extractMessage(String body) {
        if (body == null || body.isBlank()) return "Permintaan gagal";
        try {
            JsonValue json = new JsonReader().parse(body);
            if (json.has("message")) return json.getString("message");
        } catch (Exception ignored) { }
        return body.length() > 160 ? body.substring(0, 160) : body;
    }

    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private record HttpResponse(int code, String body) { }
}
