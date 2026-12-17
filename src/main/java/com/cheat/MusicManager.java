package com.cheat;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;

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
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MusicManager {

    public static class Track {
        public final String title, artist, url;
        public final boolean needsResolve;

        public Track(String title, String artist, String url, boolean needsResolve) {
            this.title = title; this.artist = artist; this.url = url; this.needsResolve = needsResolve;
        }
    }

    private static final List<Track> results = new ArrayList<>();
    private static volatile int currentIndex = -1;
    private static volatile boolean loading = false;
    private static volatile boolean playing = false;
    private static volatile boolean paused = false;
    private static volatile String currentName = "Ничего не играет";
    private static volatile float volume = 0.7f;

    private static volatile int sourceId = 0;
    private static volatile Thread playThread = null;
    private static volatile boolean stopRequested = false;
    private static URLClassLoader jlayerLoader = null;
    private static volatile String scClientId = null;
    private static volatile long trackStart = 0;

    private static final String[] SC_CLIENT_IDS = {
            "a3e059563d7fd3372b504847a8faa448",
            "iZIs9mchVcX5lhVRyQGGH90KDRUzR9tY",
            "02gUJC0hH2ct1EGOcYXQIzRFU91c72Ea",
            "YUKXc5GqnFOcEoc2fZn5RjHqj2Pci8vA"
    };

    public static List<Track> getResults() { return results; }
    public static boolean isLoading() { return loading; }
    public static boolean isPlaying() { return playing && !paused; }
    public static boolean isPaused() { return paused; }
    public static String getCurrentName() { return currentName; }
    public static float getVolume() { return volume; }
    public static boolean hasTrack() { return currentIndex >= 0 && currentIndex < results.size(); }

    public static float getProgress() {
        if (!hasTrack() || (!playing && !paused)) return 0f;
        long elapsed = System.currentTimeMillis() - trackStart;
        return Math.min(1f, elapsed / 120000f);
    }

    public static void setVolume(float v) {
        volume = Math.max(0f, Math.min(1f, v));
        int src = sourceId;
        if (src != 0) {
            try { AL10.alSourcef(src, AL10.AL_GAIN, volume); } catch (Throwable ignored) {}
        }
    }

    public static void loadDabbackwood() {
        if (loading) return;
        loading = true;
        results.clear();

        new Thread(() -> {
            try {
                List<Track> found = new ArrayList<>();
                addPreset(found, "dabbackwood кошмары hoodtrey volhey Alex Ricellow", "кошмар");
                addPreset(found, "dabbackwood Причины", "причин");
                addPreset(found, "dabbackwood ghostbless", "ghost");
                addPreset(found, "dabbackwood кошмары", "кошмар");
                addPreset(found, "dabbackwood", null);

                if (found.isEmpty()) {
                    addDeezerPreset(found, "dabbackwood кошмары", "кошмар");
                    addDeezerPreset(found, "dabbackwood Причины", "причин");
                    addDeezerPreset(found, "dabbackwood ghostbless", "ghost");
                }

                Set<String> seen = new HashSet<>();
                for (Track t : found) {
                    String key = (t.title + "|" + t.artist).toLowerCase();
                    if (seen.add(key)) results.add(t);
                    if (results.size() >= 15) break;
                }

                if (results.isEmpty()) {
                    CheatClient.sendNotification("Треки dabbackwood не найдены (Wi-Fi/VPN)");
                }
            } catch (Throwable t) {
                CheatClient.sendNotification("Ошибка загрузки dabbackwood");
            } finally {
                loading = false;
            }
        }, "D1dat-Presets").start();
    }

    public static void searchMusic(String query) {
        if (loading) return;
        if (query == null || query.trim().isEmpty()) {
            loadDabbackwood();
            return;
        }

        loading = true;
        results.clear();
        final String q = query.trim();

        new Thread(() -> {
            try {
                String low = q.toLowerCase();
                boolean dab = low.contains("dabbackwood") || low.contains("кошмар")
                        || low.contains("причин") || low.contains("ghostbless");

                List<Track> found = new ArrayList<>();

                if (dab) {
                    String must = low.contains("кошмар") ? "кошмар"
                            : low.contains("причин") ? "причин"
                            : low.contains("ghost") ? "ghost" : null;
                    addPreset(found, low.contains("dabbackwood") ? q : ("dabbackwood " + q), must);
                }
                addPreset(found, q, null);

                if (found.isEmpty()) {
                    addDeezerPreset(found, dab ? ("dabbackwood " + q) : q, null);
                }

                Set<String> seen = new HashSet<>();
                for (Track t : found) {
                    String key = (t.title + "|" + t.artist).toLowerCase();
                    if (seen.add(key)) results.add(t);
                    if (results.size() >= 15) break;
                }

                if (results.isEmpty()) {
                    CheatClient.sendNotification("Музыка не найдена");
                }
            } catch (Throwable t) {
                CheatClient.sendNotification("Ошибка поиска музыки");
            } finally {
                loading = false;
            }
        }, "D1dat-Search").start();
    }

    private static void addPreset(List<Track> out, String q, String mustContain) {
        try {
            for (Track t : searchSoundCloud(q, 6)) {
                if (mustContain == null || (t.title + " " + t.artist).toLowerCase().contains(mustContain)) {
                    out.add(t);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void addDeezerPreset(List<Track> out, String q, String mustContain) {
        try {
            for (Track t : searchDeezer(q, 6)) {
                if (mustContain == null || (t.title + " " + t.artist).toLowerCase().contains(mustContain)) {
                    out.add(t);
                }
            }
        } catch (Throwable ignored) {}
    }

    // --- SOUNDCLOUD ---
    private static String getScClientId() {
        if (scClientId != null) return scClientId;
        for (String id : SC_CLIENT_IDS) {
            try {
                URL url = new URL("https://api-v2.soundcloud.com/search/tracks?q=test&client_id=" + id + "&limit=1");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(5000); conn.setReadTimeout(5000);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                if (conn.getResponseCode() == 200) {
                    scClientId = id;
                    return id;
                }
            } catch (Throwable ignored) {}
        }
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL("https://soundcloud.com/").openConnection();
            conn.setConnectTimeout(6000); conn.setReadTimeout(6000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            String html;
            try (InputStream in = conn.getInputStream()) { html = new String(in.readAllBytes(), StandardCharsets.UTF_8); }
            Matcher scriptMatcher = Pattern.compile("src=\"(https://a-v2\\.sndcdn\\.com/assets/[^\"]+\\.js)\"").matcher(html);
            while (scriptMatcher.find()) {
                try {
                    HttpURLConnection c2 = (HttpURLConnection) new URL(scriptMatcher.group(1)).openConnection();
                    c2.setConnectTimeout(6000); c2.setReadTimeout(6000);
                    c2.setRequestProperty("User-Agent", "Mozilla/5.0");
                    String js;
                    try (InputStream in2 = c2.getInputStream()) { js = new String(in2.readAllBytes(), StandardCharsets.UTF_8); }
                    Matcher idM = Pattern.compile("client_id:\"([a-zA-Z0-9]{32})\"").matcher(js);
                    if (idM.find()) { scClientId = idM.group(1); return scClientId; }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static List<Track> searchSoundCloud(String query, int limit) {
        List<Track> list = new ArrayList<>();
        String cid = getScClientId();
        if (cid == null) return list;
        try {
            String api = "https://api-v2.soundcloud.com/search/tracks?q="
                    + URLEncoder.encode(query, StandardCharsets.UTF_8)
                    + "&client_id=" + cid + "&limit=" + limit;
            HttpURLConnection conn = (HttpURLConnection) new URL(api).openConnection();
            conn.setConnectTimeout(6000); conn.setReadTimeout(6000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            try (InputStream in = conn.getInputStream()) {
                String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                JsonArray arr = root.getAsJsonArray("collection");
                if (arr == null) return list;

                for (JsonElement el : arr) {
                    if (!el.isJsonObject()) continue;
                    JsonObject obj = el.getAsJsonObject();
                    if (obj.has("streamable") && !obj.get("streamable").getAsBoolean()) continue;

                    String title = obj.has("title") ? obj.get("title").getAsString() : "Unknown";
                    String artist = "";
                    if (obj.has("user") && obj.get("user").isJsonObject()) {
                        JsonObject u = obj.getAsJsonObject("user");
                        if (u.has("username")) artist = u.get("username").getAsString();
                    }

                    String trackAuth = "";
                    if (obj.has("track_authorization") && !obj.get("track_authorization").isJsonNull()) {
                        trackAuth = obj.get("track_authorization").getAsString();
                    }

                    if (obj.has("media") && obj.get("media").isJsonObject()) {
                        JsonObject media = obj.getAsJsonObject("media");
                        if (media.has("transcodings") && media.get("transcodings").isJsonArray()) {
                            for (JsonElement te : media.getAsJsonArray("transcodings")) {
                                if (!te.isJsonObject()) continue;
                                JsonObject tObj = te.getAsJsonObject();
                                if (!tObj.has("url") || !tObj.has("format")) continue;
                                JsonObject fmt = tObj.getAsJsonObject("format");
                                String protocol = fmt.has("protocol") ? fmt.get("protocol").getAsString() : "";
                                String mime = fmt.has("mime_type") ? fmt.get("mime_type").getAsString() : "";
                                if ("progressive".equals(protocol) && mime.contains("mpeg")) {
                                    String resolve = tObj.get("url").getAsString() + "?client_id=" + cid;
                                    if (!trackAuth.isEmpty()) {
                                        resolve += "&track_authorization=" + URLEncoder.encode(trackAuth, StandardCharsets.UTF_8);
                                    }
                                    list.add(new Track(title, artist, resolve, true));
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return list;
    }

    private static String resolveTrackUrl(Track t) throws Exception {
        if (!t.needsResolve) return t.url;
        HttpURLConnection conn = (HttpURLConnection) new URL(t.url).openConnection();
        conn.setConnectTimeout(7000); conn.setReadTimeout(7000);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");
        try (InputStream in = conn.getInputStream()) {
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            if (root.has("url")) return root.get("url").getAsString();
        }
        throw new Exception("No stream url");
    }

    // --- DEEZER ---
    private static List<Track> searchDeezer(String query, int limit) {
        List<Track> list = new ArrayList<>();
        try {
            String enc = URLEncoder.encode(query, StandardCharsets.UTF_8);
            String api = "https://api.deezer.com/search?q=" + enc + "&limit=" + (limit + 5);
            HttpURLConnection conn = (HttpURLConnection) new URL(api).openConnection();
            conn.setConnectTimeout(7000); conn.setReadTimeout(7000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            try (InputStream in = conn.getInputStream()) {
                String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                JsonArray arr = root.getAsJsonArray("data");
                if (arr == null) return list;

                for (JsonElement el : arr) {
                    if (list.size() >= limit) break;
                    if (!el.isJsonObject()) continue;
                    JsonObject obj = el.getAsJsonObject();
                    if (obj.has("duration") && obj.get("duration").getAsInt() < 20) continue;
                    if (!obj.has("preview") || obj.get("preview").isJsonNull()) continue;
                    String url = obj.get("preview").getAsString();
                    if (url == null || url.isEmpty()) continue;

                    String title = obj.has("title") ? obj.get("title").getAsString() : "Unknown";
                    String artist = "";
                    if (obj.has("artist") && obj.get("artist").isJsonObject()) {
                        JsonObject art = obj.getAsJsonObject("artist");
                        if (art.has("name")) artist = art.get("name").getAsString();
                    }
                    list.add(new Track(title, artist, url, false));
                }
            }
        } catch (Throwable ignored) {}
        return list;
    }

    public static void playTrack(int index) {
        if (index < 0 || index >= results.size()) return;
        Track tr = results.get(index);
        stop();
        stopRequested = false;
        paused = false;
        currentIndex = index;
        currentName = tr.title + " - " + tr.artist;
        trackStart = System.currentTimeMillis();

        playThread = new Thread(() -> {
            try {
                String realUrl = resolveTrackUrl(tr);
                runStream(realUrl);
            } catch (Throwable t) {
                CheatClient.sendNotification("Не удалось включить трек");
                playing = false;
            }
        }, "D1dat-Play");
        playThread.setDaemon(true);
        playThread.start();
    }

    public static void playCurrent() {
        if (hasTrack()) playTrack(currentIndex);
    }

    public static void togglePause() {
        if (!playing) {
            if (hasTrack() && !paused) playTrack(currentIndex);
            else if (paused) {
                paused = false;
                int src = sourceId;
                if (src != 0) {
                    try { AL10.alSourcePlay(src); } catch (Throwable ignored) {}
                }
            }
            return;
        }
        paused = !paused;
        int src = sourceId;
        if (src != 0) {
            try {
                if (paused) AL10.alSourcePause(src);
                else AL10.alSourcePlay(src);
            } catch (Throwable ignored) {}
        }
    }

    public static void nextTrack() {
        if (results.isEmpty()) return;
        int n = currentIndex + 1;
        if (n >= results.size()) n = 0;
        playTrack(n);
    }

    public static void prevTrack() {
        if (results.isEmpty()) return;
        int n = currentIndex - 1;
        if (n < 0) n = results.size() - 1;
        playTrack(n);
    }

    public static void stop() {
        stopRequested = true;
        playing = false;
        paused = false;
        Thread t = playThread;
        playThread = null;
        if (t != null) { try { t.interrupt(); } catch (Throwable ignored) {} }
    }

    private static int ensureSource() {
        int src = sourceId;
        if (src == 0) {
            src = AL10.alGenSources();
            sourceId = src;
            if (src != 0) {
                AL10.alSourcei(src, AL10.AL_SOURCE_RELATIVE, AL10.AL_TRUE);
                AL10.alSource3f(src, AL10.AL_POSITION, 0f, 0f, 0f);
                AL10.alSourcef(src, AL10.AL_ROLLOFF_FACTOR, 0f);
                AL10.alSourcef(src, AL10.AL_GAIN, volume);
            }
        }
        return src;
    }

    private static void writeOpenAl(short[] samples, int offs, int len, int sampleRate) {
        if (stopRequested || samples == null || len <= 0) return;
        while (paused && !stopRequested) {
            try { Thread.sleep(40); } catch (InterruptedException ignored) {}
        }
        if (stopRequested) return;

        int src = ensureSource();
        if (src == 0) return;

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
                byte[] buf = new byte[8192]; int r;
                while ((r = in.read(buf)) > 0) out.write(buf, 0, r);
            }
        }
        jlayerLoader = new URLClassLoader(new URL[]{jar.toURI().toURL()}, MusicManager.class.getClassLoader());
        return jlayerLoader;
    }

    private static void runStream(String urlStr) {
        long oldCtx = 0, ownCtx = 0, ownDev = 0;
        try {
            try { oldCtx = ALC10.alcGetCurrentContext(); } catch (Throwable ignored) {}
            if (oldCtx == 0) {
                ownDev = ALC10.alcOpenDevice((CharSequence) null);
                if (ownDev != 0) {
                    ownCtx = ALC10.alcCreateContext(ownDev, (IntBuffer) null);
                    if (ownCtx != 0) ALC10.alcMakeContextCurrent(ownCtx);
                }
            }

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
                    return len;
                }
                return null;
            });

            URL u = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) u.openConnection();
            conn.setConnectTimeout(8000); conn.setReadTimeout(20000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setRequestProperty("Accept", "audio/mpeg, */*");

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
            int src = sourceId; sourceId = 0;
            if (src != 0) {
                try {
                    AL10.alSourceStop(src);
                    int q = AL10.alGetSourcei(src, AL10.AL_BUFFERS_QUEUED);
                    while (q-- > 0) { int b = AL10.alSourceUnqueueBuffers(src); AL10.alDeleteBuffers(b); }
                    AL10.alDeleteSources(src);
                } catch (Throwable ignored) {}
            }
            if (ownCtx != 0) {
                try { ALC10.alcMakeContextCurrent(oldCtx); ALC10.alcDestroyContext(ownCtx); } catch (Throwable ignored) {}
            }
            if (ownDev != 0) { try { ALC10.alcCloseDevice(ownDev); } catch (Throwable ignored) {} }
            playing = false;
        }
    }
            }
