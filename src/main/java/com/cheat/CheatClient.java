package com.cheat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class CheatClient implements ClientModInitializer {
    
    public static boolean watermarkEnabled = true;
    public static boolean autosprintEnabled = false; 
    public static boolean targetHudEnabled = true; 
    
    // Координаты
    public static int watermarkX = 5;
    public static int watermarkY = 5;
    public static int targetHudX = 10;
    public static int targetHudY = 50;
    
    // Данные для Target HUD
    public static LivingEntity targetEntity = null;
    public static long lastHitTime = 0;
    public static int hitTicks = 0; // Для покраснения мордочки

    private static KeyBinding guiKey;

    @Override
    public void onInitializeClient() {
        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cheatclient.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.cheatclient"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (guiKey.wasPressed()) {
                client.setScreen(new ConfigScreen());
            }

            if (autosprintEnabled && client.player != null && client.currentScreen == null) {
                if (client.options.forwardKey.isPressed()) client.player.setSprinting(true);
            }
            
            // Таймер покраснения мордочки
            if (hitTicks > 0) hitTicks--;
        });

        // Ловим удар по сущности
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (targetHudEnabled && entity instanceof LivingEntity livingEntity) {
                targetEntity = livingEntity;
                lastHitTime = System.currentTimeMillis();
                hitTicks = 10; // Мордочка будет красной 10 тиков (~0.5 сек)
            }
            return net.minecraft.util.ActionResult.PASS;
        });

        // Команды чата (.wm и .thud)
        ClientSendMessageEvents.ALLOW_CHAT.register((message) -> {
            if (message.startsWith(".wm ")) {
                String[] parts = message.split(" ");
                if (parts.length == 3) {
                    try {
                        watermarkX = Integer.parseInt(parts[1]);
                        watermarkY = Integer.parseInt(parts[2]);
                    } catch (Exception ignored) {}
                }
                return false; 
            }
            if (message.startsWith(".thud ")) {
                String[] parts = message.split(" ");
                if (parts.length == 3) {
                    try {
                        targetHudX = Integer.parseInt(parts[1]);
                        targetHudY = Integer.parseInt(parts[2]);
                    } catch (Exception ignored) {}
                }
                return false;
            }
            return true;
        });

        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;

            // Водяной знак
            if (watermarkEnabled) {
                String text1 = "Cheat Client";
                String text2 = "| " + client.getCurrentFps() + " FPS";
                int width = client.textRenderer.getWidth(text1) + client.textRenderer.getWidth(text2) + 15;
                drawContext.fill(watermarkX, watermarkY, watermarkX + width, watermarkY + 14, 0x90000000);
                drawContext.fill(watermarkX, watermarkY, watermarkX + 2, watermarkY + 14, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, text1, watermarkX + 6, watermarkY + 3, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, text2, watermarkX + 6 + client.textRenderer.getWidth(text1) + 4, watermarkY + 3, 0xFFFFFF);
            }

            // Target HUD
            if (targetHudEnabled && targetEntity != null && targetEntity.isAlive()) {
                long timeSince = System.currentTimeMillis() - lastHitTime;
                if (timeSince < 5000) { // Живет 5 секунд после удара
                    // Плавное исчезновение (альфа-канал)
                    float alpha = 1.0f - (timeSince / 5000.0f);
                    int bgAlpha = (int) (alpha * 120) << 24;
                    int borderAlpha = (int) (alpha * 255) << 24;
                    
                    int w = 120;
                    int h = 40;
                    
                    // Фон карточки (с имитацией закругленных углов)
                    drawContext.fill(targetHudX + 2, targetHudY, targetHudX + w - 2, targetHudY + h, bgAlpha | 0x151515);
                    drawContext.fill(targetHudX, targetHudY + 2, targetHudX + w, targetHudY + h - 2, bgAlpha | 0x151515);
                    // Обводка
                    drawContext.fill(targetHudX + 2, targetHudY, targetHudX + w - 2, targetHudY + 1, borderAlpha | 0x9B30FF);
                    drawContext.fill(targetHudX + 2, targetHudY + h - 1, targetHudX + w - 2, targetHudY + h, borderAlpha | 0x9B30FF);
                    
                    // Мордочка (Квадратик)
                    int faceColor = hitTicks > 0 ? 0xFFFF5555 : 0xFFAAAAAA; // Красный если ударили
                    drawContext.fill(targetHudX + 5, targetHudY + 5, targetHudX + 35, targetHudY + 35, faceColor);
                    
                    // Имя сущности
                    String name = targetEntity.getName().getString();
                    drawContext.drawTextWithShadow(client.textRenderer, name, targetHudX + 40, targetHudY + 6, 0xFFFFFF);
                    
                    // Полоска здоровья
                    float health = targetEntity.getHealth();
                    float maxHealth = targetEntity.getMaxHealth();
                    float hpRatio = Math.max(0, Math.min(1, health / maxHealth));
                    int hpWidth = (int) (70 * hpRatio);
                    
                    drawContext.fill(targetHudX + 40, targetHudY + 18, targetHudX + 110, targetHudY + 24, 0xFF333333); // Фон хп
                    drawContext.fill(targetHudX + 40, targetHudY + 18, targetHudX + 40 + hpWidth, targetHudY + 24, 0xFF00FF00); // Зеленое хп
                    
                    // Текст ХП и дистанции
                    String hpText = String.format("%.1f HP", health);
                    String distText = (int) client.player.distanceTo(targetEntity) + "m";
                    
                    drawContext.drawTextWithShadow(client.textRenderer, hpText, targetHudX + 40, targetHudY + 27, 0xFFFFFF);
                    drawContext.drawTextWithShadow(client.textRenderer, distText, targetHudX + 95, targetHudY + 27, 0xFFAAAAAA);
                } else {
                    targetEntity = null; // Сбрасываем, если время вышло
                }
            }
        });
    }
}
