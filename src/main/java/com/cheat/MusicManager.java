package com.cheat;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.lwjgl.openal.AL10;

import java.io.ByteArrayOutputStream;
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

    public static class Station {
        public final String name;
        public final String url;
        public final boolean builtin;
        public Station(String name, String url, boolean builtin) {
            this.name = name;
            this.url = url;
            this.builtin = builtin;
        }
    }

    private static final List<Station> results = new ArrayList<>();
    private static volatile boolean loading = false;
    private static volatile boolean playing = false;
    private static volatile boolean paused = false;
    private static volatile String currentName = "None";
    private static volatile float volume = 0.7f;

    private static volatile int sourceId = -1;
    private static volatile Thread playThread = null;
    private static volatile boolean stopRequested = false;
    private static volatile int builtinTrack = -1;

    private static URLClassLoader jlayerLoader = null;

    public static List<Station> getResults() { return results; }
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
        loading = true;
        results.clear();

        // Встроенные треки всегда сверху
        results.add(new Station("D1dat Synthwave (Built-in)", "builtin:0", true));
        results.add(new Station("D1dat Phonk (Built-in)", "builtin:1", true));
        results.add(new Station("D1dat Lo-Fi (Built-in)", "builtin:2", true));

        if (query == null || query.trim().isEmpty()) {
            loading = false;
            return;
        }

        String q = query.trim();
        if (q.startsWith("http://") || q.startsWith("https://")) {
            results.add(0, new Station(q, q, false));
            loading = false;
            return;
        }

        new Thread(() -> {
            try {
                String enc = URLEncoder.encode(q, StandardCharsets.UTF_8);
                String api = "https://de1.api.radio-browser.info/json/stations/search?limit=12&hidebroken=true&name=" + enc;
                HttpURLConnection conn = (HttpURLConnection) new URL(api).openConnection();
                conn.setConnectTimeout(4500);
                conn.setReadTimeout(4500);
                conn.setRequestProperty("User-Agent", "D1datClient/1.0");

                try (InputStream in = conn.getInputStream()) {
                    String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    JsonElement root = JsonParser.parseString(json);
                    if (root.isJsonArray()) {
                        JsonArray arr = root.getAsJsonArray();
                        for (JsonElement el : arr) {
                            if (!el.isJsonObject()) continue;
                            JsonObject obj = el.getAsJsonObject();
                            String name = obj.has("name") ? obj.get("name").getAsString() : "Station";
                            String url = obj.has("url_resolved") ? obj.get("url_resolved").getAsString() : "";
                            if (url.isEmpty() && obj.has("url")) url = obj.get("url").getAsString();
                            if (!url.isEmpty()) {
                                results.add(new Station(name, url, false));
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                loading = false;
            }
        }, "D1dat-MusicSearch").start();
    }

    public static void playStation(int index) {
        if (index < 0 || index >= results.size()) return;
        Station st = results.get(index);
        stop();
        stopRequested = false;
        paused = false;
        currentName = st.name;

        if (st.builtin) {
            int trackId = 0;
            try { trackId = Integer.parseInt(st.url.substring("builtin:".length())); } catch (Throwable ignored) {}
            builtinTrack = trackId;
            playThread = new Thread(MusicManager::runBuiltinSynth, "D1dat-MusicSynth");
            playThread.setDaemon(true);
            playThread.start();
        } else {
            builtinTrack = -1;
            playThread = new Thread(() -> runStream(st.url), "D1dat-MusicStream");
            playThread.setDaemon(true);
            playThread.start();
        }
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
        for (int i = 0; i < len; i++) {
            bb.putShort(samples[offs + i]);
        }
        bb.flip();

        AL10.alBufferData(buf, AL10.AL_FORMAT_MONO16, bb, sampleRate);
        AL10.alSourceQueueBuffers(src, buf);

        int state = AL10.alGetSourcei(src, AL10.AL_SOURCE_STATE);
        if (!paused && state != AL10.AL_PLAYING) {
            AL10.alSourcePlay(src);
        }
        playing = true;

        // Очистка проигранных буферов и лёгкий контроль очереди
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
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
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
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(15000);
            conn.setRequestProperty("User-Agent", "D1datClient/1.0");
            conn.setRequestProperty("Icy-MetaData", "0");

            try (InputStream in = conn.getInputStream()) {
                Class<?> playerClass = loader.loadClass("javazoom.jl.player.Player");
                Constructor<?> ctor = playerClass.getConstructor(InputStream.class, audioDeviceClass);
                Object playerObj = ctor.newInstance(in, proxy);
                Method play = playerClass.getMethod("play");
                play.invoke(playerObj);
            }
        } catch (Throwable t) {
            if (!stopRequested) {
                CheatClient.sendNotification("Поток не поддерживается, вкл. встроенный трек");
                playStation(0);
            }
        } finally {
            playing = false;
        }
    }

    private static void runBuiltinSynth() {
        int track = builtinTrack;
        int sampleRate = 44100;
        double t = 0;
        short[] chunk = new short[4096];

        try {
            while (!stopRequested && !Thread.currentThread().isInterrupted()) {
                for (int i = 0; i < chunk.length; i++) {
                    double time = t / sampleRate;
                    double sample = 0;

                    if (track == 0) { // Synthwave
                        double bass = Math.sin(2 * Math.PI * (55.0 * Math.pow(2, ((int)(time * 2) % 4) / 12.0)) * time);
                        double lead = Math.sin(2 * Math.PI * 220.0 * time) * 0.3 + Math.sin(2 * Math.PI * 329.63 * time) * 0.15;
                        double pulse = (time % 0.5 < 0.08) ? Math.sin(2 * Math.PI * 60 * time) * 0.5 : 0;
                        sample = bass * 0.4 + lead * 0.25 + pulse;
                    } else if (track == 1) { // Phonk / Cowbell style
                        double bass = Math.sin(2 * Math.PI * 45.0 * time) * 0.5;
                        double cow = Math.sin(2 * Math.PI * 540.0 * time) * Math.exp(-((time % 0.35) * 10));
                        double hihat = (time % 0.25 < 0.02) ? (Math.random() * 2 - 1) * 0.15 : 0;
                        sample = bass + cow * 0.35 + hihat;
                    } else { // Lo-Fi Chill
                        double chord = (Math.sin(2 * Math.PI * 130.81 * time)
                                + Math.sin(2 * Math.PI * 164.81 * time)
                                + Math.sin(2 * Math.PI * 196.00 * time)) / 3.0;
                        sample = chord * 0.35;
                    }

                    sample *= volume;
                    int val = (int) (Math.max(-1.0, Math.min(1.0, sample)) * 16000);
                    chunk[i] = (short) val;
                    t++;
                }
                writeOpenAl(chunk, 0, chunk.length, sampleRate);
            }
        } catch (Throwable ignored) {}
    }
                                    }
