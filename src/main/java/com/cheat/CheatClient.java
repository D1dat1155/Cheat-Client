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
    
    public static boolean watermarkEnabled = true;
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

    // KILLAURA
    public static boolean killAuraEnabled = false;
    public static float killAuraRange = 3.0f; 
    public static int killAuraCps = 10;       
    private static LivingEntity killAuraTarget = null;
    private static long lastAttackTime = 0;
    private static final Random random = new Random();

    public static boolean autoTotemEnabled = false;
    public static float autoTotemHealth = 10.0f;
    private static long lastTotemSwap = 0;

    public static int bindKillAura = GLFW.GLFW_KEY_UNKNOWN;
    public static int bindScaffold = GLFW.GLFW_KEY_UNKNOWN;
    public static int bindAutoTotem = GLFW.GLFW_KEY_UNKNOWN;
    private static boolean prevKeyKillAura = false;
    private static boolean prevKeyScaffold = false;
    private static boolean prevKeyTotem = false;

    public static String notificationText = "";
    public static long notificationEndTime = 0;
    public static void sendNotification(String text) {
        notificationText = text;
        notificationEndTime = System.currentTimeMillis() + 2000;
    }

    public static int watermarkX = 10;
    public static int watermarkY = 10;
    public static int targetHudX = 10;
    public static int targetHudY = 60;
    public static int activeModulesX = 10;
    public static int activeModulesY = 120; 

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

            if (fogEnabled) {
                int width = client.getWindow().getScaledWidth();
                int height = client.getWindow().getScaledHeight();
                for (int i = 0; i < 50; i++) {
                    int alpha = (int)((50 - i) / 50.0f * 150);
                    int color = (alpha << 24) | (fogColor & 0x00FFFFFF);
                    drawContext.drawBorder(i, i, width - i * 2, height - i * 2, color);
                }
            }

            if (System.currentTimeMillis() < notificationEndTime) {
                String text = "§b[D1dat] §f" + notificationText;
                int width = client.textRenderer.getWidth(text);
                int x = (client.getWindow().getScaledWidth() - width) / 2;
                int y = (client.getWindow().getScaledHeight() - 65);
                drawContext.fill(x - 4, y - 2, x + width + 4, y + 10, 0x90000000);
                drawContext.drawTextWithShadow(client.textRenderer, text, x, y, 0xFFFFFF);
            }

            List<String> activeModules = new ArrayList<>();
            if (killAuraEnabled) activeModules.add("KillAura");
            if (scaffoldEnabled) activeModules.add("Scaffold");
            if (autoTotemEnabled) activeModules.add("AutoTotem");
            if (espEnabled) activeModules.add("ESP");
            if (targetEspEnabled) activeModules.add("TargetESP");
            if (playerOutlineEnabled) activeModules.add("Outline");

            int moduleY = activeModulesY;
            drawContext.drawTextWithShadow(client.textRenderer, "Активно:", activeModulesX, moduleY - 12, 0xFF9B30FF);
            for (String mod : activeModules) {
                drawContext.drawTextWithShadow(client.textRenderer, "> " + mod, activeModulesX, moduleY, 0xFFFFFF);
                moduleY += 10;
            }

            // (Отрисовка GigaHat, ESP, Target ESP, Block Overlay, Jump Circle, Watermark, Target HUD остается без изменений, как в предыдущем коде)
            // ...
        });
    }

    // --- ИСПРАВЛЕННАЯ KILLAURA (ПО МОТИВАМ METEOR / GRIZZLY) ---
    private void updateKillAura(MinecraftClient client) {
        killAuraTarget = findBestTarget(client);
        if (killAuraTarget == null) return;

        long currentTime = System.currentTimeMillis();
        
        // Рандомизация задержки CPS (имитация человеческого ритма)
        int baseDelay = 1000 / killAuraCps;
        long randomizedDelay = baseDelay + random.nextInt(100) - 50;
        
        if (currentTime - lastAttackTime < Math.max(randomizedDelay, 55)) return;
        if (client.player.getAttackCooldownProgress(0.5f) < 0.9f) return;
        if (client.player.distanceTo(killAuraTarget) > killAuraRange) return;

        // Вычисляем идеальный угол
        Vec3d targetPos = killAuraTarget.getBoundingBox().getCenter();
        Vec3d playerEye = client.player.getEyePos();
        double dx = targetPos.x - playerEye.x;
        double dy = targetPos.y - playerEye.y;
        double dz = targetPos.z - playerEye.z;
        double distSq = dx * dx + dz * dz;

        float idealYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        float idealPitch = (float) (-Math.toDegrees(Math.atan2(dy, Math.sqrt(distSq))));

        // GCD Fix (округление до шага мыши, как в Meteor)
        float gcd = 0.15f;
        float finalYaw = Math.round(idealYaw / gcd) * gcd;
        float finalPitch = Math.round(idealPitch / gcd) * gcd;

        // Сохраняем текущие углы
        float oldYaw = client.player.getYaw();
        float oldPitch = client.player.getPitch();

        // 1. Отправляем пакет поворота (Silent Aim)
        client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(finalYaw, finalPitch, client.player.isOnGround()));

        // 2. Локально поворачиваем игрока для корректного хитбокса
        client.player.setYaw(finalYaw);
        client.player.setPitch(finalPitch);

        // 3. Наносим удар с анимацией (как в Meteor/Grizzly)
        client.interactionManager.attackEntity(client.player, killAuraTarget);
        client.player.swingHand(Hand.MAIN_HAND); // <--- ВОЗВРАЩАЕМ АНИМАЦИЮ

        // 4. Возвращаем камеру обратно
        client.player.setYaw(oldYaw);
        client.player.setPitch(oldPitch);

        // 5. Отправляем пакет возврата поворота (чтобы античит не видел резкого сброса)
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

    // ... (ОСТАЛЬНЫЕ МЕТОДЫ: handleBinds, updateAutoTotem, updateScaffold, drawLine2D, project2D, drawDiamond, drawLine, drawCircle оставь как в прошлом коде)
                                                                                      }
