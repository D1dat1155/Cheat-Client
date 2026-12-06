package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class HudRenderer {
    public static void register() {
        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.options.hudHidden || client.player == null) return;

            // 1. Рисуем Вотермарку
            if (AutoRunMod.isWatermarkEnabled) {
                context.drawTextWithShadow(client.textRenderer, "§bGravity §fClient §7| §a" + client.getCurrentFps() + " FPS", AutoRunMod.watermarkX, AutoRunMod.watermarkY, 0xFFFFFFFF);
            }

            // 2. Рисуем Array List (Список модулей)
            int y = AutoRunMod.arrayListY;
            // Тут мы выводим только включенные модули
            if (AutoRunMod.isAimBotEnabled) { context.drawTextWithShadow(client.textRenderer, "§fAimBot", AutoRunMod.arrayListX, y, 0xFF00FFFF); y += 12; }
            if (AutoRunMod.isEspEnabled) { context.drawTextWithShadow(client.textRenderer, "§fESP", AutoRunMod.arrayListX, y, 0xFF00FFFF); y += 12; }
            if (AutoRunMod.isXRayEnabled) { context.drawTextWithShadow(client.textRenderer, "§fX-Ray", AutoRunMod.arrayListX, y, 0xFF00FFFF); y += 12; }
            if (AutoRunMod.isSprintEnabled) { context.drawTextWithShadow(client.textRenderer, "§fSprint", AutoRunMod.arrayListX, y, 0xFF00FFFF); y += 12; }
            if (AutoRunMod.isFlyEnabled) { context.drawTextWithShadow(client.textRenderer, "§fFly", AutoRunMod.arrayListX, y, 0xFF00FFFF); y += 12; }
            if (AutoRunMod.isScaffoldEnabled) { context.drawTextWithShadow(client.textRenderer, "§fScaffold", AutoRunMod.arrayListX, y, 0xFF00FFFF); y += 12; }
            
            // 3. Target HUD (рисуем только если есть цель)
            if (AutoRunMod.isTargetHudEnabled) {
                // Здесь логика определения цели (для примера рисуем заглушку, если кто-то есть рядом)
                context.fill(AutoRunMod.hudX, AutoRunMod.hudY, AutoRunMod.hudX + 120, AutoRunMod.hudY + 40, 0xB0000000);
                context.drawTextWithShadow(client.textRenderer, "§cTarget", AutoRunMod.hudX + 10, AutoRunMod.hudY + 10, 0xFFFFFFFF);
                context.fill(AutoRunMod.hudX + 10, AutoRunMod.hudY + 25, AutoRunMod.hudX + 110, AutoRunMod.hudY + 30, 0xFF550000);
                context.fill(AutoRunMod.hudX + 10, AutoRunMod.hudY + 25, AutoRunMod.hudX + 80, AutoRunMod.hudY + 30, 0xFF55FF55);
            }
        });
    }
}
