package com.cheat;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.lwjgl.openal.AL10;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MusicManager {

    public static class Track {
        public final String title, artist, url;
        public Track(String title, String artist, String url) {
            this.title = title;
            this.artist = artist;
            this.url = url;
        }
    }

    private static final List<Track> results = new ArrayList<>();
    private static volatile boolean loading = false;
    private static volatile boolean playing = false;
    private static volatile boolean paused = false;
    private static volatile String currentName = "Ничего не играет";
    private static volatile float volume = 0.7f;

    private static volatile int sourceId = -1;
    private static volatile Thread playThread = null;
    private static volatile boolean stopRequested = false;
    private static URLClassLoader jlayerLoader = null;

    public static List<Track> getResults() { return results; }
    public static boolean isLoading() { return loading; }
    public static boolean isPlaying() { return playing && !paused; }
    public static boolean isPaused() { return paused; }
    public static String getCurrentName() { return currentName; }
    public static float getVolume() { return volume; }

    public static void setVolume(float v) {
        volume = Math.max(0f, Math.min(1f, v));
        int src = sourceId;
        if (src != -1) {
            try { AL10.alSourcef(src, AL10.AL_GAIN, volume); } catch (Throwable ignored) {}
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
                CheatClient.sendNotification("Ошибка поиска музыки");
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
        stopRequested = false;
        paused = false;
        currentName = tr.title + " - " + tr.artist;

        playThread = new Thread(() -> runStream(tr.url), "D1dat-MusicPlay");
        playThread.setDaemon(true);
        playThread.start();
    }

    public static void togglePause() {
        if (!playing) return;
        paused = !paused;
        int src = sourceId;
        if (src != -1) {
            try {
                if (paused) AL10.alSourcePause(src);
                else AL10.alSourcePlay(src);
            } catch (Throwable ignored) {}
        }
    }

    public static void stop() {
        stopRequested = true;
        paused = false;
        playing = false;
        Thread t = playThread;
        playThread = null;
        if (t != null) {
            try { t.interrupt(); } catch (Throwable ignored) {}
        }
        int src = sourceId;
        sourceId = -1;
        if (src != -1) {
            try {
                AL10.alSourceStop(src);
                AL10.alSourcei(src, AL10.AL_BUFFER, 0);
                AL10.alDeleteSources(src);
            } catch (Throwable ignored) {}
        }
    }

    private static int ensureSource() {
        int src = sourceId;
        if (src == -1) {
            src = AL10.alGenSources();
            sourceId = src;
            AL10.alSourcef(src, AL10.AL_GAIN, volume);
        }
        return src;
    }

    private static void writeOpenAl(short[] samples, int offs, int len, int sampleRate) {
        if (stopRequested || samples == null || len <= 0) return;
        int src = ensureSource();
        int buf = AL10.alGenBuffers();

        ByteBuffer bb = ByteBuffer.allocateDirect(len * 2).order(ByteOrder.nativeOrder());
        for (int i = 0; i < len; i++) bb.putShort(samples[offs + i]);
        bb.flip();

        AL10.alBufferData(buf, AL10.AL_FORMAT_MONO16, bb, sampleRate);
        AL10.alSourceQueueBuffers(src, buf);

        int state = AL10.alGetSourcei(src, AL10.AL_SOURCE_STATE);
        if (!paused && state != AL10.AL_PLAYING) AL10.alSourcePlay(src);
        playing = true;

        int processed = AL10.alGetSourcei(src, AL10.AL_BUFFERS_PROCESSED);
        while (processed > 0) {
            int old = AL10.alSourceUnqueueBuffers(src);
            AL10.alDeleteBuffers(old);
            processed--;
        }
        try { Thread.sleep(8); } catch (InterruptedException ignored) {}
    }

    private static URLClassLoader getJLayerLoader() throws Exception {
        if (jlayerLoader != null) return jlayerLoader;
        File dir = new File(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().toFile(), "d1dat");
        if (!dir.exists()) dir.mkdirs();
        File jar = new File(dir, "jlayer-1.0.1.jar");
        if (!jar.exists()) {
            URL url = new URL("https://repo1.maven.org/maven2/javazoom/jlayer/1.0.1/jlayer-1.0.1.jar");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(7000); conn.setReadTimeout(7000);
            try (InputStream in = conn.getInputStream(); FileOutputStream out = new FileOutputStream(jar)) {
                byte[] buf = new byte[8192];
                int r;
                while ((r = in.read(buf)) > 0) out.write(buf, 0, r);
            }
        }
        jlayerLoader = new URLClassLoader(new URL[]{jar.toURI().toURL()}, MusicManager.class.getClassLoader());
        return jlayerLoader;
    }

    private static void runStream(String urlStr) {
        try {
            URLClassLoader loader = getJLayerLoader();
            Class<?> audioDeviceClass = loader.loadClass("javazoom.jl.player.AudioDevice");

            Object proxy = Proxy.newProxyInstance(loader, new Class<?>[]{audioDeviceClass}, (p, method, args) -> {
                String m = method.getName();
                if ("open".equals(m) || "close".equals(m) || "flush".equals(m)) return null;
                if ("isOpen".equals(m)) return !stopRequested;
                if ("getPosition".equals(m)) return 0;
                if ("write".equals(m)) {
                    short[] samples = (short[]) args[0];
                    int offs = (Integer) args[1];
                    int len = (Integer) args[2];
                    writeOpenAl(samples, offs, len, 44100);
                }
                return null;
            });

            URL u = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) u.openConnection();
            conn.setConnectTimeout(8000); conn.setReadTimeout(20000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            try (InputStream in = conn.getInputStream()) {
                Class<?> playerClass = loader.loadClass("javazoom.jl.player.Player");
                Constructor<?> ctor = playerClass.getConstructor(InputStream.class, audioDeviceClass);
                Object playerObj = ctor.newInstance(in, proxy);
                Method play = playerClass.getMethod("play");
                play.invoke(playerObj);
            }
        } catch (Throwable t) {
            CheatClient.sendNotification("Не удалось воспроизвести трек");
        } finally {
            playing = false;
        }
    }
                                    }
