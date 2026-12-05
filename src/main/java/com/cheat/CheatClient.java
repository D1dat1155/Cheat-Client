package com.cheat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class CheatClient implements ClientModInitializer {
    
    public static boolean watermarkEnabled = true;
    // Координаты вотермарки
    public static int watermarkX = 5;
    public static int watermarkY = 5;
    
    private static KeyBinding guiKey;

    @Override
    public void onInitializeClient() {
        // Регистрация клавиши R
        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cheatclient.gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.cheatclient"
        ));

        // Слушатель нажатий клавиш
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (guiKey.wasPressed()) {
                client.setScreen(new ConfigScreen());
            }
        });

        // Перехватчик чата для команды .wm X Y
        ClientSendMessageEvents.ALLOW_CHAT.register((message) -> {
            if (message.startsWith(".wm ")) {
                String[] parts = message.split(" ");
                if (parts.length == 3) {
                    try {
                        watermarkX = Integer.parseInt(parts[1]);
                        watermarkY = Integer.parseInt(parts[2]);
                        if (MinecraftClient.getInstance().player != null) {
                            MinecraftClient.getInstance().player.sendMessage(Text.literal("§a[CheatClient] Вотермарка перемещена в X: " + watermarkX + ", Y: " + watermarkY), false);
                        }
                    } catch (NumberFormatException e) {
                        if (MinecraftClient.getInstance().player != null) {
                            MinecraftClient.getInstance().player.sendMessage(Text.literal("§c[CheatClient] Ошибка: используйте цифры! Пример: .wm 50 50"), false);
                        }
                    }
                } else {
                    if (MinecraftClient.getInstance().player != null) {
                        MinecraftClient.getInstance().player.sendMessage(Text.literal("§c[CheatClient] Формат: .wm <X> <Y>"), false);
                    }
                }
                return false; // Отменяет отправку команды на сервер
            }
            return true;
        });

        // Отрисовка водяного знака (Watermark)
        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden || !watermarkEnabled) return;

            // Красивый водяной знак
            String text1 = "Cheat Client";
            String text2 = "| " + client.getCurrentFps() + " FPS";

            // Фон под вотермарку
            int width = client.textRenderer.getWidth(text1) + client.textRenderer.getWidth(text2) + 15;
            drawContext.fill(watermarkX, watermarkY, watermarkX + width, watermarkY + 14, 0x90000000); // Полупрозрачный черный
            drawContext.fill(watermarkX, watermarkY, watermarkX + 2, watermarkY + 14, 0xFF9B30FF); // Фиолетовая полоска слева

            // Текст
            drawContext.drawTextWithShadow(client.textRenderer, text1, watermarkX + 6, watermarkY + 3, 0xFF9B30FF); // Фиолетовый
            drawContext.drawTextWithShadow(client.textRenderer, text2, watermarkX + 6 + client.textRenderer.getWidth(text1) + 4, watermarkY + 3, 0xFFFFFF); // Белый
        });
    }
}
