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
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.glfw.GLFW;

public class CheatClient implements ClientModInitializer {
    
    // Настройки
    public static boolean watermarkEnabled = true;
    public static boolean autosprintEnabled = false; 
    public static boolean targetHudEnabled = true; 
    public static boolean targetEspEnabled = true; 
    
    // Режим ESP: 0 - Духи, 1 - Маркер, 2 - Духи 2, 3 - Сканер
    public static int espMode = 0; 

    // Координаты
    public static int watermarkX = 5;
    public static int watermarkY = 5;
    public static int targetHudX = 10;
    public static int targetHudY = 50;
    
    // Данные для Target HUD
    public static LivingEntity targetEntity = null;
    public static long lastHitTime = 0;
    public static int hitTicks = 0;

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
            if (hitTicks > 0) hitTicks--;
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (targetHudEnabled && entity instanceof LivingEntity livingEntity) {
                targetEntity = livingEntity;
                lastHitTime = System.currentTimeMillis();
                hitTicks = 10;
            }
            return net.minecraft.util.ActionResult.PASS;
        });

        // Команды чата (.wm, .thud, .esp)
        ClientSendMessageEvents.ALLOW_CHAT.register((message) -> {
            if (message.startsWith(".wm ")) {
                String[] parts = message.split(" ");
                if (parts.length == 3) {
                    try { watermarkX = Integer.parseInt(parts[1]); watermarkY = Integer.parseInt(parts[2]); } catch (Exception ignored) {}
                }
                return false; 
            }
            if (message.startsWith(".thud ")) {
                String[] parts = message.split(" ");
                if (parts.length == 3) {
                    try { targetHudX = Integer.parseInt(parts[1]); targetHudY = Integer.parseInt(parts[2]); } catch (Exception ignored) {}
                }
                return false;
            }
            if (message.startsWith(".esp ")) {
                String[] parts = message.split(" ");
                if (parts.length == 2) {
                    try {
                        int mode = Integer.parseInt(parts[1]);
                        if (mode >= 0 && mode <= 3) espMode = mode;
                    } catch (Exception ignored) {}
                }
                return false;
            }
            return true;
        });

        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null || client.options.hudHidden) return;

            // --- ОТРИСОВКА TARGET ESP ---
            if (targetEspEnabled) {
                for (Entity entity : client.world.getEntities()) {
                    if (entity instanceof LivingEntity && entity != client.player && entity.isAlive()) {
                        double dist = client.player.distanceTo(entity);
                        if (dist > 128) continue; // Не рисуем слишком далеко

                        // Проекция 3D координат на 2D экран
                        float[] screenPos = project2D(entity.getPos(), client);
                        if (screenPos != null) {
                            float x = screenPos[0];
                            float y = screenPos[1];

                            if (espMode == 0) { // ДУХИ (3D-подобный бокс)
                                Box box = entity.getBoundingBox();
                                float[] min = project2D(new Vec3d(box.minX, box.minY, box.minZ), client);
                                float[] max = project2D(new Vec3d(box.maxX, box.maxY, box.maxZ), client);
                                if (min != null && max != null) {
                                    drawBox(drawContext, min[0], max[1], max[0] - min[0], min[1] - max[1], 0x60FF00FF, 0xFFFF00FF);
                                }
                            } else if (espMode == 1) { // МАРКЕР (Ромбик над головой)
                                drawDiamond(drawContext, x, y - 20, 4, 0xFFFF00FF);
                                drawContext.drawTextWithShadow(client.textRenderer, entity.getName().getString(), (int)x - 10, (int)y - 35, 0xFFFF00FF);
                            } else if (espMode == 2) { // ДУХИ 2 (Плоский бокс с хп)
                                float hp = ((LivingEntity)entity).getHealth() / ((LivingEntity)entity).getMaxHealth();
                                int w = 30;
                                int h = 40;
                                drawContext.fill((int)x - w/2, (int)y - h, (int)x + w/2, (int)y, 0x40151515);
                                drawContext.drawBorder((int)x - w/2, (int)y - h, w, h, 0xFFFF00FF);
                                // Полоска ХП
                                drawContext.fill((int)x - w/2, (int)y - 2, (int)x + w/2, (int)y, 0xFF333333);
                                drawContext.fill((int)x - w/2, (int)y - 2, (int)x - w/2 + (int)(w * hp), (int)y, 0xFF00FF00);
                            } else if (espMode == 3) { // СКАНЕР (Линии от низа экрана)
                                drawLine(drawContext, client.getWindow().getScaledWidth() / 2, client.getWindow().getScaledHeight(), (int)x, (int)y, 0x80FF00FF);
                            }
                        }
                    }
                }
            }

            // --- ОТРИСОВКА ВОДЯНОГО ЗНАКА ---
            if (watermarkEnabled) {
                String text1 = "Cheat Client";
                String text2 = "| " + client.getCurrentFps() + " FPS";
                int width = client.textRenderer.getWidth(text1) + client.textRenderer.getWidth(text2) + 15;
                drawContext.fill(watermarkX, watermarkY, watermarkX + width, watermarkY + 14, 0x90000000);
                drawContext.fill(watermarkX, watermarkY, watermarkX + 2, watermarkY + 14, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, text1, watermarkX + 6, watermarkY + 3, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, text2, watermarkX + 6 + client.textRenderer.getWidth(text1) + 4, watermarkY + 3, 0xFFFFFF);
            }

            // --- ОТРИСОВКА TARGET HUD ---
            if (targetHudEnabled && targetEntity != null && targetEntity.isAlive()) {
                long timeSince = System.currentTimeMillis() - lastHitTime;
                if (timeSince < 5000) {
                    float alpha = 1.0f - (timeSince / 5000.0f);
                    int bgAlpha = (int) (alpha * 120) << 24;
                    int borderAlpha = (int) (alpha * 255) << 24;
                    int w = 120; int h = 40;
                    
                    drawContext.fill(targetHudX + 2, targetHudY, targetHudX + w - 2, targetHudY + h, bgAlpha | 0x151515);
                    drawContext.fill(targetHudX, targetHudY + 2, targetHudX + w, targetHudY + h - 2, bgAlpha | 0x151515);
                    drawContext.fill(targetHudX + 2, targetHudY, targetHudX + w - 2, targetHudY + 1, borderAlpha | 0x9B30FF);
                    drawContext.fill(targetHudX + 2, targetHudY + h - 1, targetHudX + w - 2, targetHudY + h, borderAlpha | 0x9B30FF);
                    
                    int faceColor = hitTicks > 0 ? 0xFFFF5555 : 0xFFAAAAAA;
                    drawContext.fill(targetHudX + 5, targetHudY + 5, targetHudX + 35, targetHudY + 35, faceColor);
                    
                    drawContext.drawTextWithShadow(client.textRenderer, targetEntity.getName().getString(), targetHudX + 40, targetHudY + 6, 0xFFFFFF);
                    float health = targetEntity.getHealth();
                    float maxHealth = targetEntity.getMaxHealth();
                    float hpRatio = Math.max(0, Math.min(1, health / maxHealth));
                    int hpWidth = (int) (70 * hpRatio);
                    
                    drawContext.fill(targetHudX + 40, targetHudY + 18, targetHudX + 110, targetHudY + 24, 0xFF333333);
                    drawContext.fill(targetHudX + 40, targetHudY + 18, targetHudX + 40 + hpWidth, targetHudY + 24, 0xFF00FF00);
                    
                    drawContext.drawTextWithShadow(client.textRenderer, String.format("%.1f HP", health), targetHudX + 40, targetHudY + 27, 0xFFFFFF);
                    drawContext.drawTextWithShadow(client.textRenderer, (int) client.player.distanceTo(targetEntity) + "m", targetHudX + 95, targetHudY + 27, 0xFFAAAAAA);
                } else {
                    targetEntity = null;
                }
            }
        });
    }

    // --- ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ---

    private float[] project2D(Vec3d pos, MinecraftClient client) {
        Vec3d cameraPos = client.gameRenderer.getCamera().getPos();
        Matrix4f modelView = new Matrix4f().rotateX((float) Math.toRadians(-client.gameRenderer.getCamera().getPitch()))
                .rotateY((float) Math.toRadians(-client.gameRenderer.getCamera().getYaw()));
        Matrix4f projection = client.gameRenderer.getBasicProjectionMatrix(client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight());

        Vector4f vector = new Vector4f((float)(pos.x - cameraPos.x), (float)(pos.y - cameraPos.y), (float)(pos.z - cameraPos.z), 1.0f);
        vector.mul(modelView);
        vector.mul(projection);

        if (vector.w <= 0.0f) return null;

        float x = (vector.x / vector.w) * 0.5f + 0.5f;
        float y = (vector.y / vector.w) * 0.5f + 0.5f;
        
        if (x < 0 || x > 1 || y < 0 || y > 1) return null;

        return new float[]{x * client.getWindow().getScaledWidth(), (1.0f - y) * client.getWindow().getScaledHeight()};
    }

    private void drawBox(net.minecraft.client.gui.DrawContext context, float x, float y, float w, float h, int fillColor, int outlineColor) {
        context.fill((int)x, (int)y, (int)(x + w), (int)(y + h), fillColor);
        context.drawBorder((int)x, (int)y, (int)w, (int)h, outlineColor);
    }

    private void drawDiamond(net.minecraft.client.gui.DrawContext context, float x, float y, int size, int color) {
        for (int i = 0; i <= size; i++) {
            context.fill((int)x - i, (int)y + i, (int)x + i, (int)y + i + 1, color);
        }
    }

    private void drawLine(net.minecraft.client.gui.DrawContext context, int x1, int y1, int x2, int y2, int color) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int sx = x1 < x2 ? 1 : -1;
        int sy = y1 < y2 ? 1 : -1;
        int err = dx - dy;
        while (true) {
            context.fill(x1, y1, x1 + 1, y1 + 1, color);
            if (x1 == x2 && y1 == y2) break;
            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x1 += sx; }
            if (e2 < dx) { err += dx; y1 += sy; }
        }
    }
}
