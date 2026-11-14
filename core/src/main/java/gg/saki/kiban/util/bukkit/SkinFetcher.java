package gg.saki.kiban.util.bukkit;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import gg.saki.kiban.Kiban;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

/**
 * @author ROH0N
 */
@UtilityClass
public class SkinFetcher {

    private final ConcurrentHashMap<String, Skin> CACHE = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, CompletableFuture<Skin>> IN_FLIGHT = new ConcurrentHashMap<>();

    public static class Skin {
        public final String username;
        public final String value;
        public final String signature;

        public Skin(String username, String value, String signature) {
            this.username = username;
            this.value = value;
            this.signature = signature;
        }
    }

    public Skin getCached(String username) {
        return username == null ? null : CACHE.get(username.toLowerCase());
    }

    public CompletableFuture<Skin> fetchAsync(String username) {
        if (username == null || username.isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }

        String key = username.toLowerCase();

        Skin cached = CACHE.get(key);

        if (cached != null) {
            return CompletableFuture.completedFuture(cached);
        }

        return IN_FLIGHT.computeIfAbsent(key, k -> CompletableFuture.supplyAsync(() -> {
            try {
                Skin fetched = fetchBlocking(username);

                if (fetched != null) {
                    CACHE.put(key, fetched);
                }

                return fetched;
            } finally {
                IN_FLIGHT.remove(k);
            }
        }, asyncExecutor()));
    }

    public Skin fetchBlocking(String username) {
        try {
            Skin ashcon = fetchFromAshcon(username);

            if (ashcon != null) {
                return ashcon;
            }
        } catch (Throwable ignored) {
        }

        try {
            String dashedUuid = resolveUuid(username);

            if (dashedUuid == null) {
                return null;
            }

            return resolveProfile(dashedUuid, username);
        } catch (Throwable t) {
            return null;
        }
    }

    private Skin fetchFromAshcon(String username) throws Exception {
        String json = httpGet("https://api.ashcon.app/mojang/v2/user/" + username);

        if (json == null || json.isEmpty()) {
            return null;
        }

        JsonObject obj = new JsonParser().parse(json).getAsJsonObject();

        if (!obj.has("textures")) {
            return null;
        }

        JsonObject textures = obj.getAsJsonObject("textures");

        if (!textures.has("raw")) {
            return null;
        }

        JsonObject raw = textures.getAsJsonObject("raw");

        if (!raw.has("value") || !raw.has("signature")) {
            return null;
        }

        String resolvedName = obj.has("username") ? obj.get("username").getAsString() : username;

        return new Skin(resolvedName, raw.get("value").getAsString(), raw.get("signature").getAsString());
    }

    private String resolveUuid(String username) throws Exception {
        String json = httpGet("https://api.mojang.com/users/profiles/minecraft/" + username);

        if (json == null || json.isEmpty()) {
            return null;
        }

        JsonObject obj = new JsonParser().parse(json).getAsJsonObject();
        JsonElement idEl = obj.get("id");

        if (idEl == null) {
            return null;
        }

        String raw = idEl.getAsString();

        if (raw.length() != 32) {
            return null;
        }

        return raw.substring(0, 8) + "-"
                + raw.substring(8, 12) + "-"
                + raw.substring(12, 16) + "-"
                + raw.substring(16, 20) + "-"
                + raw.substring(20, 32);
    }

    private Skin resolveProfile(String dashedUuid, String username) throws Exception {
        String json = httpGet("https://sessionserver.mojang.com/session/minecraft/profile/" + dashedUuid.replace("-", "") + "?unsigned=false");

        if (json == null || json.isEmpty()) {
            return null;
        }

        JsonObject obj = new JsonParser().parse(json).getAsJsonObject();

        if (!obj.has("properties")) {
            return null;
        }

        for (JsonElement el : obj.getAsJsonArray("properties")) {
            JsonObject prop = el.getAsJsonObject();

            if (!"textures".equals(prop.get("name").getAsString())) {
                continue;
            }

            String value = prop.get("value").getAsString();
            String signature = prop.has("signature") ? prop.get("signature").getAsString() : null;

            return new Skin(username, value, signature);
        }
        return null;
    }

    private String httpGet(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        conn.setRequestProperty("User-Agent", "Kiban");

        int code = conn.getResponseCode();

        if (code == 204 || code == 404) {
            return null;
        }

        if (code >= 400) {
            return null;
        }

        StringBuilder sb = new StringBuilder();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;

            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }

        return sb.toString();
    }

    private Executor asyncExecutor() {
        return runnable -> {
            try {
                Bukkit.getServer().getScheduler().runTaskAsynchronously(Kiban.getInstance(), runnable);
            } catch (Throwable t) {
                new Thread(runnable, "Kiban-SkinFetcher").start();
            }
        };
    }
}
