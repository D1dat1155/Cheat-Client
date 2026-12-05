package com.cheat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class CheatClient implements ClientModInitializer {
    
    public static boolean watermarkEnabled = true;
    private static KeyBinding guiKey;

    @Override
    public void onInitializeClient() {
        // Регистрация клавиши Right Shift для открытия меню
        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cheatclient.gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.cheatclient"
        ));

        // Слушатель нажатий клавиш
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (guiKey.wasPressed()) {
                client.setScreen(new ConfigScreen());
            }
        });

        // Отрисовка водяного знака (Watermark)
        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden || !watermarkEnabled) return;

            String text = "Cheat Client v1.0 | " + client.getCurrentFps() + " FPS";
            int color = 0xFF00FF; // Розовый цвет. Можешь поменять на 0x00FF00 (зеленый) или 0xFFFFFF (белый)
            
            int x = 5; 
            int y = 5; 

            drawContext.drawTextWithShadow(client.textRenderer, text, x, y, color);
        });
    }
}
