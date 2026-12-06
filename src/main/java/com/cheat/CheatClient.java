package com.cheat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class CheatClient implements ClientModInitializer {
    
    public static boolean watermarkEnabled = true;
    public static boolean autosprintEnabled = false; 
    public static boolean targetHudEnabled = true; 
    
    // Обычный ESP
    public static boolean espEnabled = true; 
    public static int espMode = 0; // 0 - 3D Box, 1 - Marker, 2 - HP Bar, 3 - Scanner

    // Target ESP (эффекты на цели)
    public static boolean targetEspEnabled = true;
    public static int targetEspMode = 0; // 0 - Духи, 1 - Пульс, 2 - Кольцо

    public static int watermarkX = 5;
    public static int watermarkY = 5;
    public static int targetHudX = 10;
    public static int targetHudY = 50;
    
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
            while (guiKey.wasPressed()) client.setScreen(new ConfigScreen());
            if (autosprintEnabled && client.player != null && client.currentScreen == null) {
                if (client.options.forwardKey.isPressed()) client.player.setSprinting(true);
            }
            if (hitTicks > 0) hitTicks--;
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (entity instanceof LivingEntity livingEntity) {
                targetEntity = livingEntity;
                lastHitTime = System.currentTimeMillis();
                hitTicks = 10;
            }
            return net.minecraft.util.ActionResult.PASS;
        });

        ClientSendMessageEvents.ALLOW_CHAT.register((message) -> {
            if (message.startsWith(".wm ")) {
                String[] p = message.split(" ");
                if (p.length == 3) try { watermarkX = Integer.parseInt(p[1]); watermarkY = Integer.parseInt(p[2]); } catch (Exception ignored) {}
                return false; 
            }
            if (message.startsWith(".thud ")) {
                String[] p = message.split(" ");
                if (p.length == 3) try { targetHudX = Integer.parseInt(p[1]); targetHudY = Integer.parseInt(p[2]); } catch (Exception ignored) {}
                return false;
            }
            if (message.startsWith(".esp ")) {
                String[] p = message.split(" ");
                if (p.length == 2) try { int m = Integer.parseInt(p[1]); if (m >= 0 && m <= 3) espMode = m; } catch (Exception ignored) {}
                return false;
            }
            if (message.startsWith(".tesp ")) {
                String[] p = message.split(" ");
                if (p.length == 2) try { int m = Integer.parseInt(p[1]); if (m >= 0 && m <= 2) targetEspMode = m; } catch (Exception ignored) {}
                return false;
            }
            return true;
        });

        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null || client.options.hudHidden) return;

            // --- 1. ОБЫЧНЫЙ ESP ---
            if (espEnabled) {
                for (Entity entity : client.world.getEntities()) {
                    if (entity instanceof LivingEntity && entity != client.player && entity.isAlive()) {
                        if (client.player.distanceTo(entity) > 128) continue;

                        // ИСПОЛЬЗУЕМ ИНТЕРПОЛЯЦИЮ ДЛЯ ПЛАВНОСТИ
                        Vec3d lerpedPos = entity.getLerpedPos(tickDelta);
                        float[] screenPos = project2D(lerpedPos.add(0, entity.getHeight() / 2, 0), client);
                        
                        if (screenPos != null) {
                            float x = screenPos[0];
                            float y = screenPos[1];

                            if (espMode == 0) { // 3D Бокс
                                Box box = entity.getBoundingBox().offset(lerpedPos.subtract(entity.getPos())); // Смещаем бокс под интерполяцию
                                float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
                                float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
                                boolean valid = true;
                                
                                Vec3d[] corners = {
                                    new Vec3d(box.minX, box.minY, box.minZ), new Vec3d(box.minX, box.minY, box.maxZ),
                                    new Vec3d(box.maxX, box.minY, box.maxZ), new Vec3d(box.maxX, box.minY, box.minZ),
                                    new Vec3d(box.minX, box.maxY, box.minZ), new Vec3d(box.minX, box.maxY, box.maxZ),
                                    new Vec3d(box.maxX, box.maxY, box.maxZ), new Vec3d(box.maxX, box.maxY, box.minZ)
                                };
                                
                                for (Vec3d corner : corners) {
                                    float[] p = project2D(corner, client);
                                    if (p != null) {
                                        minX = Math.min(minX, p[0]); minY = Math.min(minY, p[1]);
                                        maxX = Math.max(maxX, p[0]); maxY = Math.max(maxY, p[1]);
                                    } else { valid = false; break; }
                                }
                                
                                if (valid) {
                                    int color = entity instanceof net.minecraft.entity.player.PlayerEntity ? 0xFFFF0000 : 0xFFFF00FF;
                                    drawContext.drawBorder((int)minX, (int)minY, (int)(maxX - minX), (int)(maxY - minY), color);
                                    drawContext.fill((int)minX, (int)minY, (int)maxX, (int)maxY, (color & 0x00FFFFFF) | 0x30000000);
                                }
                            } else if (espMode == 1) { // Маркер
                                drawDiamond(drawContext, x, y - 20, 4, 0xFFFF00FF);
                                drawContext.drawTextWithShadow(client.textRenderer, entity.getName().getString(), (int)x - 10, (int)y - 35, 0xFFFF00FF);
                            } else if (espMode == 2) { // Полоска ХП
                                float hp = ((LivingEntity)entity).getHealth() / ((LivingEntity)entity).getMaxHealth();
                                int w = 40; int h = 6;
                                drawContext.fill((int)x - w/2, (int)y - 25, (int)x + w/2, (int)y - 25 + h, 0xFF333333);
                                drawContext.fill((int)x - w/2, (int)y - 25, (int)x - w/2 + (int)(w * hp), (int)y - 25 + h, 0xFF00FF00);
                                drawContext.drawTextWithShadow(client.textRenderer, entity.getName().getString(), (int)x - (client.textRenderer.getWidth(entity.getName())/2), (int)y - 40, 0xFFFFFF);
                            } else if (espMode == 3) { // Сканер
                                drawLine(drawContext, client.getWindow().getScaledWidth() / 2, client.getWindow().getScaledHeight(), (int)x, (int)y, 0x80FF00FF);
                            }
                        }
                    }
                }
            }

            // --- 2. TARGET ESP (Эффекты на цели) ---
            if (targetEspEnabled && targetEntity != null && targetEntity.isAlive()) {
                long timeSince = System.currentTimeMillis() - lastHitTime;
                if (timeSince < 5000) {
                    Vec3d lerpedPos = targetEntity.getLerpedPos(tickDelta);
                    Vec3d chestPos = lerpedPos.add(0, targetEntity.getHeight() * 0.7, 0);
                    float[] screenPos = project2D(chestPos, client);
                    
                    if (screenPos != null) {
                        float x = screenPos[0];
                        float y = screenPos[1];
                        long time = System.currentTimeMillis();
                        float alpha = 1.0f - (timeSince / 5000.0f);
                        int alphaInt = (int)(alpha * 255) << 24;

                        if (targetEspMode == 0) { // ДУХИ (Летают вокруг в 3D)
                            for (int i = 0; i < 4; i++) {
                                // Вращение по кругу в 3D
                                double angle = (time % 2000) / 2000.0 * Math.PI * 2 + (i * Math.PI / 2);
                                double radius = 0.8; 
                                double yOffset = Math.sin((time % 1000) / 1000.0 * Math.PI * 2) * 0.3;

                                Vec3d spiritPos = new Vec3d(
                                    lerpedPos.x + Math.cos(angle) * radius,
                                    lerpedPos.y + targetEntity.getHeight() * 0.7 + yOffset,
                                    lerpedPos.z + Math.sin(angle) * radius
                                );

                                float[] sPos = project2D(spiritPos, client);
                                if (sPos != null) {
                                    int color = (alphaInt | 0x00FFFF);
                                    // Рисуем крестик в 3D-позиции
                                    drawContext.fill((int)(sPos[0]) - 2, (int)(sPos[1]) - 6, (int)(sPos[0]) + 2, (int)(sPos[1]) + 6, color);
                                    drawContext.fill((int)(sPos[0]) - 6, (int)(sPos[1]) - 2, (int)(sPos[0]) + 6, (int)(sPos[1]) + 2, color);
                                }
                            }
                        } else if (targetEspMode == 1) { // ПУЛЬС
                            float pulse = (float) (Math.sin(time / 150.0) * 8) + 10;
                            int color = (alphaInt | 0xFF00FF);
                            drawContext.drawBorder((int)(x - pulse), (int)(y - pulse), (int)(pulse * 2), (int)(pulse * 2), color);
                        } else if (targetEspMode == 2) { // КОЛЬЦО
                            float progress = (time % 1000) / 1000f;
                            int radius = (int)(progress * 50);
                            int color = (int)((1.0f - progress) * alpha * 255) << 24 | 0x00FF00;
                            drawCircle(drawContext, (int)x, (int)y, radius, color);
                        }
                    }
                }
            }

            // --- 3. ВОДЯНОЙ ЗНАК ---
            if (watermarkEnabled) {
                String t1 = "Cheat Client";
                String t2 = "| " + client.getCurrentFps() + " FPS";
                int w = client.textRenderer.getWidth(t1) + client.textRenderer.getWidth(t2) + 15;
                drawContext.fill(watermarkX, watermarkY, watermarkX + w, watermarkY + 14, 0x90000000);
                drawContext.fill(watermarkX, watermarkY, watermarkX + 2, watermarkY + 14, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, t1, watermarkX + 6, watermarkY + 3, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, t2, watermarkX + 6 + client.textRenderer.getWidth(t1) + 4, watermarkY + 3, 0xFFFFFF);
            }

            // --- 4. TARGET HUD ---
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
                    float hpRatio = Math.max(0, Math.min(1, health / targetEntity.getMaxHealth()));
                    int hpWidth = (int) (70 * hpRatio);
                    
                    drawContext.fill(targetHudX + 40, targetHudY + 18, targetHudX + 110, targetHudY + 24, 0xFF333333);
                    drawContext.fill(targetHudX + 40, targetHudY + 18, targetHudX + 40 + hpWidth, targetHudY + 24, 0xFF00FF00);
                    
                    drawContext.drawTextWithShadow(client.textRenderer, String.format("%.1f HP", health), targetHudX + 40, targetHudY + 27, 0xFFFFFF);
                    drawContext.drawTextWithShadow(client.textRenderer, (int) client.player.distanceTo(targetEntity) + "m", targetHudX + 95, targetHudY + 27, 0xFFAAAAAA);
                }
            }
        });
    }

    // --- ИСПРАВЛЕННАЯ МАТЕМАТИКА ПРОЕКЦИИ ---
    private float[] project2D(Vec3d pos, MinecraftClient client) {
        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPos = camera.getPos();
        
        double x = pos.x - camPos.x;
        double y = pos.y - camPos.y;
        double z = pos.z - camPos.z;

        // Поворот по Yaw (Ось Y)
        double yaw = Math.toRadians(-camera.getYaw());
        double x1 = x * Math.cos(yaw) - z * Math.sin(yaw);
        double z1 = x * Math.sin(yaw) + z * Math.cos(yaw);
        double y1 = y;

        // Поворот по Pitch (Ось X)
        double pitch = Math.toRadians(-camera.getPitch());
        double y2 = y1 * Math.cos(pitch) - z1 * Math.sin(pitch);
        double z2 = y1 * Math.sin(pitch) + z1 * Math.cos(pitch);
        double x2 = x1;

        if (z2 <= 0.1) return null; // За камерой

        double fov = client.options.getFov().getValue();
        double fovRad = Math.toRadians(fov);
        double f = 1.0 / Math.tan(fovRad / 2.0);
        double aspect = (double) client.getWindow().getScaledWidth() / client.getWindow().getScaledHeight();

        double screenX = (x2 * f / aspect) / z2;
        double screenY = (y2 * f) / z2;

        float finalX = (float) ((screenX + 1.0) * 0.5 * client.getWindow().getScaledWidth());
        float finalY = (float) ((1.0 - screenY) * 0.5 * client.getWindow().getScaledHeight());

        return new float[]{finalX, finalY};
    }

    private void drawDiamond(net.minecraft.client.gui.DrawContext context, float x, float y, int size, int color) {
        for (int i = 0; i <= size; i++) context.fill((int)x - i, (int)y + i, (int)x + i, (int)y + i + 1, color);
    }

    private void drawLine(net.minecraft.client.gui.DrawContext context, int x1, int y1, int x2, int y2, int color) {
        int dx = Math.abs(x2 - x1); int dy = Math.abs(y2 - y1);
        int sx = x1 < x2 ? 1 : -1; int sy = y1 < y2 ? 1 : -1;
        int err = dx - dy;
        while (true) {
            context.fill(x1, y1, x1 + 1, y1 + 1, color);
            if (x1 == x2 && y1 == y2) break;
            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x1 += sx; }
            if (e2 < dx) { err += dx; y1 += sy; }
        }
    }

    private void drawCircle(net.minecraft.client.gui.DrawContext context, int cx, int cy, int r, int color) {
        int x = r, y = 0, err = 1 - r;
        while (x >= y) {
            context.fill(cx + x, cy + y, cx + x + 1, cy + y + 1, color);
            context.fill(cx + y, cy + x, cx + y + 1, cy + x + 1, color);
            context.fill(cx - y, cy + x, cx - y + 1, cy + x + 1, color);
            context.fill(cx - x, cy + y, cx - x + 1, cy + y + 1, color);
            context.fill(cx - x, cy - y, cx - x + 1, cy - y + 1, color);
            context.fill(cx - y, cy - x, cx - y + 1, cy - x + 1, color);
            context.fill(cx + y, cy - x, cx + y + 1, cy - x + 1, color);
            context.fill(cx + x, cy - y, cx + x + 1, cy - y + 1, color);
            y++;
            if (err < 0) err += 2 * y + 1; else { x--; err += 2 * (y - x) + 1; }
        }
    }
                                }
