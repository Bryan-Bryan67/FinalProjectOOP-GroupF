package com.GroupF.frontend.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net.HttpMethods;
import com.badlogic.gdx.Net.HttpRequest;
import com.badlogic.gdx.Net.HttpResponse;
import com.badlogic.gdx.Net.HttpResponseListener;
import com.badlogic.gdx.net.HttpRequestBuilder;
import com.badlogic.gdx.net.HttpStatus;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ScoreboardFacade {
    private static final String BASE_URL = "https://finalprojectoop-groupf-production.up.railway.app/api";
    private static final int TIMEOUT_MS = 3000;
    private static final ScoreboardFacade INSTANCE = new ScoreboardFacade();

    private final Json json;
    private final JsonReader jsonReader = new JsonReader();
    private String currentUsername;

    public ScoreboardFacade() {
        json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        json.setUsePrototypes(false);
        json.setIgnoreUnknownFields(true);
    }

    public static ScoreboardFacade getInstance() {
        return INSTANCE;
    }

    public String getCurrentUsername() {
        return currentUsername;
    }

    public boolean isLoggedIn() {
        return currentUsername != null && !currentUsername.trim().isEmpty();
    }

    public void logout() {
        currentUsername = null;
    }

    private static class AuthPayload {
        private String username;
        private String password;

        private AuthPayload() {}

        private AuthPayload(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }

    private static class ScoreSubmission {
        private String username;
        private int score;

        private ScoreSubmission() {}

        private ScoreSubmission(String username, int score) {
            this.username = username;
            this.score = score;
        }
    }

    public void register(String username, String password, Consumer<String> onSuccess, Consumer<String> onError) {
        HttpRequest request = post("/accounts/register", new AuthPayload(username, password));
        send(request, (status, body) -> {
            if (status == HttpStatus.SC_CREATED) {
                String savedUsername = extractField(body, "username", username);
                currentUsername = savedUsername;
                onSuccess.accept(savedUsername);
            } else {
                onError.accept(extractError(body, "Register failed (HTTP " + status + ")"));
            }
        }, onError);
    }

    public void login(String username, String password, Consumer<String> onSuccess, Consumer<String> onError) {
        HttpRequest request = post("/accounts/login", new AuthPayload(username, password));
        send(request, (status, body) -> {
            if (status == HttpStatus.SC_OK) {
                String savedUsername = extractField(body, "username", username);
                currentUsername = savedUsername;
                onSuccess.accept(savedUsername);
            } else {
                onError.accept(extractError(body, "Login failed (HTTP " + status + ")"));
            }
        }, onError);
    }

    public void submitScore(String username, long points, Consumer<ScoreEntry> onSaved, Consumer<String> onError) {
        int score = (int) Math.max(0L, Math.min(Integer.MAX_VALUE, points));
        HttpRequest request = post("/leaderboard", new ScoreSubmission(username, score));
        send(request, (status, body) -> {
            if (status == HttpStatus.SC_CREATED) {
                onSaved.accept(json.fromJson(ScoreEntry.class, body));
            } else {
                onError.accept(extractError(body, "Submit failed (HTTP " + status + ")"));
            }
        }, onError);
    }

    @SuppressWarnings("unchecked")
    public void fetchLeaderboard(int limit, Consumer<List<ScoreEntry>> onLoaded, Consumer<String> onError) {
        send(get("/leaderboard?limit=" + limit), (status, body) -> {
            if (status == HttpStatus.SC_OK) {
                Array<ScoreEntry> entries = json.fromJson(Array.class, ScoreEntry.class, body);
                List<ScoreEntry> result = new ArrayList<>();
                if (entries != null) {
                    for (ScoreEntry entry : entries) {
                        result.add(entry);
                    }
                }
                onLoaded.accept(result);
            } else {
                onError.accept(extractError(body, "Leaderboard failed (HTTP " + status + ")"));
            }
        }, onError);
    }

    private String extractError(String body, String fallback) {
        return extractField(body, "error", fallback);
    }

    private String extractField(String body, String field, String fallback) {
        if (body == null || body.trim().isEmpty()) return fallback;
        try {
            JsonValue root = jsonReader.parse(body);
            if (root != null && root.has(field)) {
                String value = root.getString(field, null);
                if (value != null && !value.trim().isEmpty()) return value;
            }
        } catch (RuntimeException ignored) {
        }
        return fallback;
    }

    private interface ResponseHandler {
        void handle(int status, String body);
    }

    private HttpRequest get(String path) {
        return new HttpRequestBuilder().newRequest()
            .method(HttpMethods.GET)
            .url(BASE_URL + path)
            .timeout(TIMEOUT_MS)
            .build();
    }

    private HttpRequest post(String path, Object payload) {
        return new HttpRequestBuilder().newRequest()
            .method(HttpMethods.POST)
            .url(BASE_URL + path)
            .header("Content-Type", "application/json")
            .content(json.toJson(payload))
            .timeout(TIMEOUT_MS)
            .build();
    }

    private void send(HttpRequest request, ResponseHandler onResponse, Consumer<String> onError) {
        if (Gdx.net == null) {
            onError.accept("Backend offline");
            return;
        }
        Gdx.net.sendHttpRequest(request, new HttpResponseListener() {
            @Override
            public void handleHttpResponse(HttpResponse response) {
                int status = response.getStatus().getStatusCode();
                String body = response.getResultAsString();
                onRenderThread(() -> {
                    try {
                        onResponse.handle(status, body);
                    } catch (RuntimeException e) {
                        onError.accept("Unreadable reply from backend");
                    }
                });
            }

            @Override
            public void failed(Throwable t) {
                onRenderThread(() -> onError.accept("Backend offline"));
            }

            @Override
            public void cancelled() {
                onRenderThread(() -> onError.accept("Request cancelled"));
            }
        });
    }

    private void onRenderThread(Runnable task) {
        if (Gdx.app != null) {
            Gdx.app.postRunnable(task);
        } else {
            task.run();
        }
    }
}
