package com.cheat;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MusicManager {

    public static class Track {
        public final String title, artist, url;
        public Track(String title, String artist, String url) {
            this.title = title; this.artist = artist; this.url = url;
        }
    }

    private static final List<Track> results = new ArrayList<>();
    private static volatile boolean loading = false;
    private static volatile boolean playing = false;
    private static volatile boolean paused = false;
    private static volatile String currentName = "Ничего не играет";
    private static volatile float volume = 0.7f;

    // --- MediaPlayer ---
    private static volatile Object mediaPlayer = null;
    private static volatile Method mpStart, mpPause, mpStop, mpRelease, mpPrepare, mpSetVolume;

    // Поток с Looper для всех операций с MediaPlayer
    private static Object handlerThread = null;
    private static Object handler = null;

    public static List<Track> getResults() { return results; }
    public static boolean isLoading() { return loading; }
    public static boolean isPlaying() { return playing && !paused; }
    public static boolean isPaused() { return paused; }
    public static String getCurrentName() { return currentName; }
    public static float getVolume() { return volume; }

    public static void setVolume(float v) {
        volume = Math.max(0f, Math.min(1f, v));
        Object mp = mediaPlayer;
        if (mp != null && mpSetVolume != null) {
            try { mpSetVolume.invoke(mp, volume, volume); } catch (Throwable ignored) {}
        }
    }

    public static void searchMusic(String query) {
        if (loading) return;
        if (query == null || query.trim().isEmpty()) return;
        loading = true;
        results.clear();

        new Thread(() -> {
            try {
                searchDeezer(query.trim());
                if (results.isEmpty()) searchITunes(query.trim());
            } catch (Throwable t) {
                CheatClient.sendNotification("Ошибка поиска");
            } finally {
                loading = false;
            }
        }, "D1dat-MusicSearch").start();
    }

    private static void searchDeezer(String q) {
        try {
            String enc = URLEncoder.encode(q, StandardCharsets.UTF_8);
            String api = "https://api.deezer.com/search?q=" + enc + "&limit=10";
            HttpURLConnection conn = (HttpURLConnection) new URL(api).openConnection();
            conn.setConnectTimeout(8000); conn.setReadTimeout(8000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            try (InputStream in = conn.getInputStream()) {
                String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                JsonArray arr = root.getAsJsonArray("data");
                if (arr != null) {
                    for (JsonElement el : arr) {
                        if (!el.isJsonObject()) continue;
                        JsonObject o = el.getAsJsonObject();
                        if (!o.has("preview") || o.get("preview").isJsonNull()) continue;
                        String url = o.get("preview").getAsString();
                        if (url.isEmpty()) continue;
                        String title = o.has("title") ? o.get("title").getAsString() : "Unknown";
                        String artist = "";
                        if (o.has("artist") && o.get("artist").isJsonObject()) {
                            JsonObject art = o.getAsJsonObject("artist");
                            if (art.has("name")) artist = art.get("name").getAsString();
                        }
                        results.add(new Track(title, artist, url));
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void searchITunes(String q) {
        try {
            String enc = URLEncoder.encode(q, StandardCharsets.UTF_8);
            String api = "https://itunes.apple.com/search?term=" + enc + "&limit=10&media=music";
            HttpURLConnection conn = (HttpURLConnection) new URL(api).openConnection();
            conn.setConnectTimeout(8000); conn.setReadTimeout(8000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            try (InputStream in = conn.getInputStream()) {
                String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                JsonArray arr = root.getAsJsonArray("results");
                if (arr != null) {
                    for (JsonElement el : arr) {
                        if (!el.isJsonObject()) continue;
                        JsonObject o = el.getAsJsonObject();
                        if (!o.has("previewUrl")) continue;
                        String url = o.get("previewUrl").getAsString();
                        String title = o.has("trackName") ? o.get("trackName").getAsString() : "Unknown";
                        String artist = o.has("artistName") ? o.get("artistName").getAsString() : "";
                        results.add(new Track(title, artist, url));
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void playTrack(int index) {
        if (index < 0 || index >= results.size()) return;
        Track tr = results.get(index);
        stop();
        paused = false;
        currentName = tr.title + " - " + tr.artist;

        // Запускаем воспроизведение в потоке с Looper
        runOnPlayerThread(() -> {
            try {
                playWithAndroidPlayer(tr.url);
            } catch (Throwable t) {
                // Показываем точную ошибку, чтобы понять причину
                CheatClient.sendNotification("Ошибка плеера: " + t.getClass().getSimpleName() + ": " + t.getMessage());
                playing = false;
            }
        });
    }

    // --- Поток с Looper для MediaPlayer ---
    private static void ensurePlayerThread() {
        if (handler != null) return;
        try {
            Class<?> handlerThreadClass = Class.forName("android.os.HandlerThread");
            handlerThread = handlerThreadClass.getConstructor(String.class).newInstance("D1dat-MediaThread");
            handlerThreadClass.getMethod("start").invoke(handlerThread);

            Object looper = handlerThreadClass.getMethod("getLooper").invoke(handlerThread);
            Class<?> handlerClass = Class.forName("android.os.Handler");
            handler = handlerClass.getConstructor(Class.forName("android.os.Looper")).newInstance(looper);
        } catch (Throwable t) {
            CheatClient.sendNotification("Не удалось создать поток плеера: " + t);
        }
    }

    private static void runOnPlayerThread(Runnable r) {
        ensurePlayerThread();
        if (handler == null) {
            r.run(); // если не вышло, пробуем в текущем потоке
            return;
        }
        try {
            Method post = handler.getClass().getMethod("post", Runnable.class);
            post.invoke(handler, r);
        } catch (Throwable t) {
            r.run();
        }
    }

    private static void playWithAndroidPlayer(String url) throws Exception {
        Class<?> mpClass = Class.forName("android.media.MediaPlayer");
        Object mp = mpClass.getDeclaredConstructor().newInstance();

        Method setDataSource = mpClass.getMethod("setDataSource", String.class);
        setDataSource.invoke(mp, url);

        try {
            Method setAudioStreamType = mpClass.getMethod("setAudioStreamType", int.class);
            setAudioStreamType.invoke(mp, 3); // STREAM_MUSIC
        } catch (Throwable ignored) {}

        mpSetVolume = mpClass.getMethod("setVolume", float.class, float.class);
        mpSetVolume.invoke(mp, volume, volume);

        mpPrepare = mpClass.getMethod("prepare");
        mpStart = mpClass.getMethod("start");
        mpPause = mpClass.getMethod("pause");
        mpStop = mpClass.getMethod("stop");
        mpRelease = mpClass.getMethod("release");

        mpPrepare.invoke(mp);
        mpStart.invoke(mp);

        mediaPlayer = mp;
        playing = true;

        // Ждём окончания или остановки
        while (playing && !paused) {
            try {
                Method isPlayingM = mpClass.getMethod("isPlaying");
                boolean still = (Boolean) isPlayingM.invoke(mp);
                if (!still) break;
            } catch (Throwable ignored) {}
            Thread.sleep(250);
        }
    }

    public static void togglePause() {
        if (!playing) return;
        paused = !paused;
        Object mp = mediaPlayer;
        if (mp != null) {
            try {
                if (paused && mpPause != null) mpPause.invoke(mp);
                else if (!paused && mpStart != null) mpStart.invoke(mp);
            } catch (Throwable ignored) {}
        }
    }

    public static void stop() {
        playing = false;
        paused = false;
        Object mp = mediaPlayer;
        mediaPlayer = null;
        if (mp != null) {
            try { if (mpStop != null) mpStop.invoke(mp); } catch (Throwable ignored) {}
            try { if (mpRelease != null) mpRelease.invoke(mp); } catch (Throwable ignored) {}
        }
    }
                }
