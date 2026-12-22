package com.cheat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.Camera;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.glfw.GLFW;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class CheatClient implements ClientModInitializer {

    public static boolean watermarkEnabled = true;
    public static boolean arrayListEnabled = true;
    public static boolean keybindsHudEnabled = true;
    public static boolean positionHudEnabled = true;
    public static boolean compassEnabled = true;
    public static boolean armorHudEnabled = true;
    public static boolean noFireEnabled = true;
    public static boolean swordAnimEnabled = true;
    public static boolean freeCamEnabled = false;
    public static Vec3d freeCamPos = Vec3d.ZERO;
    public static float freeCamYaw = 0f, freeCamPitch = 0f;
    public static boolean freelookEnabled = false;
    public static float freelookYaw = 0f, freelookPitch = 0f;

    public static boolean swingAnimEnabled = false;
    public static int swingAnimMode = 0;
    public static float swingAnimIntensity = 1.0f;
    public static float swingHandRotX = 0f, swingHandRotY = 0f, swingHandRotZ = 0f;

    public static boolean swingPosEnabled = false;
    public static float swingPosX = 0f, swingPosY = 0f, swingPosZ = 0f;
    public static float swingRotX = 0f, swingRotY = 0f, swingRotZ = 0f;

    public static boolean customSkyEnabled = false;
    public static float skyAlpha = 0.35f;
    private static Identifier skyTexture = null;
    private static boolean skyTried = false;

    public static boolean hitParticlesEnabled = false;
    public static int hitParticleType = 0;
    public static int hitParticleCount = 5;

    // Hand Glow
    public static boolean handGlowEnabled = false;
    public static int handGlowColorIndex = 0;
    public static float handGlowIntensity = 0.55f;
    private static final int[] HAND_GLOW_COLORS = {
            0xFFFFFF, 0x3399FF, 0xFF3333, 0x9B30FF, 0x33FFFF, 0x33FF66
    };

    // Device Spoof / AntiBan
    public static boolean deviceSpoofEnabled = false;
    public static int deviceProfile = 0;
    public static String fakeDeviceId = "";
    public static boolean spoofUserAgent = true;
    private static final String[] DEVICE_BRANDS = {
            "vanilla", "fabric", "forge", "lunarclient:0.1.0", "feather"
    };
    private static final String[] DEVICE_UAS = {
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
            "Minecraft/1.21.1"
    };

    // Menu Glass / Theme
    public static int menuAccentColor = 0xFF8B5CF6;
    public static float menuGlowIntensity = 0.75f;
    public static boolean menuBlurEnabled = true;
    public static boolean menuLightTheme = true;

    public static boolean gigaHatEnabled = true;
    public static int gigaHatColor = 0x809B30FF;
    public static int gigaHatMode = 0;
    public static float gigaHatSize = 0.45f;
    public static float gigaHatSpeed = 1.0f;

    public static boolean jumpCircleEnabled = true;
    public static int jumpCircleColor = 0xFF9B30FF;
    public static int jumpTimer = 0;
    public static int jumpCircleTime = 20;
    public static float jumpCircleRadius = 1.5f;
    public static Vec3d jumpStartPos = new Vec3d(0, 0, 0);

    public static boolean viewModelEnabled = false;
    public static float viewModelX = 0.0f, viewModelY = 0.0f, viewModelZ = 0.0f;
    public static int viewModelDragX = 100, viewModelDragY = 100;

    public static boolean worldParticlesEnabled = false;
    public static int worldParticleType = 0;
    public static List<WorldParticle> particles = new ArrayList<>();

    public static boolean worldSnowEnabled = true;
    public static float snowRange = 25.0f;
    public static int snowCount = 150;
    public static float snowSize = 2.0f;
    private static float snowSpawnAccumulator = 0f;

    public static boolean hitSoundEnabled = true;
    public static int hitSoundType = 0;

    public static boolean chestEspEnabled = false;
    public static float chestEspRange = 32.0f;
    public static List<BlockPos> foundChests = new ArrayList<>();

    public static boolean xrayEnabled = false;
    public static float xrayRange = 80.0f;
    public static boolean showDiamond = true, showGold = true, showIron = true, showCoal = true;
    public static boolean showRedstone = true, showLapis = true, showEmerald = true, showDebris = true;
    public static List<BlockPos> foundOres = new ArrayList<>();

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

    public static boolean blockOverlayEnabled = true;
    public static int overlayColor = 0xFFFF9B30;
    public static int overlayAlpha = 80;

    public static boolean killAuraEnabled = false;
    public static float killAuraRange = 2.8f;
    public static int killAuraCps = 5;
    public static boolean noFriendDamageEnabled = true;
    public static boolean teamCheckEnabled = true;
    private static LivingEntity killAuraTarget = null;
    private static long lastAttackTime = 0;
    private static final Random random = new Random();

    public static boolean autoTotemEnabled = false;
    public static float autoTotemHealth = 10.0f;
    private static long lastTotemSwap = 0;

    public static int bindKillAura = GLFW.GLFW_KEY_UNKNOWN;
    public static int bindScaffold = GLFW.GLFW_KEY_UNKNOWN;
    public static int bindAutoTotem = GLFW.GLFW_KEY_UNKNOWN;
    public static int bindFreeCam = GLFW.GLFW_KEY_UNKNOWN;
    public static int bindFreelook = GLFW.GLFW_KEY_UNKNOWN;
    private static boolean prevKeyKillAura = false, prevKeyScaffold = false, prevKeyTotem = false;
    private static boolean prevKeyFreeCam = false, prevKeyFreelook = false;

    public static String notificationText = "";
    public static long notificationEndTime = 0;

    public static void sendNotification(String text) {
        notificationText = text;
        notificationEndTime = System.currentTimeMillis() + 2000;
    }

    public static int watermarkX = 10, watermarkY = 10;
    public static int targetHudX = 10, targetHudY = 60;
    public static int arrayListX = 10, arrayListY = 120;
    public static int keybindsX = 10, keybindsY = 200;
    public static int positionX = 10, positionY = 260;
    public static int armorX = 10, armorY = 300;
    public static int compassX = -1, compassY = 10;
    public static boolean musicHudEnabled = true;
    public static int musicHudX = 10, musicHudY = 340;

    public static String chatDraggingHud = null;
    public static double chatDragOffX = 0, chatDragOffY = 0;

    public static LivingEntity targetEntity = null;
    public static long lastHitTime = 0;
    public static int hitTicks = 0;

    private static float targetHudAnimHp = 0f;
    private static float targetHudAnimAlpha = 0f;
    private static String lastTargetName = "";

    private static long lastScaffoldPlace = 0, lastBlockScan = 0;
    private static KeyBinding guiKey;
    private static boolean freeCamInit = false;
    private static boolean freelookInit = false;

    public static int getHandGlowColor() {
        if (handGlowColorIndex < 0 || handGlowColorIndex >= HAND_GLOW_COLORS.length) {
            handGlowColorIndex = 0;
        }
        return HAND_GLOW_COLORS[handGlowColorIndex];
    }

    public static String getSpoofedBrand() {
        if (deviceProfile < 0 || deviceProfile >= DEVICE_BRANDS.length) return "vanilla";
        return DEVICE_BRANDS[deviceProfile];
    }

    public static String generateFakeDeviceId() {
        String chars = "ABCDEF0123456789";
        StringBuilder sb = new StringBuilder();
        java.util.Random r = new java.util.Random();
        for (int i = 0; i < 16; i++) {
            sb.append(chars.charAt(r.nextInt(chars.length())));
            if (i == 3 || i == 7 || i == 11) sb.append('-');
        }
        return sb.toString();
    }

    public static void applyDeviceSpoof() {
        if (!deviceSpoofEnabled) return;
        if (fakeDeviceId == null || fakeDeviceId.isEmpty()) {
            fakeDeviceId = generateFakeDeviceId();
        }
        if (spoofUserAgent) {
            String ua = DEVICE_UAS[Math.floorMod(deviceProfile, DEVICE_UAS.length)];
            System.setProperty("http.agent", ua + " | DeviceID=" + fakeDeviceId);
        }
    }

    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        applyDeviceSpoof();

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.cheatclient.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.cheatclient"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.currentScreen != null && client.currentScreen.getClass() == TitleScreen.class) client.setScreen(new CustomTitleScreen());
            while (guiKey.wasPressed()) client.setScreen(new ConfigScreen());
            TeamManager.tick(client);

            if (client.currentScreen instanceof ChatScreen) {
                long window = client.getWindow().getHandle();
                boolean leftDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
                boolean rightDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
                double mx = client.mouse.getX(), my = client.mouse.getY();
                if (chatDraggingHud != null) {
                    if (leftDown || rightDown) updateChatDrag(mx, my);
                    else stopChatDrag();
                } else if (leftDown || rightDown) {
                    tryStartChatDrag(mx, my, leftDown ? GLFW.GLFW_MOUSE_BUTTON_LEFT : GLFW.GLFW_MOUSE_BUTTON_RIGHT);
                }
            } else if (chatDraggingHud != null) stopChatDrag();

            if (freeCamEnabled && client.player != null && !freeCamInit) {
                freeCamPos = client.gameRenderer.getCamera().getPos();
                freeCamYaw = client.player.getYaw();
                freeCamPitch = client.player.getPitch();
                freeCamInit = true;
            }
            if (!freeCamEnabled) freeCamInit = false;
            if (freeCamEnabled && client.player != null) {
                float speed = 0.5f;
                Vec3d forward = Vec3d.fromPolar(freeCamPitch, freeCamYaw);
                Vec3d right = Vec3d.fromPolar(0f, freeCamYaw + 90f);
                Vec3d move = Vec3d.ZERO;
                if (client.options.forwardKey.isPressed()) move = move.add(forward);
                if (client.options.backKey.isPressed()) move = move.add(forward.multiply(-1));
                if (client.options.leftKey.isPressed()) move = move.add(right.multiply(-1));
                if (client.options.rightKey.isPressed()) move = move.add(right);
                if (client.options.jumpKey.isPressed()) move = move.add(0, speed, 0);
                if (client.options.sneakKey.isPressed()) move = move.add(0, -speed, 0);
                if (move.lengthSquared() > 0) freeCamPos = freeCamPos.add(move.normalize().multiply(speed));

                client.player.input.movementForward = 0f;
                client.player.input.movementSideways = 0f;
                client.player.input.jumping = false;
                client.player.input.sneaking = false;
                client.player.setSprinting(false);
            }

            if (freelookEnabled && client.player != null && !freelookInit) {
                freelookYaw = client.player.getYaw();
                freelookPitch = client.player.getPitch();
                freelookInit = true;
            }
            if (!freelookEnabled) freelookInit = false;

            if (autosprintEnabled && client.player != null && client.currentScreen == null) {
                if (client.options.forwardKey.isPressed()) client.player.setSprinting(true);
            }
            if (hitTicks > 0) hitTicks--;

            long currentTime = System.currentTimeMillis();
            if (currentTime - lastBlockScan > 1500) {
                lastBlockScan = currentTime;
                if (client.player != null && client.world != null) {
                    if (chestEspEnabled) {
                        foundChests.clear();
                        int r = (int) chestEspRange;
                        BlockPos pPos = client.player.getBlockPos();
                        for (BlockPos pos : BlockPos.iterate(pPos.add(-r, -10, -r), pPos.add(r, 10, r))) {
                            Block block = client.world.getBlockState(pos).getBlock();
                            if (block instanceof net.minecraft.block.ChestBlock || block instanceof net.minecraft.block.BarrelBlock || block instanceof net.minecraft.block.EnderChestBlock || block instanceof net.minecraft.block.ShulkerBoxBlock)
                                foundChests.add(pos.toImmutable());
                        }
                    } else foundChests.clear();

                    if (xrayEnabled) {
                        foundOres.clear();
                        int r = (int) Math.min(xrayRange, 40);
                        BlockPos pPos = client.player.getBlockPos();
                        for (BlockPos pos : BlockPos.iterate(pPos.add(-r, -20, -r), pPos.add(r, 20, r))) {
                            if (isSelectedOre(client.world.getBlockState(pos).getBlock()))
                                foundOres.add(pos.toImmutable());
                        }
                    } else foundOres.clear();
                }
            }

            if (worldSnowEnabled && client.player != null && client.world != null) {
                float range = Math.max(5f, snowRange);
                int targetPerSecond = Math.max(10, Math.min(snowCount, 400));
                snowSpawnAccumulator += targetPerSecond / 20f;
                int toSpawn = (int) snowSpawnAccumulator;
                snowSpawnAccumulator -= toSpawn;
                toSpawn = Math.min(toSpawn, 8);
                Vec3d p = client.player.getPos();
                for (int i = 0; i < toSpawn; i++) {
                    double x = p.x + (Math.random() - 0.5) * 2 * range;
                    double y = p.y + 2.0 + Math.random() * 12.0;
                    double z = p.z + (Math.random() - 0.5) * 2 * range;
                    double vx = (Math.random() - 0.5) * 0.02;
                    double vy = -0.02 - Math.random() * 0.03;
                    double vz = (Math.random() - 0.5) * 0.02;
                    client.particleManager.addParticle(ParticleTypes.SNOWFLAKE, x, y, z, vx, vy, vz);
                }
            } else snowSpawnAccumulator = 0f;

            if (worldParticlesEnabled && client.player != null && client.world != null) {
                if (particles.size() < 100 && Math.random() < 0.2) {
                    Vec3d pPos = client.player.getPos();
                    particles.add(new WorldParticle(new Vec3d(pPos.x + (Math.random() - 0.5) * 20, pPos.y + Math.random() * 6, pPos.z + (Math.random() - 0.5) * 20), worldParticleType));
                }
                Iterator<WorldParticle> it = particles.iterator();
                while (it.hasNext()) {
                    WorldParticle p = it.next();
                    p.update();
                    if (p.life <= 0) it.remove();
                }
            } else particles.clear();

            if (client.world != null && client.player != null) {
                if (weatherEnabled) client.world.setRainGradient(1.0f);
                else if (client.world.getRainGradient(1.0f) > 0 && !client.world.isRaining()) client.world.setRainGradient(0.0f);
                for (PlayerEntity p : client.world.getPlayers()) p.setGlowing(playerOutlineEnabled);
                client.player.setGlowing(playerOutlineEnabled);
            }

            if (jumpCircleEnabled && client.player != null) {
                if (!client.player.isOnGround() && client.player.getVelocity().y > 0 && jumpTimer <= 0) {
                    jumpTimer = jumpCircleTime;
                    jumpStartPos = client.player.getPos();
                }
                if (jumpTimer > 0) jumpTimer--;
            } else jumpTimer = 0;

            if (killAuraEnabled && client.player != null && client.world != null) updateKillAura(client);
            if (scaffoldEnabled && client.player != null && client.world != null) updateScaffold(client);
            if (autoTotemEnabled && client.player != null) updateAutoTotem(client);
            if (client.currentScreen == null) handleBinds(client);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (noFriendDamageEnabled && teamCheckEnabled && TeamManager.isTeammate(entity)) return net.minecraft.util.ActionResult.FAIL;
            if (entity instanceof LivingEntity livingEntity) {
                targetEntity = livingEntity;
                lastHitTime = System.currentTimeMillis();
                hitTicks = 10;
                lastTargetName = livingEntity.getName().getString();
                if (hitSoundEnabled) playHitSound(player);
                spawnHitParticles(livingEntity);
            }
            return net.minecraft.util.ActionResult.PASS;
        });

        ClientSendMessageEvents.ALLOW_CHAT.register((message) -> {
            if (message.startsWith(".vm ")) {
                String[] p = message.split(" ");
                if (p.length == 4) {
                    try {
                        viewModelX = Float.parseFloat(p[1]);
                        viewModelY = Float.parseFloat(p[2]);
                        viewModelZ = Float.parseFloat(p[3]);
                        sendNotification("View Model: X=" + viewModelX + " Y=" + viewModelY + " Z=" + viewModelZ);
                        ConfigManager.save();
                    } catch (Exception ignored) {}
                }
                return false;
            }
            return true;
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null || client.options.hudHidden) return;
            if (client.currentScreen instanceof ConfigScreen) return;

            if (customSkyEnabled) drawCustomSky(drawContext, client);

            float tickDelta = tickCounter.getTickDelta(false);
            long time = System.currentTimeMillis();

            if (chestEspEnabled) for (BlockPos pos : foundChests) drawBlockBox(drawContext, pos, client, 0xFF00FFFF);
            if (xrayEnabled) for (BlockPos pos : foundOres) drawBlockBox(drawContext, pos, client, getOreColor(client.world.getBlockState(pos).getBlock()));
            if (worldParticlesEnabled) for (WorldParticle p : particles) {
                float[] sp = project2D(p.pos, client);
                if (sp != null) drawWorldParticle(drawContext, (int) sp[0], (int) sp[1], p.type, (int) (p.life * 255));
            }

            if (System.currentTimeMillis() < notificationEndTime) {
                String text = "§b[D1dat] §f" + notificationText;
                int width = client.textRenderer.getWidth(text);
                int x = (client.getWindow().getScaledWidth() - width) / 2;
                int y = (client.getWindow().getScaledHeight() - 65);
                drawContext.fill(x - 4, y - 2, x + width + 4, y + 10, 0x90000000);
                drawContext.drawTextWithShadow(client.textRenderer, text, x, y, 0xFFFFFF);
            }

            if (compassEnabled) {
                int cx = (compassX >= 0) ? compassX : client.getWindow().getScaledWidth() / 2;
                int cy = compassY;
                drawContext.fill(cx - 100, cy, cx + 100, cy + 14, 0x90000000);
                drawContext.drawBorder(cx - 100, cy, 200, 14, 0xFF9B30FF);
                String[] dirs = {"Ю", "ЮЗ", "З", "СЗ", "С", "СВ", "В", "ЮВ"};
                float[] angles = {0, 45, 90, 135, 180, 225, 270, 315};
                float pYaw = MathHelper.wrapDegrees(client.player.getYaw());
                for (int i = 0; i < dirs.length; i++) {
                    float diff = MathHelper.wrapDegrees(angles[i] - pYaw);
                    if (Math.abs(diff) < 90)
                        drawContext.drawCenteredTextWithShadow(client.textRenderer, dirs[i], cx + (int) (diff * 1.5f), cy + 3, 0xFFFFFF);
                }
                drawContext.fill(cx, cy, cx + 1, cy + 14, 0xFFFF0000);
            }

            List<String> active = new ArrayList<>();
            if (killAuraEnabled) active.add("KillAura");
            if (scaffoldEnabled) active.add("Scaffold");
            if (autoTotemEnabled) active.add("AutoTotem");
            if (espEnabled) active.add("ESP");
            if (targetEspEnabled) active.add("TargetESP");
            if (playerOutlineEnabled) active.add("Outline");
            if (gigaHatEnabled) active.add("GigaHat");
            if (weatherEnabled) active.add("Weather");
            if (fogEnabled) active.add("Fog");
            if (noFireEnabled) active.add("NoFire");
            if (worldParticlesEnabled) active.add("Particles");
            if (viewModelEnabled) active.add("ViewModel");
            if (chestEspEnabled) active.add("ChestESP");
            if (xrayEnabled) active.add("X-Ray");
            if (worldSnowEnabled) active.add("Snow");
            if (freeCamEnabled) active.add("FreeCam");
            if (freelookEnabled) active.add("Freelook");
            if (swingAnimEnabled) active.add("SwingAnim");
            if (customSkyEnabled) active.add("CustomSky");
            if (hitParticlesEnabled) active.add("HitParticles");
            if (jumpCircleEnabled) active.add("JumpCircle");
            if (handGlowEnabled) active.add("HandGlow");
            if (deviceSpoofEnabled) active.add("AntiBan");

            if (arrayListEnabled) {
                int ay = arrayListY;
                drawContext.fill(arrayListX, ay - 12, arrayListX + 80, ay - 2, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, "Active", arrayListX + 5, ay - 10, 0xFFFFFF);
                for (String mod : active) {
                    int w = client.textRenderer.getWidth(mod) + 10;
                    drawContext.fill(arrayListX, ay, arrayListX + w, ay + 10, 0x90000000);
                    drawContext.fill(arrayListX, ay, arrayListX + 2, ay + 10, 0xFF9B30FF);
                    drawContext.drawTextWithShadow(client.textRenderer, "• " + mod, arrayListX + 4, ay, 0xFFFFFF);
                    ay += 10;
                }
            }

            if (keybindsHudEnabled) {
                List<String> bindsList = new ArrayList<>();
                if (bindKillAura > 0) bindsList.add("KillAura: " + InputUtil.fromKeyCode(bindKillAura, 0).getLocalizedText().getString());
                if (bindScaffold > 0) bindsList.add("Scaffold: " + InputUtil.fromKeyCode(bindScaffold, 0).getLocalizedText().getString());
                if (bindAutoTotem > 0) bindsList.add("AutoTotem: " + InputUtil.fromKeyCode(bindAutoTotem, 0).getLocalizedText().getString());
                if (bindFreeCam > 0) bindsList.add("FreeCam: " + InputUtil.fromKeyCode(bindFreeCam, 0).getLocalizedText().getString());
                if (bindFreelook > 0) bindsList.add("Freelook: " + InputUtil.fromKeyCode(bindFreelook, 0).getLocalizedText().getString());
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

            if (positionHudEnabled) {
                String posText = String.format("%.0f / %.0f / %.0f", client.player.getX(), client.player.getY(), client.player.getZ());
                drawContext.fill(positionX, positionY - 2, positionX + 70, positionY + 20, 0x90000000);
                drawContext.drawBorder(positionX, positionY - 2, 70, 22, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, "Position", positionX + 4, positionY, 0xAAAAAA);
                drawContext.drawTextWithShadow(client.textRenderer, posText, positionX + 4, positionY + 10, 0xFFFFFF);
            }

            if (armorHudEnabled) {
                int ax = armorX, ay = armorY;
                for (int i = 3; i >= 0; i--) {
                    ItemStack stack = client.player.getInventory().getArmorStack(i);
                    if (!stack.isEmpty()) {
                        drawContext.drawItem(stack, ax, ay);
                        drawContext.drawItemInSlot(client.textRenderer, stack, ax, ay);
                        ax += 18;
                    }
                }
                ItemStack offhand = client.player.getOffHandStack();
                if (!offhand.isEmpty()) {
                    drawContext.drawItem(offhand, ax, ay);
                    drawContext.drawItemInSlot(client.textRenderer, offhand, ax, ay);
                }
            }

            if (client.currentScreen instanceof ConfigScreen && ((ConfigScreen) client.currentScreen).currentTab == 1 && viewModelEnabled) {
                drawContext.fill(viewModelDragX, viewModelDragY, viewModelDragX + 60, viewModelDragY + 20, 0x90000000);
                drawContext.drawBorder(viewModelDragX, viewModelDragY, 60, 20, 0xFFFF00FF);
                drawContext.drawTextWithShadow(client.textRenderer, "View Model", viewModelDragX + 5, viewModelDragY + 6, 0xFFFFFF);
            }

            if (gigaHatEnabled && client.player != null) {
                Vec3d playerPos = client.player.getLerpedPos(tickDelta);
                double headY = playerPos.y + client.player.getHeight() + 0.08;
                float size = CheatClient.gigaHatSize;
                float speed = CheatClient.gigaHatSpeed;
                float rot = (float) ((System.currentTimeMillis() % 36000) / 1000.0 * speed);
                int segments = 8;
                int rings = 3;
                for (int r = 0; r <= rings; r++) {
                    float prog = (float) r / rings;
                    float rad = size * (1.0f - prog * 0.8f) * (1.0f + 0.05f * (float) Math.sin(System.currentTimeMillis() / 200.0));
                    double y = headY + 0.65 * prog;
                    float[] prev = null;
                    for (int i = 0; i <= segments; i++) {
                        double ang = rot + (i / (double) segments) * Math.PI * 2;
                        float[] p = project2D(new Vec3d(playerPos.x + Math.cos(ang) * rad, y, playerPos.z + Math.sin(ang) * rad), client);
                        if (p != null) {
                            if (prev != null) drawLine2D(drawContext, prev, p, gigaHatColor);
                            prev = p;
                        } else prev = null;
                    }
                }
                for (int i = 0; i < segments; i++) {
                    double ang = rot + (i / (double) segments) * Math.PI * 2;
                    float[] prev = null;
                    for (int r = 0; r <= rings; r++) {
                        float prog = (float) r / rings;
                        float rad = size * (1.0f - prog * 0.8f);
                        double y = headY + 0.65 * prog;
                        float[] p = project2D(new Vec3d(playerPos.x + Math.cos(ang) * rad, y, playerPos.z + Math.sin(ang) * rad), client);
                        if (p != null) {
                            if (prev != null) drawLine2D(drawContext, prev, p, gigaHatColor);
                            prev = p;
                        } else prev = null;
                    }
                }
            }

            if (espEnabled) {
                for (Entity entity : client.world.getEntities()) {
                    if (entity instanceof LivingEntity living && entity != client.player && entity.isAlive()) {
                        if (client.player.distanceTo(entity) > 128) continue;
                        if (espMode == 0) {
                            Vec3d lerpedPos = entity.getLerpedPos(tickDelta);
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
                                if (p == null) {
                                    valid = false;
                                    break;
                                }
                                minX = Math.min(minX, p[0]);
                                minY = Math.min(minY, p[1]);
                                maxX = Math.max(maxX, p[0]);
                                maxY = Math.max(maxY, p[1]);
                            }
                            if (valid) {
                                int color = entity instanceof PlayerEntity ? 0xFFFF0000 : 0xFFFF00FF;
                                int w = (int) (maxX - minX), h = (int) (maxY - minY);
                                drawContext.drawBorder((int) minX, (int) minY, w, h, color);
                                float hp = living.getHealth() / living.getMaxHealth();
                                int hpHeight = (int) (h * hp);
                                drawContext.fill((int) minX - 4, (int) minY, (int) minX - 2, (int) minY + h, 0xFF333333);
                                drawContext.fill((int) minX - 4, (int) minY + h - hpHeight, (int) minX - 2, (int) minY + h, 0xFF00FF00);
                                drawContext.drawTextWithShadow(client.textRenderer, entity.getName().getString(), (int) minX, (int) minY - 20, 0xFFFFFF);
                                drawContext.drawTextWithShadow(client.textRenderer, String.format("%.0fm", client.player.distanceTo(entity)), (int) minX, (int) minY - 10, color);
                            }
                        } else if (espMode == 1) drawSkeletonESP(drawContext, living, tickDelta, client);
                    }
                }
            }

            if (targetEspEnabled && targetEntity != null && targetEntity.isAlive()) {
                long timeSince = System.currentTimeMillis() - lastHitTime;
                if (timeSince < 5000) {
                    Vec3d lerpedPos = targetEntity.getLerpedPos(tickDelta);
                    float alpha = 1.0f - (timeSince / 5000.0f);
                    int color = ((int) (alpha * 255) << 24) | 0x9B30FF;
                    if (targetEspMode == 0) {
                        double timeSec = time / 1000.0;
                        for (int i = 0; i < 4; i++) {
                            double angle = timeSec * 2.0 + (i * Math.PI / 2);
                            double y = lerpedPos.y + targetEntity.getHeight() / 2 + Math.sin(timeSec * 3.0 + i) * 0.4;
                            float[] p = project2D(new Vec3d(lerpedPos.x + Math.cos(angle) * 0.8, y, lerpedPos.z + Math.sin(angle) * 0.8), client);
                            if (p != null) {
                                int radius = 4 + (int) (Math.sin(timeSec * 5.0 + i) * 2);
                                drawFilledCircle(drawContext, (int) p[0], (int) p[1], radius, color);
                                drawFilledCircle(drawContext, (int) p[0], (int) p[1], radius - 1, 0xFFFFFFFF);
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
                                drawContext.fill((int) p[0], (int) p[1], (int) p[0] + 2, (int) p[1] + 2, color);
                                prev = p;
                            } else prev = null;
                        }
                    } else if (targetEspMode == 2) {
                        float[] p = project2D(lerpedPos.add(0, targetEntity.getHeight() + 0.3, 0), client);
                        if (p != null) {
                            drawDiamond(drawContext, p[0], p[1], 5, color);
                            drawDiamond(drawContext, p[0], p[1], 3, 0xFFFFFFFF);
                            drawContext.fill((int) p[0], (int) p[1] + 5, (int) p[0] + 1, (int) p[1] + 15, color);
                        }
                    }
                }
            }

            if (blockOverlayEnabled && client.crosshairTarget != null && client.crosshairTarget.getType() == HitResult.Type.BLOCK) {
                BlockPos pos = ((BlockHitResult) client.crosshairTarget).getBlockPos();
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
                    if (pts[i] == null) {
                        valid = false;
                        break;
                    }
                }
                if (valid) {
                    int outlineColor = 0xFF000000 | (overlayColor & 0x00FFFFFF);
                    drawLine2D(drawContext, pts[0], pts[1], outlineColor);
                    drawLine2D(drawContext, pts[1], pts[2], outlineColor);
                    drawLine2D(drawContext, pts[2], pts[3], outlineColor);
                    drawLine2D(drawContext, pts[3], pts[0], outlineColor);
                    drawLine2D(drawContext, pts[4], pts[5], outlineColor);
                    drawLine2D(drawContext, pts[5], pts[6], outlineColor);
                    drawLine2D(drawContext, pts[6], pts[7], outlineColor);
                    drawLine2D(drawContext, pts[7], pts[4], outlineColor);
                    drawLine2D(drawContext, pts[0], pts[4], outlineColor);
                    drawLine2D(drawContext, pts[1], pts[5], outlineColor);
                    drawLine2D(drawContext, pts[2], pts[6], outlineColor);
                    drawLine2D(drawContext, pts[3], pts[7], outlineColor);
                    float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
                    for (float[] p : pts) {
                        minX = Math.min(minX, p[0]);
                        minY = Math.min(minY, p[1]);
                        maxX = Math.max(maxX, p[0]);
                        maxY = Math.max(maxY, p[1]);
                    }
                    drawContext.fill((int) minX, (int) minY, (int) maxX, (int) maxY, (overlayAlpha << 24) | (overlayColor & 0x00FFFFFF));
                }
            }

            if (jumpCircleEnabled && jumpTimer > 0) {
                int total = Math.max(1, CheatClient.jumpCircleTime);
                float prog = 1.0f - (float) jumpTimer / total;
                float rad = 0.1f + prog * CheatClient.jumpCircleRadius;
                int alpha = (int) ((1.0f - prog) * 255);
                int color = (alpha << 24) | (jumpCircleColor & 0x00FFFFFF);
                int seg = 16;
                float[] prev = null;
                for (int i = 0; i <= seg; i++) {
                    double ang = (i / (double) seg) * Math.PI * 2;
                    float[] p = project2D(new Vec3d(jumpStartPos.x + Math.cos(ang) * rad, jumpStartPos.y + 0.05, jumpStartPos.z + Math.sin(ang) * rad), client);
                    if (p != null) {
                        if (prev != null) drawLine2D(drawContext, prev, p, color);
                        prev = p;
                    } else prev = null;
                }
                float rad2 = rad * 0.7f;
                int alpha2 = alpha / 2;
                int color2 = (alpha2 << 24) | (jumpCircleColor & 0x00FFFFFF);
                prev = null;
                for (int i = 0; i <= seg; i++) {
                    double ang = (i / (double) seg) * Math.PI * 2;
                    float[] p = project2D(new Vec3d(jumpStartPos.x + Math.cos(ang) * rad2, jumpStartPos.y + 0.05, jumpStartPos.z + Math.sin(ang) * rad2), client);
                    if (p != null) {
                        if (prev != null) drawLine2D(drawContext, prev, p, color2);
                        prev = p;
                    } else prev = null;
                }
            }

            if (watermarkEnabled) {
                String t1 = "D1dat Client", t2 = "| " + client.getCurrentFps() + " FPS";
                int w = client.textRenderer.getWidth(t1) + client.textRenderer.getWidth(t2) + 15;
                drawContext.fill(watermarkX, watermarkY, watermarkX + w, watermarkY + 14, 0x90000000);
                drawContext.fill(watermarkX, watermarkY, watermarkX + 2, watermarkY + 14, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, t1, watermarkX + 6, watermarkY + 3, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, t2, watermarkX + 6 + client.textRenderer.getWidth(t1) + 4, watermarkY + 3, 0xFFFFFF);
            }

            boolean hasTarget = targetEntity != null && targetEntity.isAlive() && (System.currentTimeMillis() - lastHitTime < 5000);
            if (hasTarget) {
                lastTargetName = targetEntity.getName().getString();
                float hpRatio = Math.max(0f, Math.min(1f, targetEntity.getHealth() / targetEntity.getMaxHealth()));
                targetHudAnimHp += (hpRatio - targetHudAnimHp) * 0.18f;
                targetHudAnimAlpha += (1f - targetHudAnimAlpha) * 0.18f;
            } else {
                targetHudAnimAlpha += (0f - targetHudAnimAlpha) * 0.15f;
                targetHudAnimHp += (0f - targetHudAnimHp) * 0.15f;
            }
            if (targetHudEnabled && targetHudAnimAlpha > 0.02f) drawModernTargetHud(drawContext, client, targetHudAnimAlpha, targetHudAnimHp);

            if (musicHudEnabled && MusicManager.hasTrack()) drawMusicHud(drawContext, client);
        });
    }

    private static void spawnHitParticles(LivingEntity entity) {
        if (!hitParticlesEnabled) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;
        ParticleEffect effect = switch (hitParticleType) {
            case 0 -> ParticleTypes.CRIT;
            case 1 -> ParticleTypes.ENCHANTED_HIT;
            case 2 -> ParticleTypes.FLAME;
            case 3 -> ParticleTypes.HEART;
            default -> ParticleTypes.TOTEM_OF_UNDYING;
        };
        int count = Math.max(1, Math.min(hitParticleCount, 30));
        Vec3d center = entity.getBoundingBox().getCenter();
        for (int i = 0; i < count; i++) {
            double dx = (Math.random() - 0.5) * 0.8;
            double dy = (Math.random() - 0.5) * 0.8;
            double dz = (Math.random() - 0.5) * 0.8;
            client.particleManager.addParticle(effect, center.x + dx, center.y + dy, center.z + dz,
                    (Math.random() - 0.5) * 0.1, Math.random() * 0.1, (Math.random() - 0.5) * 0.1);
        }
    }

    public static Identifier getSkyTexture(MinecraftClient client) {
        if (skyTexture != null) return skyTexture;
        if (skyTried) return null;
        skyTried = true;
        try {
            File dir = new File(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().toFile(), "d1dat");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, "sky.png");
            if (!file.exists()) return null;
            NativeImage image;
            try (FileInputStream fis = new FileInputStream(file)) {
                image = NativeImage.read(fis);
            }
            skyTexture = Identifier.of("d1dat", "sky");
            client.getTextureManager().registerTexture(skyTexture, new NativeImageBackedTexture(image));
            return skyTexture;
        } catch (Throwable t) {
            return null;
        }
    }

    private void drawCustomSky(DrawContext context, MinecraftClient client) {
        if (client.player == null) return;
        if (client.player.getPitch() > -15f) return;
        Identifier tex = getSkyTexture(client);
        if (tex == null) return;
        int alpha = Math.max(0, Math.min(255, (int) (skyAlpha * 255)));
        if (alpha <= 0) return;
        int w = client.getWindow().getScaledWidth();
        int h = client.getWindow().getScaledHeight();
        context.setShaderColor(1f, 1f, 1f, skyAlpha);
        context.drawTexture(tex, 0, 0, w, h, 0f, 0f, 512, 512, 512, 512);
        context.setShaderColor(1f, 1f, 1f, 1f);
    }

    private void drawModernTargetHud(DrawContext context, MinecraftClient client, float alpha, float animHp) {
        int x = targetHudX, y = targetHudY;
        int w = 144, h = 46;
        int a = Math.max(0, Math.min(255, (int) (alpha * 255)));
        int bgCol = (a << 24) | 0x121018;
        int borderCol = (a << 24) | 0x9B30FF;
        int avatarBg = (a << 24) | 0x2A1B3D;
        int barBg = (a << 24) | 0x231F30;

        drawRoundedRect(context, x + 1, y + 1, w, h, 9, ((int) (a * 0.35f) << 24));
        drawRoundedRect(context, x, y, w, h, 8, borderCol);
        drawRoundedRect(context, x + 1, y + 1, w - 2, h - 2, 7, bgCol);
        drawRoundedRect(context, x + 6, y + 6, 34, 34, 6, avatarBg);
        context.drawBorder(x + 6, y + 6, 34, 34, borderCol);
        String initial = lastTargetName.isEmpty() ? "?" : lastTargetName.substring(0, 1).toUpperCase();
        context.drawCenteredTextWithShadow(client.textRenderer, initial, x + 23, y + 18, (a << 24) | 0xC45CFF);

        String name = lastTargetName;
        if (name.length() > 12) name = name.substring(0, 11) + "…";
        context.drawTextWithShadow(client.textRenderer, name, x + 46, y + 6, (a << 24) | 0xFFFFFF);

        String distStr = "0m";
        if (targetEntity != null && client.player != null) distStr = String.format("%.1fm", client.player.distanceTo(targetEntity));
        int dw = client.textRenderer.getWidth(distStr);
        context.drawTextWithShadow(client.textRenderer, distStr, x + w - dw - 8, y + 6, (a << 24) | 0xAAAAAA);

        int barX = x + 46, barY = y + 20, barW = 90, barH = 8;
        drawRoundedRect(context, barX, barY, barW, barH, 4, barBg);
        int fillW = Math.max(0, Math.min(barW, (int) (barW * animHp)));
        if (fillW > 0) {
            int hpColor = animHp > 0.6f ? 0xFF4CFF6A : (animHp > 0.3f ? 0xFFFFC83D : 0xFFFF4C4C);
            drawRoundedRect(context, barX, barY, fillW, barH, 4, (a << 24) | (hpColor & 0x00FFFFFF));
            context.fill(barX + 2, barY + 1, barX + Math.max(2, fillW - 2), barY + 2, (a << 24) | 0x55FFFFFF);
        }
        String hpText = "HP: " + String.format("%.1f", animHp * 20f);
        context.drawTextWithShadow(client.textRenderer, hpText, x + 46, y + 32, (a << 24) | 0xB9B4D0);
    }

    private static boolean inRect(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static void drawRoundedRect(DrawContext context, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        if (r <= 0) {
            context.fill(x, y, x + w, y + h, color);
            return;
        }
        r = Math.min(r, Math.min(w / 2, h / 2));
        if (r > 6) r = 6;
        for (int i = 0; i < r; i++) {
            int dy = r - i;
            int inset = r - (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            context.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
        }
        if (h > r * 2) context.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            int dy = i + 1;
            int inset = r - (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            context.fill(x + inset, y + h - r + i, x + w - inset, y + h - r + i + 1, color);
        }
    }

    private void drawMusicHud(DrawContext context, MinecraftClient client) {
        int x = musicHudX, y = musicHudY;
        int w = 190, h = 58;
        drawRoundedRect(context, x, y, w, h, 8, 0xFF9B30FF);
        drawRoundedRect(context, x + 1, y + 1, w - 2, h - 2, 7, 0xE8121118);
        drawRoundedRect(context, x + 6, y + 7, 42, 42, 6, 0xFF2A1B3D);
        context.drawBorder(x + 6, y + 7, 42, 42, 0xFF9B30FF);
        context.drawCenteredTextWithShadow(client.textRenderer, "♫", x + 27, y + 22, 0xFFC45CFF);
        String cur = MusicManager.getCurrentName();
        String title = cur, artist = "";
        int dash = cur.indexOf(" - ");
        if (dash > 0) {
            title = cur.substring(0, dash);
            artist = cur.substring(dash + 3);
        }
        if (title.length() > 17) title = title.substring(0, 16) + "…";
        if (artist.length() > 20) artist = artist.substring(0, 19) + "…";
        context.drawTextWithShadow(client.textRenderer, title, x + 54, y + 7, 0xFFE6E4F0);
        context.drawTextWithShadow(client.textRenderer, artist, x + 54, y + 18, 0xFF8A869C);
        context.fill(x + 54, y + 30, x + 180, y + 33, 0xFF2E2B3D);
        int pw = (int) (126 * MusicManager.getProgress());
        context.fill(x + 54, y + 30, x + 54 + pw, y + 33, 0xFF9B30FF);
        drawRoundedRect(context, x + 54, y + 38, 20, 14, 3, 0xFF2A2738);
        context.drawCenteredTextWithShadow(client.textRenderer, "|<", x + 64, y + 41, 0xFFFFFF);
        drawRoundedRect(context, x + 76, y + 38, 20, 14, 3, 0xFF2A2738);
        context.drawCenteredTextWithShadow(client.textRenderer, MusicManager.isPlaying() ? "||" : ">", x + 86, y + 41, 0xFFFFFF);
        drawRoundedRect(context, x + 98, y + 38, 20, 14, 3, 0xFF2A2738);
        context.drawCenteredTextWithShadow(client.textRenderer, ">|", x + 108, y + 41, 0xFFFFFF);
        drawRoundedRect(context, x + 120, y + 38, 20, 14, 3, 0xFF2A2738);
        context.drawCenteredTextWithShadow(client.textRenderer, "X", x + 130, y + 41, 0xFFFFFF);
    }

    public static class HudBox {
        public String id, name;
        public int x, y, w, h;

        public HudBox(String id, String name, int x, int y, int w, int h) {
            this.id = id;
            this.name = name;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }
    }

    public static List<HudBox> getHudBoxes(MinecraftClient client) {
        List<HudBox> boxes = new ArrayList<>();
        if (watermarkEnabled) {
            String t1 = "D1dat Client", t2 = "| " + client.getCurrentFps() + " FPS";
            int w = client.textRenderer.getWidth(t1) + client.textRenderer.getWidth(t2) + 15;
            boxes.add(new HudBox("watermark", "Ватермарка", watermarkX, watermarkY, Math.max(w, 80), 16));
        }
        if (targetHudEnabled) boxes.add(new HudBox("targetHud", "Target HUD", targetHudX, targetHudY, 144, 46));
        if (arrayListEnabled) boxes.add(new HudBox("arrayList", "Список модулей", arrayListX, arrayListY - 12, 90, 110));
        if (keybindsHudEnabled) boxes.add(new HudBox("keybinds", "Клавиши", keybindsX, keybindsY - 12, 90, 48));
        if (positionHudEnabled) boxes.add(new HudBox("position", "Координаты", positionX, positionY - 2, 72, 24));
        if (armorHudEnabled) boxes.add(new HudBox("armor", "Броня", armorX, armorY - 2, 92, 24));
        if (compassEnabled) {
            int cx = (compassX >= 0) ? compassX : client.getWindow().getScaledWidth() / 2;
            boxes.add(new HudBox("compass", "Компас", cx - 100, compassY, 200, 16));
        }
        if (viewModelEnabled) boxes.add(new HudBox("viewModel", "View Model", viewModelDragX, viewModelDragY, 60, 20));
        if (musicHudEnabled && MusicManager.hasTrack()) boxes.add(new HudBox("musicHud", "Плеер", musicHudX, musicHudY, 190, 58));
        return boxes;
    }

    public static boolean tryStartChatDrag(double mx, double my, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT && button != GLFW.GLFW_MOUSE_BUTTON_RIGHT) return false;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return false;
        if (musicHudEnabled && MusicManager.hasTrack()) {
            int bx = musicHudX, by = musicHudY;
            if (inRect(mx, my, bx + 54, by + 38, 20, 14)) { MusicManager.prevTrack(); return true; }
            if (inRect(mx, my, bx + 76, by + 38, 20, 14)) { MusicManager.togglePause(); return true; }
            if (inRect(mx, my, bx + 98, by + 38, 20, 14)) { MusicManager.nextTrack(); return true; }
            if (inRect(mx, my, bx + 120, by + 38, 20, 14)) { MusicManager.stop(); return true; }
        }
        List<HudBox> boxes = getHudBoxes(client);
        for (int i = boxes.size() - 1; i >= 0; i--) {
            HudBox b = boxes.get(i);
            if (mx >= b.x && mx <= b.x + b.w && my >= b.y && my <= b.y + b.h) {
                chatDraggingHud = b.id;
                chatDragOffX = mx - b.x;
                chatDragOffY = my - b.y;
                return true;
            }
        }
        return false;
    }

    public static boolean updateChatDrag(double mx, double my) {
        if (chatDraggingHud == null) return false;
        int nx = (int) (mx - chatDragOffX), ny = (int) (my - chatDragOffY);
        switch (chatDraggingHud) {
            case "watermark" -> { watermarkX = nx; watermarkY = ny; }
            case "targetHud" -> { targetHudX = nx; targetHudY = ny; }
            case "arrayList" -> { arrayListX = nx; arrayListY = ny + 12; }
            case "keybinds" -> { keybindsX = nx; keybindsY = ny + 12; }
            case "position" -> { positionX = nx; positionY = ny + 2; }
            case "armor" -> { armorX = nx; armorY = ny + 2; }
            case "compass" -> { compassX = nx + 100; compassY = ny; }
            case "musicHud" -> { musicHudX = nx; musicHudY = ny; }
            case "viewModel" -> {
                viewModelDragX = nx;
                viewModelDragY = ny;
                MinecraftClient client = MinecraftClient.getInstance();
                viewModelX = (viewModelDragX - (client.getWindow().getScaledWidth() / 2.0f)) / 100.0f;
                viewModelY = (viewModelDragY - (client.getWindow().getScaledHeight() / 2.0f)) / 100.0f;
            }
        }
        return true;
    }

    public static boolean stopChatDrag() {
        if (chatDraggingHud == null) return false;
        chatDraggingHud = null;
        ConfigManager.save();
        return true;
    }

    public static void renderChatDragOverlay(DrawContext context, int mouseX, int mouseY) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        List<HudBox> boxes = getHudBoxes(client);
        for (HudBox b : boxes) {
            boolean active = b.id.equals(chatDraggingHud);
            boolean hover = mouseX >= b.x && mouseX <= b.x + b.w && mouseY >= b.y && mouseY <= b.y + b.h;
            int borderCol = active ? 0xFF00FF00 : (hover ? 0xFF9B30FF : 0x909B30FF);
            context.drawBorder(b.x, b.y, b.w, b.h, borderCol);
            if (active || hover) {
                int tw = client.textRenderer.getWidth(b.name) + 6;
                context.fill(b.x, Math.max(0, b.y - 11), b.x + tw, b.y, 0xDD000000);
                context.drawTextWithShadow(client.textRenderer, b.name, b.x + 3, Math.max(0, b.y - 9), 0xFFFFFF);
            }
        }
    }

    private void updateKillAura(MinecraftClient client) {
        if (client.player == null || client.world == null || client.getNetworkHandler() == null) return;
        if (killAuraTarget == null || !killAuraTarget.isAlive() || client.player.distanceTo(killAuraTarget) > killAuraRange + 0.6 || (teamCheckEnabled && TeamManager.isTeammate(killAuraTarget)))
            killAuraTarget = findBestTarget(client);
        if (killAuraTarget == null) return;
        long now = System.currentTimeMillis();
        int cps = Math.max(2, Math.min(killAuraCps, 8));
        long minDelay = 1000L / cps;
        if (now - lastAttackTime < Math.max(minDelay, 110)) return;
        if (client.player.getAttackCooldownProgress(0.5f) < 0.95f) return;
        Vec3d eye = client.player.getEyePos();
        Box box = killAuraTarget.getBoundingBox().expand(0.05);
        Vec3d closest = new Vec3d(
                MathHelper.clamp(eye.x, box.minX, box.maxX),
                MathHelper.clamp(eye.y, box.minY, box.maxY),
                MathHelper.clamp(eye.z, box.minZ, box.maxZ)
        );
        double dist = eye.distanceTo(closest);
        double maxReach = Math.min(Math.max(killAuraRange, 2.2f), 3.0f);
        if (dist > maxReach) return;
        BlockHitResult wall = client.world.raycast(new RaycastContext(eye, closest, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, client.player));
        if (wall.getType() == HitResult.Type.BLOCK && eye.distanceTo(Vec3d.ofCenter(wall.getBlockPos())) < dist - 0.08) return;
        double dx = closest.x - eye.x, dy = closest.y - eye.y, dz = closest.z - eye.z;
        double horiz = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) (-Math.toDegrees(Math.atan2(dy, horiz)));
        float spoofYaw = yaw + (random.nextFloat() - 0.5f) * 0.35f;
        float spoofPitch = MathHelper.clamp(pitch + (random.nextFloat() - 0.5f) * 0.2f, -89.0f, 89.0f);
        client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(spoofYaw, spoofPitch, client.player.isOnGround()));
        client.interactionManager.attackEntity(client.player, killAuraTarget);
        client.player.swingHand(Hand.MAIN_HAND);
        if (hitSoundEnabled) playHitSound(client.player);
        spawnHitParticles(killAuraTarget);
        targetEntity = killAuraTarget;
        lastHitTime = now;
        hitTicks = 10;
        lastTargetName = killAuraTarget.getName().getString();
        lastAttackTime = now;
    }

    private LivingEntity findBestTarget(MinecraftClient client) {
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        Vec3d eye = client.player.getEyePos();
        for (Entity e : client.world.getEntities()) {
            if (e == client.player) continue;
            if (!(e instanceof LivingEntity living) || !living.isAlive() || living.isInvisible()) continue;
            if (teamCheckEnabled && TeamManager.isTeammate(living)) continue;
            double dist = eye.distanceTo(living.getBoundingBox().getCenter());
            if (dist > killAuraRange + 0.4) continue;
            Vec3d targetPoint = living.getBoundingBox().getCenter();
            BlockHitResult wall = client.world.raycast(new RaycastContext(eye, targetPoint, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, client.player));
            if (wall.getType() == HitResult.Type.BLOCK && eye.distanceTo(Vec3d.ofCenter(wall.getBlockPos())) < dist - 0.1) continue;
            if (dist < bestScore) {
                bestScore = dist;
                best = living;
            }
        }
        return best;
    }

    private void updateScaffold(MinecraftClient client) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastScaffoldPlace < 95) return;
        BlockPos playerPos = client.player.getBlockPos();
        BlockPos targetPos = playerPos.down();
        if (scaffoldMode == 0) {
            if (!client.world.getBlockState(targetPos).isAir() || client.player.getVelocity().y >= 0) return;
        } else if (scaffoldMode == 1) {
            if (!client.options.jumpKey.isPressed() || !client.world.getBlockState(targetPos).isAir()) return;
        } else if (scaffoldMode == 2) {
            targetPos = playerPos.down().offset(client.player.getHorizontalFacing());
            if (!client.world.getBlockState(targetPos).isAir()) return;
        }
        int blockSlot = -1;
        Hand placeHand = Hand.MAIN_HAND;
        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getStack(i).getItem() instanceof BlockItem) {
                blockSlot = i;
                break;
            }
        }
        if (blockSlot == -1 && client.player.getOffHandStack().getItem() instanceof BlockItem) placeHand = Hand.OFF_HAND;
        if (blockSlot == -1 && placeHand == Hand.MAIN_HAND) return;
        BlockPos neighbor = null;
        Direction face = null;
        for (Direction dir : Direction.values()) {
            if (dir == Direction.UP) continue;
            BlockPos n = targetPos.offset(dir);
            if (!client.world.getBlockState(n).isAir()) {
                neighbor = n;
                face = dir.getOpposite();
                break;
            }
        }
        if (neighbor == null || face == null) return;
        Vec3d hitVec = new Vec3d(
                neighbor.getX() + 0.5 + face.getOffsetX() * 0.5,
                neighbor.getY() + 0.5 + face.getOffsetY() * 0.5,
                neighbor.getZ() + 0.5 + face.getOffsetZ() * 0.5
        );
        Vec3d eyePos = client.player.getEyePos();
        double dx = hitVec.x - eyePos.x, dy = hitVec.y - eyePos.y, dz = hitVec.z - eyePos.z;
        double dist = Math.sqrt(dx * dx + dz * dz);
        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, dist)));
        float spoofYaw = targetYaw + (random.nextFloat() - 0.5f) * 0.3f;
        float spoofPitch = MathHelper.clamp(targetPitch + (random.nextFloat() - 0.5f) * 0.2f, -89.0f, 89.0f);
        client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(spoofYaw, spoofPitch, client.player.isOnGround()));
        int oldSlot = client.player.getInventory().selectedSlot;
        if (placeHand == Hand.MAIN_HAND && blockSlot != -1) client.player.getInventory().selectedSlot = blockSlot;
        client.interactionManager.interactBlock(client.player, placeHand, new BlockHitResult(hitVec, face, neighbor, false));
        client.player.swingHand(placeHand);
        if (placeHand == Hand.MAIN_HAND) client.player.getInventory().selectedSlot = oldSlot;
        lastScaffoldPlace = currentTime;
    }

    private void handleBinds(MinecraftClient client) {
        if (bindKillAura > 0) {
            boolean isPressed = InputUtil.isKeyPressed(client.getWindow().getHandle(), bindKillAura);
            if (isPressed && !prevKeyKillAura) {
                killAuraEnabled = !killAuraEnabled;
                sendNotification("KillAura: " + (killAuraEnabled ? "ВКЛ" : "ВЫКЛ"));
                ConfigManager.save();
            }
            prevKeyKillAura = isPressed;
        }
        if (bindScaffold > 0) {
            boolean isPressed = InputUtil.isKeyPressed(client.getWindow().getHandle(), bindScaffold);
            if (isPressed && !prevKeyScaffold) {
                scaffoldEnabled = !scaffoldEnabled;
                sendNotification("Scaffold: " + (scaffoldEnabled ? "ВКЛ" : "ВЫКЛ"));
                ConfigManager.save();
            }
            prevKeyScaffold = isPressed;
        }
        if (bindAutoTotem > 0) {
            boolean isPressed = InputUtil.isKeyPressed(client.getWindow().getHandle(), bindAutoTotem);
            if (isPressed && !prevKeyTotem) {
                autoTotemEnabled = !autoTotemEnabled;
                sendNotification("AutoTotem: " + (autoTotemEnabled ? "ВКЛ" : "ВЫКЛ"));
                ConfigManager.save();
            }
            prevKeyTotem = isPressed;
        }
        if (bindFreeCam > 0) {
            boolean isPressed = InputUtil.isKeyPressed(client.getWindow().getHandle(), bindFreeCam);
            if (isPressed && !prevKeyFreeCam) {
                freeCamEnabled = !freeCamEnabled;
                sendNotification("FreeCam: " + (freeCamEnabled ? "ВКЛ" : "ВЫКЛ"));
                ConfigManager.save();
            }
            prevKeyFreeCam = isPressed;
        }
        if (bindFreelook > 0) {
            boolean isPressed = InputUtil.isKeyPressed(client.getWindow().getHandle(), bindFreelook);
            if (isPressed && !prevKeyFreelook) {
                freelookEnabled = !freelookEnabled;
                sendNotification("Freelook: " + (freelookEnabled ? "ВКЛ" : "ВЫКЛ"));
                ConfigManager.save();
            }
            prevKeyFreelook = isPressed;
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
                    lastTotemSwap = time;
                    break;
                }
            }
        }
    }

    private static void playHitSound(PlayerEntity player) {
        if (!hitSoundEnabled) return;
        switch (hitSoundType) {
            case 0 -> player.playSound(SoundEvents.ENTITY_CAT_AMBIENT, 0.7f, 1.0f);
            case 1 -> player.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 0.5f, 1.0f);
            case 2 -> player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 0.7f, 1.5f);
            case 3 -> player.playSound(SoundEvents.ENTITY_CAT_PURR, 0.7f, 1.0f);
        }
    }

    public static class Snowflake {
        public Vec3d pos;
        public float size, speed, drift;

        public Snowflake(Vec3d pos, float size, float speed, float drift) {
            this.pos = pos;
            this.size = size;
            this.speed = speed;
            this.drift = drift;
        }

        public void update() {
            pos = pos.add(drift, -speed, 0);
        }
    }

    public static class WorldParticle {
        public Vec3d pos, vel;
        public int type;
        public float life, maxLife;

        public WorldParticle(Vec3d pos, int type) {
            this.pos = pos;
            this.type = type;
            this.maxLife = 100 + (float) (Math.random() * 100);
            this.life = maxLife;
            if (type == 0) this.vel = new Vec3d((Math.random() - 0.5) * 0.05, (Math.random() - 0.5) * 0.05, (Math.random() - 0.5) * 0.05);
            else if (type == 1) this.vel = new Vec3d(0, -0.03, 0);
            else if (type == 2) this.vel = new Vec3d(0, 0.05, 0);
            else this.vel = new Vec3d((Math.random() - 0.5) * 0.02, 0.01, (Math.random() - 0.5) * 0.02);
        }

        public void update() {
            pos = pos.add(vel);
            life -= 1.0f;
            if (type == 0) {
                vel = vel.add((Math.random() - 0.5) * 0.01, (Math.random() - 0.5) * 0.01, (Math.random() - 0.5) * 0.01);
                if (vel.length() > 0.1) vel = vel.normalize().multiply(0.1);
            }
        }
    }

    private boolean isSelectedOre(Block block) {
        if (showDiamond && (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE)) return true;
        if (showGold && (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE)) return true;
        if (showIron && (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE)) return true;
        if (showCoal && (block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE)) return true;
        if (showRedstone && (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE)) return true;
        if (showLapis && (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE)) return true;
        if (showEmerald && (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE)) return true;
        return showDebris && block == Blocks.ANCIENT_DEBRIS;
    }

    private int getOreColor(Block block) {
        if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) return 0xFF00FFFF;
        if (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE) return 0xFFFFD700;
        if (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE) return 0xFFD3D3D3;
        if (block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE) return 0xFF333333;
        if (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE) return 0xFFFF0000;
        if (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE) return 0xFF0000FF;
        if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) return 0xFF00FF00;
        if (block == Blocks.ANCIENT_DEBRIS) return 0xFF8B4513;
        return 0xFFFFFFFF;
    }

    private void drawBlockBox(DrawContext context, BlockPos pos, MinecraftClient client, int color) {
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
            if (pts[i] == null) {
                valid = false;
                break;
            }
        }
        if (valid) {
            drawLine2D(context, pts[0], pts[1], color);
            drawLine2D(context, pts[1], pts[2], color);
            drawLine2D(context, pts[2], pts[3], color);
            drawLine2D(context, pts[3], pts[0], color);
            drawLine2D(context, pts[4], pts[5], color);
            drawLine2D(context, pts[5], pts[6], color);
            drawLine2D(context, pts[6], pts[7], color);
            drawLine2D(context, pts[7], pts[4], color);
            drawLine2D(context, pts[0], pts[4], color);
            drawLine2D(context, pts[1], pts[5], color);
            drawLine2D(context, pts[2], pts[6], color);
            drawLine2D(context, pts[3], pts[7], color);
        }
    }

    private void drawWorldParticle(DrawContext context, int x, int y, int type, int alpha) {
        int a = Math.min(255, Math.max(0, alpha));
        if (type == 0) {
            drawFilledCircle(context, x, y, 2, (a << 24) | 0x222200);
            drawFilledCircle(context, x, y, 1, (a << 24) | 0xCCFF00);
        } else if (type == 1) {
            drawFilledCircle(context, x, y, 1, (a << 24) | 0x222233);
            drawFilledCircle(context, x, y, 2, (a << 24) | 0xCCEEFF);
        } else if (type == 2) {
            int col = (a << 24) | 0xFF3366;
            context.fill(x - 2, y - 1, x + 3, y + 2, col);
            context.fill(x - 1, y - 3, x + 2, y + 1, col);
            context.fill(x - 3, y - 2, x - 1, y + 1, col);
            context.fill(x + 2, y - 2, x + 4, y + 1, col);
        } else {
            drawDiamond(context, x, y, 2, (a << 24) | 0x00FFFF);
            drawDiamond(context, x, y, 1, 0xFFFFFFFF);
        }
    }

    private void drawSkeletonESP(DrawContext context, LivingEntity entity, float tickDelta, MinecraftClient client) {
        Vec3d pos = entity.getLerpedPos(tickDelta);
        float yaw = entity.getBodyYaw() + (entity.getHeadYaw() - entity.getBodyYaw()) * 0.5f;
        int color = entity instanceof PlayerEntity ? 0xFFFF0000 : 0xFFFF00FF;
        float swingPos = entity.limbAnimator.getPos(tickDelta);
        float swingSpeed = Math.min(1.0F, entity.limbAnimator.getSpeed(tickDelta));
        float legSwing = MathHelper.cos(swingPos * 0.6662F) * 1.4F * swingSpeed * 0.4F;
        float armSwing = entity.handSwingProgress * 0.6F;

        class Rot {
            Vec3d rotate(double x, double y, double z) {
                double rad = Math.toRadians(-yaw);
                double newX = x * Math.cos(rad) - z * Math.sin(rad);
                double newZ = x * Math.sin(rad) + z * Math.cos(rad);
                return new Vec3d(pos.x + newX, pos.y + y, pos.z + newZ);
            }
        }
        Rot r = new Rot();
        float[] pHead = project2D(r.rotate(0, 1.6, 0), client);
        float[] pNeck = project2D(r.rotate(0, 1.4, 0), client);
        float[] pChest = project2D(r.rotate(0, 1.1, 0), client);
        float[] pPelvis = project2D(r.rotate(0, 0.8, 0), client);
        float[] pLShoulder = project2D(r.rotate(0.2, 1.35, 0), client);
        float[] pRShoulder = project2D(r.rotate(-0.2, 1.35, 0), client);
        float[] pLElbow = project2D(r.rotate(0.4, 1.1, armSwing), client);
        float[] pRElbow = project2D(r.rotate(-0.4, 1.1, -armSwing), client);
        float[] pLHip = project2D(r.rotate(0.15, 0.8, 0), client);
        float[] pRHip = project2D(r.rotate(-0.15, 0.8, 0), client);
        float[] pLKnee = project2D(r.rotate(0.15, 0.4, legSwing), client);
        float[] pRKnee = project2D(r.rotate(-0.15, 0.4, -legSwing), client);
        float[] pLFoot = project2D(r.rotate(0.15, 0.0, legSwing * 1.5), client);
        float[] pRFoot = project2D(r.rotate(-0.15, 0.0, -legSwing * 1.5), client);
        if (pHead != null && pNeck != null && pChest != null && pPelvis != null) {
            drawLine2D(context, pHead, pNeck, color);
            drawLine2D(context, pNeck, pChest, color);
            drawLine2D(context, pChest, pPelvis, color);
            drawLine2D(context, pNeck, pLShoulder, color);
            drawLine2D(context, pLShoulder, pLElbow, color);
            drawLine2D(context, pNeck, pRShoulder, color);
            drawLine2D(context, pRShoulder, pRElbow, color);
            drawLine2D(context, pPelvis, pLHip, color);
            drawLine2D(context, pLHip, pLKnee, color);
            drawLine2D(context, pLKnee, pLFoot, color);
            drawLine2D(context, pPelvis, pRHip, color);
            drawLine2D(context, pRHip, pRKnee, color);
            drawLine2D(context, pRKnee, pRFoot, color);
            drawDiamond(context, pHead[0], pHead[1], 3, color);
        }
    }

    private void drawFilledCircle(DrawContext context, int cx, int cy, int r, int color) {
        if (r <= 0) return;
        for (int y = -r; y <= r; y++)
            for (int x = -r; x <= r; x++)
                if (x * x + y * y <= r * r)
                    context.fill(cx + x, cy + y, cx + x + 1, cy + y + 1, color);
    }

    private void drawDiamond(DrawContext context, float x, float y, int size, int color) {
        for (int i = 0; i <= size; i++) context.fill((int) x - i, (int) y + i, (int) x + i, (int) y + i + 1, color);
        for (int i = 0; i <= size; i++) context.fill((int) x - i, (int) y - i, (int) x + i, (int) y - i + 1, color);
    }

    private void drawLine2D(DrawContext context, float[] p1, float[] p2, int color) {
        if (p1 == null || p2 == null) return;
        int x1 = (int) p1[0], y1 = (int) p1[1], x2 = (int) p2[0], y2 = (int) p2[1];
        int dx = Math.abs(x2 - x1), dy = Math.abs(y2 - y1);
        int sx = x1 < x2 ? 1 : -1, sy = y1 < y2 ? 1 : -1, err = dx - dy;
        while (true) {
            context.fill(x1, y1, x1 + 1, y1 + 1, color);
            if (x1 == x2 && y1 == y2) break;
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x1 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y1 += sy;
            }
        }
    }

    private float[] project2D(Vec3d pos, MinecraftClient client) {
        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPos = camera.getPos();
        double x = pos.x - camPos.x, y = pos.y - camPos.y, z = pos.z - camPos.z;
        Matrix4f viewMatrix = new Matrix4f().rotateX((float) Math.toRadians(camera.getPitch())).rotateY((float) Math.toRadians(camera.getYaw() + 180.0f));
        Matrix4f projMatrix = client.gameRenderer.getBasicProjectionMatrix((float) client.options.getFov().getValue());
        Vector4f vec = new Vector4f((float) x, (float) y, (float) z, 1.0f);
        vec.mul(viewMatrix);
        vec.mul(projMatrix);
        if (vec.w() <= 0.1f) return null;
        float screenX = (vec.x() / vec.w() * 0.5f + 0.5f) * client.getWindow().getScaledWidth();
        float screenY = (1.0f - (vec.y() / vec.w() * 0.5f + 0.5f)) * client.getWindow().getScaledHeight();
        if (screenX < -1000 || screenX > client.getWindow().getScaledWidth() + 1000 || screenY < -1000 || screenY > client.getWindow().getScaledHeight() + 1000)
            return null;
        return new float[]{screenX, screenY};
    }
}
