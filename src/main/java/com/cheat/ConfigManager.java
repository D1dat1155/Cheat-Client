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
        data.freeCamEnabled = CheatClient.freeCamEnabled;
        data.freelookEnabled = CheatClient.freelookEnabled;

        data.swingAnimEnabled = CheatClient.swingAnimEnabled;
        data.swingAnimMode = CheatClient.swingAnimMode;
        data.swingAnimIntensity = CheatClient.swingAnimIntensity;
        data.swingHandRotX = CheatClient.swingHandRotX;
        data.swingHandRotY = CheatClient.swingHandRotY;
        data.swingHandRotZ = CheatClient.swingHandRotZ;

        data.swingPosEnabled = CheatClient.swingPosEnabled;
        data.swingPosX = CheatClient.swingPosX;
        data.swingPosY = CheatClient.swingPosY;
        data.swingPosZ = CheatClient.swingPosZ;
        data.swingRotX = CheatClient.swingRotX;
        data.swingRotY = CheatClient.swingRotY;
        data.swingRotZ = CheatClient.swingRotZ;

        data.customSkyEnabled = CheatClient.customSkyEnabled;
        data.skyAlpha = CheatClient.skyAlpha;

        data.worldTimeEnabled = CheatClient.worldTimeEnabled;
        data.worldTimeMode = CheatClient.worldTimeMode;
        data.hotbarHudEnabled = CheatClient.hotbarHudEnabled;

        data.hitParticlesEnabled = CheatClient.hitParticlesEnabled;
        data.hitParticleType = CheatClient.hitParticleType;
        data.hitParticleCount = CheatClient.hitParticleCount;

        data.handGlowEnabled = CheatClient.handGlowEnabled;
        data.handGlowColorIndex = CheatClient.handGlowColorIndex;
        data.handGlowIntensity = CheatClient.handGlowIntensity;

        data.tracersEnabled = CheatClient.tracersEnabled;
        data.tracersColorIndex = CheatClient.tracersColorIndex;
        data.tracersThickness = CheatClient.tracersThickness;
        data.tracersPlayersOnly = CheatClient.tracersPlayersOnly;

        data.deviceSpoofEnabled = CheatClient.deviceSpoofEnabled;
        data.deviceProfile = CheatClient.deviceProfile;
        data.fakeDeviceId = CheatClient.fakeDeviceId;
        data.spoofUserAgent = CheatClient.spoofUserAgent;

        data.menuAccentColor = CheatClient.menuAccentColor;
        data.menuGlowIntensity = CheatClient.menuGlowIntensity;
        data.menuBlurEnabled = CheatClient.menuBlurEnabled;
        data.menuLightTheme = CheatClient.menuLightTheme;

        data.itemDelayEnabled = CheatClient.itemDelayEnabled;
        data.itemDelayMs = CheatClient.itemDelayMs;
        data.itemDelayThrowablesOnly = CheatClient.itemDelayThrowablesOnly;
        data.cooldownHudEnabled = CheatClient.cooldownHudEnabled;
        data.cooldownHudShowName = CheatClient.cooldownHudShowName;
        data.cooldownHudX = CheatClient.cooldownHudX;
        data.cooldownHudY = CheatClient.cooldownHudY;

        data.potionHudEnabled = CheatClient.potionHudEnabled;
        data.potionHudShowTimer = CheatClient.potionHudShowTimer;
        data.potionHudX = CheatClient.potionHudX;
        data.potionHudY = CheatClient.potionHudY;

        data.gigaHatEnabled = CheatClient.gigaHatEnabled;
        data.gigaHatSize = CheatClient.gigaHatSize;
        data.gigaHatSpeed = CheatClient.gigaHatSpeed;

        data.jumpCircleEnabled = CheatClient.jumpCircleEnabled;
        data.jumpCircleTime = CheatClient.jumpCircleTime;
        data.jumpCircleRadius = CheatClient.jumpCircleRadius;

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
        data.noFriendDamageEnabled = CheatClient.noFriendDamageEnabled;
        data.teamCheckEnabled = CheatClient.teamCheckEnabled;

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
        data.blockOverlayEnabled = CheatClient.blockOverlayEnabled;
        data.autosprintEnabled = CheatClient.autosprintEnabled;
        data.targetHudEnabled = CheatClient.targetHudEnabled;

        data.watermarkX = CheatClient.watermarkX;
        data.watermarkY = CheatClient.watermarkY;
        data.targetHudX = CheatClient.targetHudX;
        data.targetHudY = CheatClient.targetHudY;
        data.arrayListX = CheatClient.arrayListX;
        data.arrayListY = CheatClient.arrayListY;
        data.keybindsX = CheatClient.keybindsX;
        data.keybindsY = CheatClient.keybindsY;
        data.positionX = CheatClient.positionX;
        data.positionY = CheatClient.positionY;
        data.armorX = CheatClient.armorX;
        data.armorY = CheatClient.armorY;
        data.compassX = CheatClient.compassX;
        data.compassY = CheatClient.compassY;
        data.musicHudEnabled = CheatClient.musicHudEnabled;
        data.musicHudX = CheatClient.musicHudX;
        data.musicHudY = CheatClient.musicHudY;

        data.bindKillAura = CheatClient.bindKillAura;
        data.bindScaffold = CheatClient.bindScaffold;
        data.bindAutoTotem = CheatClient.bindAutoTotem;
        data.bindFreeCam = CheatClient.bindFreeCam;
        data.bindFreelook = CheatClient.bindFreelook;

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
            CheatClient.freeCamEnabled = data.freeCamEnabled;
            CheatClient.freelookEnabled = data.freelookEnabled;

            CheatClient.swingAnimEnabled = data.swingAnimEnabled;
            CheatClient.swingAnimMode = data.swingAnimMode;
            CheatClient.swingAnimIntensity = data.swingAnimIntensity > 0 ? data.swingAnimIntensity : 1f;
            CheatClient.swingHandRotX = data.swingHandRotX;
            CheatClient.swingHandRotY = data.swingHandRotY;
            CheatClient.swingHandRotZ = data.swingHandRotZ;

            CheatClient.swingPosEnabled = data.swingPosEnabled;
            CheatClient.swingPosX = data.swingPosX;
            CheatClient.swingPosY = data.swingPosY;
            CheatClient.swingPosZ = data.swingPosZ;
            CheatClient.swingRotX = data.swingRotX;
            CheatClient.swingRotY = data.swingRotY;
            CheatClient.swingRotZ = data.swingRotZ;

            CheatClient.customSkyEnabled = data.customSkyEnabled;
            CheatClient.skyAlpha = data.skyAlpha > 0 ? data.skyAlpha : 0.35f;

            CheatClient.worldTimeEnabled = data.worldTimeEnabled;
            CheatClient.worldTimeMode = Math.max(0, Math.min(data.worldTimeMode, 4));
            CheatClient.hotbarHudEnabled = data.hotbarHudEnabled;

            CheatClient.hitParticlesEnabled = data.hitParticlesEnabled;
            CheatClient.hitParticleType = data.hitParticleType;
            CheatClient.hitParticleCount = Math.max(1, Math.min(data.hitParticleCount > 0 ? data.hitParticleCount : 5, 30));

            CheatClient.handGlowEnabled = data.handGlowEnabled;
            CheatClient.handGlowColorIndex = Math.max(0, Math.min(data.handGlowColorIndex, 5));
            CheatClient.handGlowIntensity = data.handGlowIntensity > 0 ? data.handGlowIntensity : 0.55f;

            CheatClient.tracersEnabled = data.tracersEnabled;
            CheatClient.tracersColorIndex = Math.max(0, Math.min(data.tracersColorIndex, 5));
            CheatClient.tracersThickness = Math.max(0.5f, Math.min(data.tracersThickness > 0 ? data.tracersThickness : 1.5f, 4.0f));
            CheatClient.tracersPlayersOnly = data.tracersPlayersOnly;

            CheatClient.deviceSpoofEnabled = data.deviceSpoofEnabled;
            CheatClient.deviceProfile = Math.max(0, Math.min(data.deviceProfile, 4));
            CheatClient.fakeDeviceId = data.fakeDeviceId == null ? "" : data.fakeDeviceId;
            CheatClient.spoofUserAgent = data.spoofUserAgent;
            CheatClient.applyDeviceSpoof();

            CheatClient.menuAccentColor = data.menuAccentColor != 0 ? data.menuAccentColor : 0xFFFFD700;
            CheatClient.menuGlowIntensity = data.menuGlowIntensity > 0 ? data.menuGlowIntensity : 0.75f;
            CheatClient.menuBlurEnabled = data.menuBlurEnabled;
            CheatClient.menuLightTheme = data.menuLightTheme;

            CheatClient.itemDelayEnabled = data.itemDelayEnabled;
            CheatClient.itemDelayMs = Math.max(50, Math.min(data.itemDelayMs > 0 ? data.itemDelayMs : 450, 2000));
            CheatClient.itemDelayThrowablesOnly = data.itemDelayThrowablesOnly;
            CheatClient.cooldownHudEnabled = data.cooldownHudEnabled;
            CheatClient.cooldownHudShowName = data.cooldownHudShowName;
            CheatClient.cooldownHudX = data.cooldownHudX;
            CheatClient.cooldownHudY = data.cooldownHudY;

            CheatClient.potionHudEnabled = data.potionHudEnabled;
            CheatClient.potionHudShowTimer = data.potionHudShowTimer;
            CheatClient.potionHudX = data.potionHudX;
            CheatClient.potionHudY = data.potionHudY;

            CheatClient.gigaHatEnabled = data.gigaHatEnabled;
            CheatClient.gigaHatSize = data.gigaHatSize > 0 ? data.gigaHatSize : 0.45f;
            CheatClient.gigaHatSpeed = data.gigaHatSpeed > 0 ? data.gigaHatSpeed : 1.0f;

            CheatClient.jumpCircleEnabled = data.jumpCircleEnabled;
            CheatClient.jumpCircleTime = Math.max(10, Math.min(data.jumpCircleTime > 0 ? data.jumpCircleTime : 20, 80));
            CheatClient.jumpCircleRadius = data.jumpCircleRadius > 0 ? data.jumpCircleRadius : 1.5f;

            CheatClient.viewModelEnabled = data.viewModelEnabled;
            CheatClient.viewModelX = data.viewModelX;
            CheatClient.viewModelY = data.viewModelY;
            CheatClient.viewModelZ = data.viewModelZ;
            CheatClient.viewModelDragX = data.viewModelDragX;
            CheatClient.viewModelDragY = data.viewModelDragY;

            CheatClient.worldParticlesEnabled = data.worldParticlesEnabled;
            CheatClient.worldParticleType = data.worldParticleType;

            CheatClient.worldSnowEnabled = data.worldSnowEnabled;
            CheatClient.snowRange = data.snowRange > 0 ? data.snowRange : 25f;
            CheatClient.snowCount = data.snowCount > 0 ? data.snowCount : 150;
            CheatClient.snowSize = data.snowSize > 0 ? data.snowSize : 2f;
            CheatClient.hitSoundEnabled = data.hitSoundEnabled;
            CheatClient.hitSoundType = data.hitSoundType;

            CheatClient.chestEspEnabled = data.chestEspEnabled;
            CheatClient.chestEspRange = data.chestEspRange > 0 ? data.chestEspRange : 32f;

            CheatClient.xrayEnabled = data.xrayEnabled;
            CheatClient.xrayRange = data.xrayRange > 0 ? data.xrayRange : 80f;
            CheatClient.showDiamond = data.showDiamond;
            CheatClient.showGold = data.showGold;
            CheatClient.showIron = data.showIron;
            CheatClient.showCoal = data.showCoal;
            CheatClient.showRedstone = data.showRedstone;
            CheatClient.showLapis = data.showLapis;
            CheatClient.showEmerald = data.showEmerald;
            CheatClient.showDebris = data.showDebris;

            CheatClient.killAuraEnabled = data.killAuraEnabled;
            CheatClient.killAuraRange = (data.killAuraRange >= 2.0f && data.killAuraRange <= 3.5f) ? data.killAuraRange : 2.8f;
            CheatClient.killAuraCps = Math.max(2, Math.min(data.killAuraCps > 0 ? data.killAuraCps : 5, 8));
            CheatClient.noFriendDamageEnabled = data.noFriendDamageEnabled;
            CheatClient.teamCheckEnabled = data.teamCheckEnabled;

            CheatClient.scaffoldEnabled = data.scaffoldEnabled;
            CheatClient.scaffoldMode = data.scaffoldMode;
            CheatClient.autoTotemEnabled = data.autoTotemEnabled;
            CheatClient.autoTotemHealth = data.autoTotemHealth > 0 ? data.autoTotemHealth : 10f;
            CheatClient.espEnabled = data.espEnabled;
            CheatClient.espMode = data.espMode;
            CheatClient.targetEspEnabled = data.targetEspEnabled;
            CheatClient.targetEspMode = data.targetEspMode;
            CheatClient.playerOutlineEnabled = data.playerOutlineEnabled;
            CheatClient.weatherEnabled = data.weatherEnabled;
            CheatClient.fogEnabled = data.fogEnabled;
            CheatClient.blockOverlayEnabled = data.blockOverlayEnabled;
            CheatClient.autosprintEnabled = data.autosprintEnabled;
            CheatClient.targetHudEnabled = data.targetHudEnabled;

            CheatClient.watermarkX = data.watermarkX;
            CheatClient.watermarkY = data.watermarkY;
            CheatClient.targetHudX = data.targetHudX;
            CheatClient.targetHudY = data.targetHudY;
            CheatClient.arrayListX = data.arrayListX;
            CheatClient.arrayListY = data.arrayListY;
            CheatClient.keybindsX = data.keybindsX;
            CheatClient.keybindsY = data.keybindsY;
            CheatClient.positionX = data.positionX;
            CheatClient.positionY = data.positionY;
            CheatClient.armorX = data.armorX;
            CheatClient.armorY = data.armorY;
            CheatClient.compassX = data.compassX;
            CheatClient.compassY = data.compassY > 0 ? data.compassY : 10;
            CheatClient.musicHudEnabled = data.musicHudEnabled;
            CheatClient.musicHudX = data.musicHudX;
            CheatClient.musicHudY = data.musicHudY;

            CheatClient.bindKillAura = data.bindKillAura;
            CheatClient.bindScaffold = data.bindScaffold;
            CheatClient.bindAutoTotem = data.bindAutoTotem;
            CheatClient.bindFreeCam = data.bindFreeCam;
            CheatClient.bindFreelook = data.bindFreelook;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class ConfigData {
        boolean watermarkEnabled, arrayListEnabled, keybindsHudEnabled, positionHudEnabled;
        boolean compassEnabled, armorHudEnabled, noFireEnabled;
        boolean freeCamEnabled, freelookEnabled;
        boolean swingAnimEnabled;
        int swingAnimMode;
        float swingAnimIntensity;
        float swingHandRotX, swingHandRotY, swingHandRotZ;
        boolean swingPosEnabled;
        float swingPosX, swingPosY, swingPosZ, swingRotX, swingRotY, swingRotZ;
        boolean customSkyEnabled;
        float skyAlpha;

        boolean worldTimeEnabled;
        int worldTimeMode;
        boolean hotbarHudEnabled = true;

        boolean hitParticlesEnabled;
        int hitParticleType;
        int hitParticleCount;

        boolean handGlowEnabled;
        int handGlowColorIndex;
        float handGlowIntensity;

        boolean tracersEnabled;
        int tracersColorIndex;
        float tracersThickness;
        boolean tracersPlayersOnly;

        boolean deviceSpoofEnabled;
        int deviceProfile;
        String fakeDeviceId;
        boolean spoofUserAgent;

        int menuAccentColor = 0xFFFFD700;
        float menuGlowIntensity = 0.75f;
        boolean menuBlurEnabled = false;
        boolean menuLightTheme = false;

        boolean itemDelayEnabled;
        int itemDelayMs = 450;
        boolean itemDelayThrowablesOnly = true;
        boolean cooldownHudEnabled = true;
        boolean cooldownHudShowName = true;
        int cooldownHudX = 10;
        int cooldownHudY = 420;

        boolean potionHudEnabled = true;
        boolean potionHudShowTimer = true;
        int potionHudX = 10;
        int potionHudY = 360;

        boolean gigaHatEnabled;
        float gigaHatSize;
        float gigaHatSpeed;
        boolean jumpCircleEnabled;
        int jumpCircleTime;
        float jumpCircleRadius;
        boolean viewModelEnabled;
        float viewModelX, viewModelY, viewModelZ;
        int viewModelDragX, viewModelDragY;
        boolean worldParticlesEnabled;
        int worldParticleType;
        boolean worldSnowEnabled;
        float snowRange;
        int snowCount;
        float snowSize;
        boolean hitSoundEnabled;
        int hitSoundType;
        boolean chestEspEnabled;
        float chestEspRange;
        boolean xrayEnabled;
        float xrayRange;
        boolean showDiamond, showGold, showIron, showCoal, showRedstone, showLapis, showEmerald, showDebris;
        boolean killAuraEnabled;
        float killAuraRange;
        int killAuraCps;
        boolean noFriendDamageEnabled, teamCheckEnabled;
        boolean scaffoldEnabled;
        int scaffoldMode;
        boolean autoTotemEnabled;
        float autoTotemHealth;
        boolean espEnabled;
        int espMode;
        boolean targetEspEnabled;
        int targetEspMode;
        boolean playerOutlineEnabled, weatherEnabled, fogEnabled;
        boolean blockOverlayEnabled, autosprintEnabled, targetHudEnabled;
        int watermarkX, watermarkY, targetHudX, targetHudY, arrayListX, arrayListY;
        int keybindsX, keybindsY, positionX, positionY, armorX, armorY, compassX, compassY;
        boolean musicHudEnabled = true;
        int musicHudX = 10;
        int musicHudY = 340;
        int bindKillAura, bindScaffold, bindAutoTotem, bindFreeCam, bindFreelook;
    }
}
