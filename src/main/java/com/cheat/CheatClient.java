package com.cheat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CheatClient implements ClientModInitializer {
    
    // --- НАСТРОЙКИ HUD ---
    public static boolean watermarkEnabled = true;
    public static boolean arrayListEnabled = true;
    public static boolean keybindsHudEnabled = true;
    public static boolean positionHudEnabled = true;
    public static boolean compassEnabled = true;

    // --- ОСТАЛЬНЫЕ МОДУЛИ ---
    public static boolean autosprintEnabled = false; 
    public static boolean scaffoldEnabled = false; 
    public static int scaffoldMode = 0;
    public static boolean targetHudEnabled = true; 
    public static boolean espEnabled = true; 
    public static int espMode = 0; 
    public static boolean targetEspEnabled = true;
    public static int targetEspMode = 0; 
    public static boolean playerOutlineEnabled = true; 

    public static boolean weatherEnabled = false;
    public static boolean fogEnabled = false;
    public static int fogColor = 0xFF9B30FF;

    public static boolean gigaHatEnabled = true;
    public static int gigaHatColor = 0x809B30FF;
    public static int gigaHatMode = 0; 

    public static boolean blockOverlayEnabled = true;
    public static int overlayColor = 0xFFFF9B30;
    public static int overlayAlpha = 80;

    public static boolean jumpCircleEnabled = true;
    public static int jumpCircleColor = 0xFF9B30FF;
    public static int jumpTimer = 0; 
    public static Vec3d jumpStartPos = new Vec3d(0, 0, 0);

    // --- KILLAURA НАСТРОЙКИ ---
    public static boolean killAuraEnabled = false;
    public static float killAuraRange = 3.0f; 
    public static int killAuraCps = 10;       
    private static LivingEntity killAuraTarget = null;
    private static long lastAttackTime = 0;
    private static final Random random = new Random();

    // --- AUTO TOTEM ---
    public static boolean autoTotemEnabled = false;
    public static float autoTotemHealth = 10.0f;
    private static long lastTotemSwap = 0;

    // --- KEYBINDS ---
    public static int bindKillAura = GLFW.GLFW_KEY_UNKNOWN;
    public static int bindScaffold = GLFW.GLFW_KEY_UNKNOWN;
    public static int bindAutoTotem = GLFW.GLFW_KEY_UNKNOWN;
    private static boolean prevKeyKillAura = false;
    private static boolean prevKeyScaffold = false;
    private static boolean prevKeyTotem = false;

    // --- УВЕДОМЛЕНИЯ ---
    public static String notificationText = "";
    public static long notificationEndTime = 0;
    public static void sendNotification(String text) {
        notificationText = text;
        notificationEndTime = System.currentTimeMillis() + 2000;
    }

    // --- HUD КООРДИНАТЫ ---
    public static int watermarkX = 10;
    public static int watermarkY = 10;
    public static int targetHudX = 10;
    public static int targetHudY = 60;
    public static int arrayListX = 10;
    public static int arrayListY = 120;
    public static int keybindsX = 10;
    public static int keybindsY = 200;
    public static int positionX = 10;
    public static int positionY = 260;

    public static LivingEntity targetEntity = null;
    public static long lastHitTime = 0;
    public static int hitTicks = 0;

    private static long lastScaffoldPlace = 0;
    private static KeyBinding guiKey;

    @Override
    public void onInitializeClient() {
        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cheatclient.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.cheatclient"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.currentScreen != null && client.currentScreen.getClass() == TitleScreen.class) {
                client.setScreen(new CustomTitleScreen());
            }

            while (guiKey.wasPressed()) client.setScreen(new ConfigScreen());
            
            if (autosprintEnabled && client.player != null && client.currentScreen == null) {
                if (client.options.forwardKey.isPressed()) client.player.setSprinting(true);
            }
            if (hitTicks > 0) hitTicks--;

            if (client.world != null && client.player != null) {
                if (weatherEnabled) client.world.setRainGradient(1.0f);
                else if (client.world.getRainGradient(1.0f) > 0 && !client.world.isRaining()) client.world.setRainGradient(0.0f);

                for (PlayerEntity p : client.world.getPlayers()) p.setGlowing(playerOutlineEnabled);
                client.player.setGlowing(playerOutlineEnabled);
            }

            if (jumpCircleEnabled && client.player != null) {
                if (!client.player.isOnGround() && client.player.getVelocity().y > 0) {
                    if (jumpTimer <= 0) { jumpTimer = 20; jumpStartPos = client.player.getPos(); }
                }
                if (jumpTimer > 0) jumpTimer--;
            } else jumpTimer = 0;

            if (killAuraEnabled && client.player != null && client.world != null) updateKillAura(client);
            if (scaffoldEnabled && client.player != null && client.world != null) updateScaffold(client);
            if (autoTotemEnabled && client.player != null) updateAutoTotem(client);
            
            if (client.currentScreen == null) handleBinds(client);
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
            return true;
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null || client.options.hudHidden) return;

            float tickDelta = tickCounter.getTickDelta(false);
            long time = System.currentTimeMillis();

            // --- ТУМАН ---
            if (fogEnabled) {
                int width = client.getWindow().getScaledWidth();
                int height = client.getWindow().getScaledHeight();
                for (int i = 0; i < 50; i++) {
                    int alpha = (int)((50 - i) / 50.0f * 150);
                    int color = (alpha << 24) | (fogColor & 0x00FFFFFF);
                    drawContext.drawBorder(i, i, width - i * 2, height - i * 2, color);
                }
            }

            // --- УВЕДОМЛЕНИЯ ---
            if (System.currentTimeMillis() < notificationEndTime) {
                String text = "§b[D1dat] §f" + notificationText;
                int width = client.textRenderer.getWidth(text);
                int x = (client.getWindow().getScaledWidth() - width) / 2;
                int y = (client.getWindow().getScaledHeight() - 65);
                drawContext.fill(x - 4, y - 2, x + width + 4, y + 10, 0x90000000);
                drawContext.drawTextWithShadow(client.textRenderer, text, x, y, 0xFFFFFF);
            }

            // --- КОМПАС (СВЕРХУ) ---
            if (compassEnabled) {
                int cx = client.getWindow().getScaledWidth() / 2;
                int cy = 10;
                drawContext.fill(cx - 100, cy, cx + 100, cy + 14, 0x90000000);
                drawContext.drawBorder(cx - 100, cy, 200, 14, 0xFF9B30FF);
                
                String[] dirs = {"Ю", "ЮЗ", "З", "СЗ", "С", "СВ", "В", "ЮВ"};
                float[] angles = {0, 45, 90, 135, 180, 225, 270, 315};
                float pYaw = MathHelper.wrapDegrees(client.player.getYaw());

                for (int i = 0; i < dirs.length; i++) {
                    float diff = MathHelper.wrapDegrees(angles[i] - pYaw);
                    if (Math.abs(diff) < 90) {
                        int x = cx + (int)(diff * 1.5f);
                        drawContext.drawCenteredTextWithShadow(client.textRenderer, dirs[i], x, cy + 3, 0xFFFFFF);
                    }
                }
                drawContext.fill(cx, cy, cx + 1, cy + 14, 0xFFFF0000); // Красная метка по центру
            }

            // --- ACTIVE MODULES (ARRAYLIST) ---
            List<String> activeModules = new ArrayList<>();
            if (killAuraEnabled) activeModules.add("KillAura");
            if (scaffoldEnabled) activeModules.add("Scaffold");
            if (autoTotemEnabled) activeModules.add("AutoTotem");
            if (espEnabled) activeModules.add("ESP");
            if (targetEspEnabled) activeModules.add("TargetESP");
            if (playerOutlineEnabled) activeModules.add("Outline");
            if (gigaHatEnabled) activeModules.add("GigaHat");
            if (weatherEnabled) activeModules.add("Weather");
            if (fogEnabled) activeModules.add("Fog");

            if (arrayListEnabled) {
                int ay = arrayListY;
                drawContext.fill(arrayListX, ay - 12, arrayListX + 80, ay - 2, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, "Active", arrayListX + 5, ay - 10, 0xFFFFFF);
                for (String mod : activeModules) {
                    int w = client.textRenderer.getWidth(mod) + 10;
                    drawContext.fill(arrayListX, ay, arrayListX + w, ay + 10, 0x90000000);
                    drawContext.fill(arrayListX, ay, arrayListX + 2, ay + 10, 0xFF9B30FF);
                    drawContext.drawTextWithShadow(client.textRenderer, "• " + mod, arrayListX + 4, ay, 0xFFFFFF);
                    ay += 10;
                }
            }

            // --- KEYBINDS HUD ---
            if (keybindsHudEnabled) {
                List<String> bindsList = new ArrayList<>();
                if (bindKillAura != GLFW.GLFW_KEY_UNKNOWN) bindsList.add("KillAura: " + InputUtil.fromKeyCode(bindKillAura, 0).getLocalizedText().getString());
                if (bindScaffold != GLFW.GLFW_KEY_UNKNOWN) bindsList.add("Scaffold: " + InputUtil.fromKeyCode(bindScaffold, 0).getLocalizedText().getString());
                if (bindAutoTotem != GLFW.GLFW_KEY_UNKNOWN) bindsList.add("AutoTotem: " + InputUtil.fromKeyCode(bindAutoTotem, 0).getLocalizedText().getString());

                if (!bindsList.isEmpty()) {
                    int ky = keybindsY;
                    drawContext.fill(keybindsX, ky - 12, keybindsX + 80, ky - 2, 0xFF9B30FF);
                    drawContext.drawTextWithShadow(client.textRenderer, "Keybinds", keybindsX + 5, ky - 10, 0xFFFFFF);
                    for (String bind : bindsList) {
                        int w = client.textRenderer.getWidth(bind) + 10;
                        drawContext.fill(keybindsX, ky, keybindsX + w, ky + 10, 0x90000000);
                        drawContext.drawTextWithShadow(client.textRenderer, bind, keybindsX + 4, ky, 0xFFFFFF);
                        ky += 10;
                    }
                }
            }

            // --- POSITION HUD ---
            if (positionHudEnabled) {
                String posText = String.format("%.0f / %.0f / %.0f", client.player.getX(), client.player.getY(), client.player.getZ());
                drawContext.fill(positionX, positionY - 2, positionX + 70, positionY + 20, 0x90000000);
                drawContext.drawTextWithShadow(client.textRenderer, "Position", positionX + 4, positionY, 0xAAAAAA);
                drawContext.drawTextWithShadow(client.textRenderer, posText, positionX + 4, positionY + 10, 0xFFFFFF);
            }

            // --- GIGA HAT ---
            if (gigaHatEnabled && client.player != null) {
                Vec3d playerPos = client.player.getLerpedPos(tickDelta);
                double headY = playerPos.y + client.player.getHeight() + 0.1;
                int segments = 12; int rings = 6; float bottomRadius = 0.45f; float height = 0.6f;

                for (int r = 0; r <= rings; r++) {
                    float progress = (float) r / rings;
                    float currentRadius = gigaHatMode == 0 ? bottomRadius * (1.0f - progress) : bottomRadius;
                    double currentY = headY + (height * progress);
                    float[] prevPoint = null;
                    for (int i = 0; i <= segments; i++) {
                        double angle = (i / (double) segments) * Math.PI * 2;
                        float[] p2d = project2D(new Vec3d(playerPos.x + Math.cos(angle) * currentRadius, currentY, playerPos.z + Math.sin(angle) * currentRadius), client);
                        if (p2d != null) {
                            if (prevPoint != null) drawLine2D(drawContext, prevPoint, p2d, gigaHatColor);
                            prevPoint = p2d;
                        } else prevPoint = null;
                    }
                }
                for (int i = 0; i < segments; i++) {
                    double angle = (i / (double) segments) * Math.PI * 2;
                    float[] prevPoint = null;
                    for (int r = 0; r <= rings; r++) {
                        float progress = (float) r / rings;
                        float currentRadius = gigaHatMode == 0 ? bottomRadius * (1.0f - progress) : bottomRadius;
                        double currentY = headY + (height * progress);
                        float[] p2d = project2D(new Vec3d(playerPos.x + Math.cos(angle) * currentRadius, currentY, playerPos.z + Math.sin(angle) * currentRadius), client);
                        if (p2d != null) {
                            if (prevPoint != null) drawLine2D(drawContext, prevPoint, p2d, gigaHatColor);
                            prevPoint = p2d;
                        } else prevPoint = null;
                    }
                }
            }

            // --- ESP ---
            if (espEnabled) {
                for (Entity entity : client.world.getEntities()) {
                    if (entity instanceof LivingEntity && entity != client.player && entity.isAlive()) {
                        if (client.player.distanceTo(entity) > 128) continue;
                        Vec3d lerpedPos = entity.getLerpedPos(tickDelta);
                        if (espMode == 0) { 
                            Box box = entity.getBoundingBox().offset(lerpedPos.subtract(entity.getPos()));
                            float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
                            boolean valid = true;
                            Vec3d[] corners = {
                                new Vec3d(box.minX, box.minY, box.minZ), new Vec3d(box.minX, box.minY, box.maxZ),
                                new Vec3d(box.maxX, box.minY, box.maxZ), new Vec3d(box.maxX, box.minY, box.minZ),
                                new Vec3d(box.minX, box.maxY, box.minZ), new Vec3d(box.minX, box.maxY, box.maxZ),
                                new Vec3d(box.maxX, box.maxY, box.maxZ), new Vec3d(box.maxX, box.maxY, box.minZ)
                            };
                            for (Vec3d corner : corners) {
                                float[] p = project2D(corner, client);
                                if (p == null) { valid = false; break; }
                                minX = Math.min(minX, p[0]); minY = Math.min(minY, p[1]);
                                maxX = Math.max(maxX, p[0]); maxY = Math.max(maxY, p[1]);
                            }
                            if (valid) {
                                int color = entity instanceof net.minecraft.entity.player.PlayerEntity ? 0xFFFF0000 : 0xFFFF00FF;
                                drawContext.drawBorder((int)minX, (int)minY, (int)(maxX - minX), (int)(maxY - minY), color);
                                drawContext.fill((int)minX, (int)minY, (int)maxX, (int)maxY, (color & 0x00FFFFFF) | 0x30000000);
                            }
                        } else {
                            float[] screenPos = project2D(lerpedPos.add(0, entity.getHeight() / 2, 0), client);
                            if (screenPos != null) {
                                float x = screenPos[0]; float y = screenPos[1];
                                if (espMode == 1) { 
                                    drawDiamond(drawContext, x, y - 20, 4, 0xFFFF00FF);
                                    drawContext.drawTextWithShadow(client.textRenderer, entity.getName().getString(), (int)x - 10, (int)y - 35, 0xFFFF00FF);
                                } else if (espMode == 2) { 
                                    float hp = ((LivingEntity)entity).getHealth() / ((LivingEntity)entity).getMaxHealth();
                                    int w = 40; int h = 6;
                                    drawContext.fill((int)x - w/2, (int)y - 25, (int)x + w/2, (int)y - 25 + h, 0xFF333333);
                                    drawContext.fill((int)x - w/2, (int)y - 25, (int)x - w/2 + (int)(w * hp), (int)y - 25 + h, 0xFF00FF00);
                                    drawContext.drawTextWithShadow(client.textRenderer, entity.getName().getString(), (int)x - (client.textRenderer.getWidth(entity.getName())/2), (int)y - 40, 0xFFFFFF);
                                } else if (espMode == 3) { 
                                    drawLine(drawContext, client.getWindow().getScaledWidth() / 2, client.getWindow().getScaledHeight(), (int)x, (int)y, 0x80FF00FF);
                                }
                            }
                        }
                    }
                }
            }

            // --- TARGET ESP ---
            if (targetEspEnabled && targetEntity != null && targetEntity.isAlive()) {
                long timeSince = System.currentTimeMillis() - lastHitTime;
                if (timeSince < 5000) {
                    Vec3d lerpedPos = targetEntity.getLerpedPos(tickDelta);
                    float alpha = 1.0f - (timeSince / 5000.0f);
                    int alphaInt = (int)(alpha * 255) << 24;
                    int color = alphaInt | (0x00FFFF);

                    if (targetEspMode == 0) { 
                        for (int i = 0; i < 3; i++) {
                            double angle = (time / 300.0) + (i * Math.PI * 2 / 3);
                            double y = lerpedPos.y + targetEntity.getHeight() / 2 + Math.sin(time / 200.0 + i) * 0.4;
                            float[] p = project2D(new Vec3d(lerpedPos.x + Math.cos(angle) * 0.8, y, lerpedPos.z + Math.sin(angle) * 0.8), client);
                            if (p != null) {
                                drawDiamond(drawContext, p[0], p[1], 3, color);
                                drawDiamond(drawContext, p[0], p[1], 1, 0xFFFFFFFF);
                            }
                        }
                    } else if (targetEspMode == 1) { 
                        float[] prev = null;
                        for (int i = 0; i <= 30; i++) {
                            double angle = (time / 200.0) + (i * Math.PI / 5);
                            double y = lerpedPos.y + (i * targetEntity.getHeight() / 30.0);
                            float[] p = project2D(new Vec3d(lerpedPos.x + Math.cos(angle) * 0.5, y, lerpedPos.z + Math.sin(angle) * 0.5), client);
                            if (p != null) {
                                if (prev != null) drawLine2D(drawContext, prev, p, color);
                                drawContext.fill((int)p[0], (int)p[1], (int)p[0]+2, (int)p[1]+2, color);
                                prev = p;
                            } else prev = null;
                        }
                    } else if (targetEspMode == 2) { 
                        float[] screenPos = project2D(lerpedPos.add(0, targetEntity.getHeight() / 2, 0), client);
                        if (screenPos != null) {
                            int centerX = client.getWindow().getScaledWidth() / 2;
                            int centerY = client.getWindow().getScaledHeight();
                            drawLine(drawContext, centerX, centerY, (int)screenPos[0], (int)screenPos[1], color);
                            drawDiamond(drawContext, screenPos[0], screenPos[1], 5, 0xFFFFFFFF);
                            drawDiamond(drawContext, screenPos[0], screenPos[1], 3, color);
                        }
                    } else if (targetEspMode == 3) { 
                        for (int ring = 0; ring < 3; ring++) {
                            float[] prev = null;
                            double tilt = ring * Math.PI / 3;
                            for (int i = 0; i <= 360; i += 15) {
                                double angle = Math.toRadians(i);
                                double x = Math.cos(angle) * 0.8;
                                double y = Math.sin(angle) * 0.8;
                                double finalX = lerpedPos.x + x;
                                double finalY = lerpedPos.y + targetEntity.getHeight() * 0.5 + y * Math.cos(tilt);
                                double finalZ = lerpedPos.z + y * Math.sin(tilt);
                                float[] p = project2D(new Vec3d(finalX, finalY, finalZ), client);
                                if (p != null) {
                                    if (prev != null) drawLine2D(drawContext, prev, p, color);
                                    prev = p;
                                } else prev = null;
                            }
                        }
                    }
                }
            }

            // --- BLOCK OVERLAY ---
            if (blockOverlayEnabled && client.crosshairTarget != null && client.crosshairTarget.getType() == HitResult.Type.BLOCK) {
                BlockHitResult hitResult = (BlockHitResult) client.crosshairTarget;
                BlockPos pos = hitResult.getBlockPos();
                Box box = new Box(pos);
                Vec3d[] corners = {
                    new Vec3d(box.minX, box.minY, box.minZ), new Vec3d(box.minX, box.minY, box.maxZ),
                    new Vec3d(box.maxX, box.minY, box.maxZ), new Vec3d(box.maxX, box.minY, box.minZ),
                    new Vec3d(box.minX, box.maxY, box.minZ), new Vec3d(box.minX, box.maxY, box.maxZ),
                    new Vec3d(box.maxX, box.maxY, box.maxZ), new Vec3d(box.maxX, box.maxY, box.minZ)
                };
                float[][] pts = new float[8][];
                boolean valid = true;
                for (int i = 0; i < 8; i++) {
                    pts[i] = project2D(corners[i], client);
                    if (pts[i] == null) { valid = false; break; }
                }
                if (valid) {
                    int outlineColor = 0xFF000000 | (overlayColor & 0x00FFFFFF);
                    drawLine2D(drawContext, pts[0], pts[1], outlineColor); drawLine2D(drawContext, pts[1], pts[2], outlineColor);
                    drawLine2D(drawContext, pts[2], pts[3], outlineColor); drawLine2D(drawContext, pts[3], pts[0], outlineColor);
                    drawLine2D(drawContext, pts[4], pts[5], outlineColor); drawLine2D(drawContext, pts[5], pts[6], outlineColor);
                    drawLine2D(drawContext, pts[6], pts[7], outlineColor); drawLine2D(drawContext, pts[7], pts[4], outlineColor);
                    drawLine2D(drawContext, pts[0], pts[4], outlineColor); drawLine2D(drawContext, pts[1], pts[5], outlineColor);
                    drawLine2D(drawContext, pts[2], pts[6], outlineColor); drawLine2D(drawContext, pts[3], pts[7], outlineColor);
                    float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
                    for (float[] p : pts) {
                        minX = Math.min(minX, p[0]); minY = Math.min(minY, p[1]);
                        maxX = Math.max(maxX, p[0]); maxY = Math.max(maxY, p[1]);
                    }
                    drawContext.fill((int)minX, (int)minY, (int)maxX, (int)maxY, (overlayAlpha << 24) | (overlayColor & 0x00FFFFFF));
                }
            }

            // --- JUMP CIRCLE ---
            if (jumpCircleEnabled && jumpTimer > 0) {
                float progress = (20f - jumpTimer) / 20f;
                float radius = 0.1f + (progress * 1.5f); 
                int alpha = (int) ((1.0f - progress) * 255);
                int currentColor = (alpha << 24) | (jumpCircleColor & 0x00FFFFFF);
                float[] prevPoint = null;
                for (int i = 0; i <= 360; i += 15) { 
                    double angle = Math.toRadians(i);
                    float[] p2d = project2D(new Vec3d(jumpStartPos.x + Math.cos(angle) * radius, jumpStartPos.y + 0.05, jumpStartPos.z + Math.sin(angle) * radius), client);
                    if (p2d != null) {
                        if (prevPoint != null) drawLine2D(drawContext, prevPoint, p2d, currentColor);
                        prevPoint = p2d;
                    } else prevPoint = null;
                }
            }

            // --- WATERMARK ---
            if (watermarkEnabled) {
                String t1 = "D1dat Client"; String t2 = "| " + client.getCurrentFps() + " FPS";
                int w = client.textRenderer.getWidth(t1) + client.textRenderer.getWidth(t2) + 15;
                drawContext.fill(watermarkX, watermarkY, watermarkX + w, watermarkY + 14, 0x90000000);
                drawContext.fill(watermarkX, watermarkY, watermarkX + 2, watermarkY + 14, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, t1, watermarkX + 6, watermarkY + 3, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, t2, watermarkX + 6 + client.textRenderer.getWidth(t1) + 4, watermarkY + 3, 0xFFFFFF);
            }

            // --- TARGET HUD ---
            if (targetHudEnabled && targetEntity != null && targetEntity.isAlive()) {
                long timeSince = System.currentTimeMillis() - lastHitTime;
                if (timeSince < 5000) {
                    float alpha = 1.0f - (timeSince / 5000.0f);
                    int bgAlpha = (int) (alpha * 120) << 24; int borderAlpha = (int) (alpha * 255) << 24;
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

    // --- НОВАЯ KILLAURA (METEOR / GRIZZLY STYLE) ---
    private void updateKillAura(MinecraftClient client) {
        killAuraTarget = findBestTarget(client);
        if (killAuraTarget == null) return;

        long currentTime = System.currentTimeMillis();
        
        int baseDelay = 1000 / killAuraCps;
        long randomizedDelay = baseDelay + random.nextInt(100) - 50;
        
        if (currentTime - lastAttackTime < Math.max(randomizedDelay, 55)) return;
        if (client.player.getAttackCooldownProgress(0.5f) < 0.9f) return;
        if (client.player.distanceTo(killAuraTarget) > killAuraRange) return;

        Vec3d targetPos = killAuraTarget.getBoundingBox().getCenter();
        Vec3d playerEye = client.player.getEyePos();
        double dx = targetPos.x - playerEye.x;
        double dy = targetPos.y - playerEye.y;
        double dz = targetPos.z - playerEye.z;
        double distSq = dx * dx + dz * dz;

        float idealYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        float idealPitch = (float) (-Math.toDegrees(Math.atan2(dy, Math.sqrt(distSq))));

        float gcd = 0.15f;
        float finalYaw = Math.round(idealYaw / gcd) * gcd;
        float finalPitch = Math.round(idealPitch / gcd) * gcd;

        float oldYaw = client.player.getYaw();
        float oldPitch = client.player.getPitch();

        client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(finalYaw, finalPitch, client.player.isOnGround()));

        client.player.setYaw(finalYaw);
        client.player.setPitch(finalPitch);

        client.interactionManager.attackEntity(client.player, killAuraTarget);
        client.player.swingHand(Hand.MAIN_HAND); 

        client.player.setYaw(oldYaw);
        client.player.setPitch(oldPitch);

        client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(oldYaw, oldPitch, client.player.isOnGround()));

        lastAttackTime = currentTime;
    }

    private LivingEntity findBestTarget(MinecraftClient client) {
        LivingEntity bestTarget = null; 
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : client.world.getEntities()) {
            if (entity instanceof LivingEntity living && living != client.player && living.isAlive()) {
                double dist = client.player.distanceTo(living);
                if (dist <= killAuraRange && dist < bestDistance) { 
                    bestDistance = dist; 
                    bestTarget = living; 
                }
            }
        }
        return bestTarget;
    }

    private void handleBinds(MinecraftClient client) {
        if (bindKillAura > 0) {
            boolean isPressed = InputUtil.isKeyPressed(client.getWindow().getHandle(), bindKillAura);
            if (isPressed && !prevKeyKillAura) { killAuraEnabled = !killAuraEnabled; sendNotification("KillAura: " + (killAuraEnabled ? "ВКЛ" : "ВЫКЛ")); }
            prevKeyKillAura = isPressed;
        }
        if (bindScaffold > 0) {
            boolean isPressed = InputUtil.isKeyPressed(client.getWindow().getHandle(), bindScaffold);
            if (isPressed && !prevKeyScaffold) { scaffoldEnabled = !scaffoldEnabled; sendNotification("Scaffold: " + (scaffoldEnabled ? "ВКЛ" : "ВЫКЛ")); }
            prevKeyScaffold = isPressed;
        }
        if (bindAutoTotem > 0) {
            boolean isPressed = InputUtil.isKeyPressed(client.getWindow().getHandle(), bindAutoTotem);
            if (isPressed && !prevKeyTotem) { autoTotemEnabled = !autoTotemEnabled; sendNotification("AutoTotem: " + (autoTotemEnabled ? "ВКЛ" : "ВЫКЛ")); }
            prevKeyTotem = isPressed;
        }
    }

    private void updateAutoTotem(MinecraftClient client) {
        if (client.player.getHealth() <= autoTotemHealth) {
            if (client.player.getOffHandStack().getItem() == Items.TOTEM_OF_UNDYING) return;
            long time = System.currentTimeMillis();
            if (time - lastTotemSwap < 200) return;
            for (int i = 0; i < 36; i++) {
                if (client.player.getInventory().getStack(i).getItem() == Items.TOTEM_OF_UNDYING) {
                    int slot = i < 9 ? i + 36 : i; 
                    client.interactionManager.clickSlot(client.player.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, client.player);
                    lastTotemSwap = time; break;
                }
            }
        }
    }

    private void updateScaffold(MinecraftClient client) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastScaffoldPlace < 80) return; 
        BlockPos playerPos = client.player.getBlockPos(); BlockPos targetPos = playerPos.down();
        if (scaffoldMode == 0) { 
            if (!client.world.getBlockState(targetPos).isAir() || client.player.getVelocity().y >= 0) return;
        } else if (scaffoldMode == 1) { 
            if (!client.options.jumpKey.isPressed() || !client.world.getBlockState(targetPos).isAir()) return;
        } else if (scaffoldMode == 2) { 
            targetPos = playerPos.down().offset(client.player.getHorizontalFacing());
            if (!client.world.getBlockState(targetPos).isAir()) return;
        }
        int slot = -1;
        for (int i = 0; i < 9; i++) if (client.player.getInventory().getStack(i).getItem() instanceof BlockItem) { slot = i; break; }
        if (slot == -1) return;
        BlockPos neighbor = null; Direction face = null;
        for (Direction dir : Direction.values()) {
            if (dir == Direction.UP) continue; 
            BlockPos n = targetPos.offset(dir);
            if (!client.world.getBlockState(n).isAir()) { neighbor = n; face = dir.getOpposite(); break; }
        }
        if (neighbor != null) {
            Vec3d hitVec = new Vec3d(neighbor.getX() + 0.5 + face.getOffsetX() * 0.5, neighbor.getY() + 0.5 + face.getOffsetY() * 0.5, neighbor.getZ() + 0.5 + face.getOffsetZ() * 0.5);
            Vec3d eyePos = client.player.getEyePos();
            double dx = hitVec.x - eyePos.x; double dy = hitVec.y - eyePos.y; double dz = hitVec.z - eyePos.z;
            double dist = Math.sqrt(dx * dx + dz * dz);
            float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
            float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, dist)));
            float oldYaw = client.player.getYaw(); float oldPitch = client.player.getPitch(); int oldSlot = client.player.getInventory().selectedSlot;
            client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(targetYaw, targetPitch, client.player.isOnGround()));
            client.player.setYaw(targetYaw); client.player.setPitch(targetPitch); client.player.getInventory().selectedSlot = slot;
            client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, new BlockHitResult(hitVec, face, neighbor, false));
            client.player.setYaw(oldYaw); client.player.setPitch(oldPitch); client.player.getInventory().selectedSlot = oldSlot;
            client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(oldYaw, oldPitch, client.player.isOnGround()));
            lastScaffoldPlace = currentTime;
        }
    }

    private void drawLine2D(net.minecraft.client.gui.DrawContext context, float[] p1, float[] p2, int color) {
        int x1 = (int) p1[0], y1 = (int) p1[1], x2 = (int) p2[0], y2 = (int) p2[1];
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

    private float[] project2D(Vec3d pos, MinecraftClient client) {
        Camera camera = client.gameRenderer.getCamera(); Vec3d camPos = camera.getPos();
        double x = pos.x - camPos.x; double y = pos.y - camPos.y; double z = pos.z - camPos.z;
        Matrix4f viewMatrix = new Matrix4f().rotateX((float) Math.toRadians(camera.getPitch())).rotateY((float) Math.toRadians(camera.getYaw() + 180.0f));
        Matrix4f projMatrix = client.gameRenderer.getBasicProjectionMatrix((float) client.options.getFov().getValue());
        Vector4f vec = new Vector4f((float)x, (float)y, (float)z, 1.0f);
        vec.mul(viewMatrix); vec.mul(projMatrix);
        if (vec.w() <= 0.1f) return null;
        float screenX = (vec.x() / vec.w() * 0.5f + 0.5f) * client.getWindow().getScaledWidth();
        float screenY = (1.0f - (vec.y() / vec.w() * 0.5f + 0.5f)) * client.getWindow().getScaledHeight();
        if (screenX < -1000 || screenX > client.getWindow().getScaledWidth() + 1000 || screenY < -1000 || screenY > client.getWindow().getScaledHeight() + 1000) return null;
        return new float[]{screenX, screenY};
    }

    private void drawDiamond(net.minecraft.client.gui.DrawContext context, float x, float y, int size, int color) {
        for (int i = 0; i <= size; i++) context.fill((int)x - i, (int)y + i, (int)x + i, (int)y + i + 1, color);
        for (int i = 0; i <= size; i++) context.fill((int)x - i, (int)y - i, (int)x + i, (int)y - i + 1, color);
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
        if (r <= 0) return;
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
