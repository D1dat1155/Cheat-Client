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
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.glfw.GLFW;

public class CheatClient implements ClientModInitializer {
    
    // --- НАСТРОЙКИ МОДУЛЕЙ ---
    public static boolean watermarkEnabled = true;
    public static boolean autosprintEnabled = false; 
    public static boolean targetHudEnabled = true; 
    public static boolean espEnabled = true; 
    public static int espMode = 0; 
    public static boolean targetEspEnabled = true;
    public static int targetEspMode = 0; 

    // --- НАСТРОЙКИ KILLAURA ---
    public static boolean killAuraEnabled = false;
    public static float killAuraRange = 3.0f; // Дистанция в блоках
    public static int killAuraCps = 10;       // Ударов в секунду
    public static float rotationSpeed = 30.0f; // Скорость поворота камеры (чем больше, тем плавнее)
    private static LivingEntity killAuraTarget = null;
    private static long lastAttackTime = 0;

    // --- КООРДИНАТЫ HUD ---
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
            // Открытие меню
            while (guiKey.wasPressed()) client.setScreen(new ConfigScreen());
            
            // Автоспринт
            if (autosprintEnabled && client.player != null && client.currentScreen == null) {
                if (client.options.forwardKey.isPressed()) client.player.setSprinting(true);
            }
            if (hitTicks > 0) hitTicks--;

            // --- ЛОГИКА KILLAURA ---
            if (killAuraEnabled && client.player != null && client.world != null) {
                updateKillAura(client);
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (entity instanceof LivingEntity livingEntity) {
                targetEntity = livingEntity;
                lastHitTime = System.currentTimeMillis();
                hitTicks = 10;
            }
            return net.minecraft.util.ActionResult.PASS;
        });

        // ... (остальные регистрации команд чата и рендера HudRenderCallback остаются без изменений)
    }

    private void updateKillAura(MinecraftClient client) {
        // 1. Поиск цели
        if (killAuraTarget == null || !killAuraTarget.isAlive() || client.player.distanceTo(killAuraTarget) > killAuraRange) {
            killAuraTarget = findBestTarget(client);
        }

        if (killAuraTarget != null) {
            // 2. Плавная ротация камеры (Silent Aim)
            rotateToTarget(client, killAuraTarget);

            // 3. Нанесение удара с учетом CPS
            long currentTime = System.currentTimeMillis();
            long delay = 1000L / killAuraCps;
            if (currentTime - lastAttackTime >= delay) {
                // Проверяем, смотрит ли игрок на цель (для честности)
                if (client.player.canSee(killAuraTarget) && client.player.getAttackCooldownProgress(0.5f) >= 0.9f) {
                    client.interactionManager.attackEntity(client.player, killAuraTarget);
                    client.player.swingHand(client.player.getActiveHand());
                    lastAttackTime = currentTime;
                }
            }
        }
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

    private void rotateToTarget(MinecraftClient client, LivingEntity target) {
        Vec3d targetPos = target.getEyePos(); // Бьем в голову
        Vec3d playerPos = client.player.getEyePos();

        double dx = targetPos.x - playerPos.x;
        double dy = targetPos.y - playerPos.y;
        double dz = targetPos.z - playerPos.z;

        double distance = Math.sqrt(dx * dx + dz * dz);
        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, distance)));

        // Плавное изменение углов
        float yawDelta = MathHelper.wrapDegrees(targetYaw - client.player.getYaw());
        float pitchDelta = targetPitch - client.player.getPitch();

        // Ограничиваем скорость поворота
        float maxRotation = rotationSpeed;
        float newYaw = client.player.getYaw() + MathHelper.clamp(yawDelta, -maxRotation, maxRotation);
        float newPitch = client.player.getPitch() + MathHelper.clamp(pitchDelta, -maxRotation, maxRotation);

        // Устанавливаем углы
        client.player.setYaw(newYaw);
        client.player.setPitch(MathHelper.clamp(newPitch, -90.0F, 90.0F));
    }

    // ... (методы project2D, drawDiamond, drawLine, drawCircle остаются как в предыдущем коде)
    // ВАЖНО: Не забудь вставить их сюда, если ты копируешь только часть кода.
}
