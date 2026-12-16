package com.cheat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "d1dat_client.json");

    public static void save() {
        ConfigData data = new ConfigData();
        data.watermarkEnabled = CheatClient.watermarkEnabled;
        data.arrayListEnabled = CheatClient.arrayListEnabled;
        data.keybindsHudEnabled = CheatClient.keybindsHudEnabled;
        data.positionHudEnabled = CheatClient.positionHudEnabled;
        data.compassEnabled = CheatClient.compassEnabled;
        data.armorHudEnabled = CheatClient.armorHudEnabled;
        data.noFireEnabled = CheatClient.noFireEnabled;

        data.viewModelEnabled = CheatClient.viewModelEnabled;
        data.viewModelX = CheatClient.viewModelX;
        data.viewModelY = CheatClient.viewModelY;
        data.viewModelZ = CheatClient.viewModelZ;
        data.viewModelDragX = CheatClient.viewModelDragX;
        data.viewModelDragY = CheatClient.viewModelDragY;

        data.worldParticlesEnabled = CheatClient.worldParticlesEnabled;
        data.worldParticleType = CheatClient.worldParticleType;

        data.worldSnowEnabled = CheatClient.worldSnowEnabled;
        data.snowRange = CheatClient.snowRange;
        data.snowCount = CheatClient.snowCount;
        data.snowSize = CheatClient.snowSize;
        data.hitSoundEnabled = CheatClient.hitSoundEnabled;
        data.hitSoundType = CheatClient.hitSoundType;

        data.chestEspEnabled = CheatClient.chestEspEnabled;
        data.chestEspRange = CheatClient.chestEspRange;

        data.xrayEnabled = CheatClient.xrayEnabled;
        data.xrayRange = CheatClient.xrayRange;
        data.showDiamond = CheatClient.showDiamond;
        data.showGold = CheatClient.showGold;
        data.showIron = CheatClient.showIron;
        data.showCoal = CheatClient.showCoal;
        data.showRedstone = CheatClient.showRedstone;
        data.showLapis = CheatClient.showLapis;
        data.showEmerald = CheatClient.showEmerald;
        data.showDebris = CheatClient.showDebris;

        data.killAuraEnabled = CheatClient.killAuraEnabled;
        data.killAuraRange = CheatClient.killAuraRange;
        data.killAuraCps = CheatClient.killAuraCps;
        data.scaffoldEnabled = CheatClient.scaffoldEnabled;
        data.scaffoldMode = CheatClient.scaffoldMode;
        data.autoTotemEnabled = CheatClient.autoTotemEnabled;
        data.autoTotemHealth = CheatClient.autoTotemHealth;
        data.espEnabled = CheatClient.espEnabled;
        data.espMode = CheatClient.espMode;
        data.targetEspEnabled = CheatClient.targetEspEnabled;
        data.targetEspMode = CheatClient.targetEspMode;
        data.playerOutlineEnabled = CheatClient.playerOutlineEnabled;
        data.weatherEnabled = CheatClient.weatherEnabled;
        data.fogEnabled = CheatClient.fogEnabled;
        data.gigaHatEnabled = CheatClient.gigaHatEnabled;
        data.blockOverlayEnabled = CheatClient.blockOverlayEnabled;
        data.jumpCircleEnabled = CheatClient.jumpCircleEnabled;
        data.autosprintEnabled = CheatClient.autosprintEnabled;
        data.targetHudEnabled = CheatClient.targetHudEnabled;

        data.watermarkX = CheatClient.watermarkX; data.watermarkY = CheatClient.watermarkY;
        data.targetHudX = CheatClient.targetHudX; data.targetHudY = CheatClient.targetHudY;
        data.arrayListX = CheatClient.arrayListX; data.arrayListY = CheatClient.arrayListY;
        data.keybindsX = CheatClient.keybindsX; data.keybindsY = CheatClient.keybindsY;
        data.positionX = CheatClient.positionX; data.positionY = CheatClient.positionY;
        data.armorX = CheatClient.armorX; data.armorY = CheatClient.armorY;
        data.compassX = CheatClient.compassX; data.compassY = CheatClient.compassY;

        data.bindKillAura = CheatClient.bindKillAura;
        data.bindScaffold = CheatClient.bindScaffold;
        data.bindAutoTotem = CheatClient.bindAutoTotem;

        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(data, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void load() {
        if (!CONFIG_FILE.exists()) return;
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            ConfigData data = GSON.fromJson(reader, ConfigData.class);
            if (data == null) return;

            CheatClient.watermarkEnabled = data.watermarkEnabled;
            CheatClient.arrayListEnabled = data.arrayListEnabled;
            CheatClient.keybindsHudEnabled = data.keybindsHudEnabled;
            CheatClient.positionHudEnabled = data.positionHudEnabled;
            CheatClient.compassEnabled = data.compassEnabled;
            CheatClient.armorHudEnabled = data.armorHudEnabled;
            CheatClient.noFireEnabled = data.noFireEnabled;

            CheatClient.viewModelEnabled = data.viewModelEnabled;
            CheatClient.viewModelX = data.viewModelX;
            CheatClient.viewModelY = data.viewModelY;
            CheatClient.viewModelZ = data.viewModelZ;
            CheatClient.viewModelDragX = data.viewModelDragX;
            CheatClient.viewModelDragY = data.viewModelDragY;

            CheatClient.worldParticlesEnabled = data.worldParticlesEnabled;
            CheatClient.worldParticleType = data.worldParticleType;

            CheatClient.worldSnowEnabled = data.worldSnowEnabled;
            CheatClient.snowRange = data.snowRange;
            CheatClient.snowCount = data.snowCount;
            CheatClient.snowSize = data.snowSize;

            if (CheatClient.snowRange <= 0f) CheatClient.snowRange = 25.0f;
            if (CheatClient.snowCount <= 0) CheatClient.snowCount = 150;
            if (CheatClient.snowSize <= 0f) CheatClient.snowSize = 2.0f;

            CheatClient.hitSoundEnabled = data.hitSoundEnabled;
            CheatClient.hitSoundType = data.hitSoundType;

            CheatClient.chestEspEnabled = data.chestEspEnabled;
            CheatClient.chestEspRange = data.chestEspRange;

            CheatClient.xrayEnabled = data.xrayEnabled;
            CheatClient.xrayRange = data.xrayRange;
            CheatClient.showDiamond = data.showDiamond;
            CheatClient.showGold = data.showGold;
            CheatClient.showIron = data.showIron;
            CheatClient.showCoal = data.showCoal;
            CheatClient.showRedstone = data.showRedstone;
            CheatClient.showLapis = data.showLapis;
            CheatClient.showEmerald = data.showEmerald;
            CheatClient.showDebris = data.showDebris;

            CheatClient.killAuraEnabled = data.killAuraEnabled;
            CheatClient.killAuraRange = data.killAuraRange;
            CheatClient.killAuraCps = data.killAuraCps;
            CheatClient.scaffoldEnabled = data.scaffoldEnabled;
            CheatClient.scaffoldMode = data.scaffoldMode;
            CheatClient.autoTotemEnabled = data.autoTotemEnabled;
            CheatClient.autoTotemHealth = data.autoTotemHealth;
            CheatClient.espEnabled = data.espEnabled;
            CheatClient.espMode = data.espMode;
            CheatClient.targetEspEnabled = data.targetEspEnabled;
            CheatClient.targetEspMode = data.targetEspMode;
            CheatClient.playerOutlineEnabled = data.playerOutlineEnabled;
            CheatClient.weatherEnabled = data.weatherEnabled;
            CheatClient.fogEnabled = data.fogEnabled;
            CheatClient.gigaHatEnabled = data.gigaHatEnabled;
            CheatClient.blockOverlayEnabled = data.blockOverlayEnabled;
            CheatClient.jumpCircleEnabled = data.jumpCircleEnabled;
            CheatClient.autosprintEnabled = data.autosprintEnabled;
            CheatClient.targetHudEnabled = data.targetHudEnabled;

            CheatClient.watermarkX = data.watermarkX; CheatClient.watermarkY = data.watermarkY;
            CheatClient.targetHudX = data.targetHudX; CheatClient.targetHudY = data.targetHudY;
            CheatClient.arrayListX = data.arrayListX; CheatClient.arrayListY = data.arrayListY;
            CheatClient.keybindsX = data.keybindsX; CheatClient.keybindsY = data.keybindsY;
            CheatClient.positionX = data.positionX; CheatClient.positionY = data.positionY;
            CheatClient.armorX = data.armorX; CheatClient.armorY = data.armorY;
            CheatClient.compassX = data.compassX; CheatClient.compassY = (data.compassY > 0 ? data.compassY : 10);
            if (CheatClient.compassX < -1) CheatClient.compassX = -1;

            CheatClient.bindKillAura = data.bindKillAura;
            CheatClient.bindScaffold = data.bindScaffold;
            CheatClient.bindAutoTotem = data.bindAutoTotem;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class ConfigData {
        boolean watermarkEnabled; boolean arrayListEnabled; boolean keybindsHudEnabled;
        boolean positionHudEnabled; boolean compassEnabled; boolean armorHudEnabled;
        boolean noFireEnabled;

        boolean viewModelEnabled; float viewModelX, viewModelY, viewModelZ;
        int viewModelDragX, viewModelDragY;

        boolean worldParticlesEnabled; int worldParticleType;

        boolean worldSnowEnabled; float snowRange; int snowCount; float snowSize;
        boolean hitSoundEnabled; int hitSoundType;

        boolean chestEspEnabled; float chestEspRange;

        boolean xrayEnabled; float xrayRange;
        boolean showDiamond, showGold, showIron, showCoal, showRedstone, showLapis, showEmerald, showDebris;

        boolean killAuraEnabled; float killAuraRange; int killAuraCps;
        boolean scaffoldEnabled; int scaffoldMode;
        boolean autoTotemEnabled; float autoTotemHealth;
        boolean espEnabled; int espMode;
        boolean targetEspEnabled; int targetEspMode;
        boolean playerOutlineEnabled;
        boolean weatherEnabled; boolean fogEnabled;
        boolean gigaHatEnabled; boolean blockOverlayEnabled;
        boolean jumpCircleEnabled; boolean autosprintEnabled; boolean targetHudEnabled;

        int watermarkX, watermarkY;
        int targetHudX, targetHudY;
        int arrayListX, arrayListY;
        int keybindsX, keybindsY;
        int positionX, positionY;
        int armorX, armorY;
        int compassX = -1, compassY = 10;

        int bindKillAura, bindScaffold, bindAutoTotem;
    }
}
