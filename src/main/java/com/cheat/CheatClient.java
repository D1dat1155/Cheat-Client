package com.cheat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class CheatClient implements ClientModInitializer {

    // --- НАСТРОЙКИ HUD ---
    public static boolean watermarkEnabled = true;
    public static boolean arrayListEnabled = true;
    public static boolean keybindsHudEnabled = true;
    public static boolean positionHudEnabled = true;
    public static boolean compassEnabled = true;
    public static boolean armorHudEnabled = true;
    public static boolean noFireEnabled = true;
    public static boolean swordAnimEnabled = true;

    // --- VIEW MODEL ---
    public static boolean viewModelEnabled = false;
    public static float viewModelX = 0.0f;
    public static float viewModelY = 0.0f;
    public static float viewModelZ = 0.0f;
    public static int viewModelDragX = 100;
    public static int viewModelDragY = 100;

    // --- ЧАСТИЦЫ В МИРЕ ---
    public static boolean worldParticlesEnabled = false;
    public static int worldParticleType = 0;
    public static List<WorldParticle> particles = new ArrayList<>();

    // --- СНЕЖИНКИ В МИРЕ ---
    public static boolean worldSnowEnabled = true;
    public static float snowRange = 25.0f;
    public static int snowCount = 150;
    public static float snowSize = 2.0f;
    public static List<Snowflake> snowflakes = new ArrayList<>();
    private static float snowSpawnAccumulator = 0f;

    // --- ЗВУКИ УДАРА ---
    public static boolean hitSoundEnabled = true;
    public static int hitSoundType = 0;

    // --- CHEST ESP ---
    public static boolean chestEspEnabled = false;
    public static float chestEspRange = 32.0f;
    public static List<BlockPos> foundChests = new ArrayList<>();

    // --- X-RAY ---
    public static boolean xrayEnabled = false;
    public static float xrayRange = 80.0f;
    public static boolean showDiamond = true;
    public static boolean showGold = true;
    public static boolean showIron = true;
    public static boolean showCoal = true;
    public static boolean showRedstone = true;
    public static boolean showLapis = true;
    public static boolean showEmerald = true;
    public static boolean showDebris = true;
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

    // --- ПОЗИЦИИ HUD ---
    public static int watermarkX = 10; public static int watermarkY = 10;
    public static int targetHudX = 10; public static int targetHudY = 60;
    public static int arrayListX = 10; public static int arrayListY = 120;
    public static int keybindsX = 10; public static int keybindsY = 200;
    public static int positionX = 10; public static int positionY = 260;
    public static int armorX = 10; public static int armorY = 300;
    public static int compassX = -1; public static int compassY = 10;

    // --- ПЕРЕТАСКИВАНИЕ ЧЕРЕЗ ЧАТ ---
    public static String chatDraggingHud = null;
    public static double chatDragOffX = 0;
    public static double chatDragOffY = 0;

    public static LivingEntity targetEntity = null;
    public static long lastHitTime = 0;
    public static int hitTicks = 0;

    private static long lastScaffoldPlace = 0;
    private static long lastBlockScan = 0;
    private static KeyBinding guiKey;

    @Override
    public void onInitializeClient() {
        ConfigManager.load();

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cheatclient.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.cheatclient"
        ));

        // --- РЕГИСТРАЦИЯ ПЕРЕТАСКИВАНИЯ HUD В ЧАТЕ (без allowMouseDrag) ---
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof ChatScreen) {
                ScreenMouseEvents.allowMouseClick(screen).register((screen1, mouseX, mouseY, button) -> {
                    if (tryStartChatDrag(mouseX, mouseY, button)) {
                        return false;
                    }
                    return true;
                });
                ScreenMouseEvents.allowMouseRelease(screen).register((screen1, mouseX, mouseY, button) -> {
                    if (stopChatDrag()) {
                        return false;
                    }
                    return true;
                });
                ScreenEvents.afterRender(screen).register((screen1, drawContext, mouseX, mouseY, tickDelta) -> {
                    long window = client.getWindow().getHandle();
                    boolean leftDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
                    boolean rightDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
                    if (chatDraggingHud != null) {
                        if (leftDown || rightDown) {
                            updateChatDrag(mouseX, mouseY);
                        } else {
                            stopChatDrag();
                        }
                    }
                    renderChatDragOverlay(drawContext, mouseX, mouseY);
                });
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.currentScreen != null && client.currentScreen.getClass() == TitleScreen.class) {
                client.setScreen(new CustomTitleScreen());
            }

            while (guiKey.wasPressed()) client.setScreen(new ConfigScreen());

            if (autosprintEnabled && client.player != null && client.currentScreen == null) {
                if (client.options.forwardKey.isPressed()) client.player.setSprinting(true);
            }
            if (hitTicks > 0) hitTicks--;

            // --- СКАНЕР БЛОКОВ ---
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
                            if (block instanceof net.minecraft.block.ChestBlock || block instanceof net.minecraft.block.BarrelBlock || block instanceof net.minecraft.block.EnderChestBlock || block instanceof net.minecraft.block.ShulkerBoxBlock) {
                                foundChests.add(pos.toImmutable());
                            }
                        }
                    } else foundChests.clear();

                    if (xrayEnabled) {
                        foundOres.clear();
                        int r = (int) Math.min(xrayRange, 40);
                        BlockPos pPos = client.player.getBlockPos();
                        for (BlockPos pos : BlockPos.iterate(pPos.add(-r, -20, -r), pPos.add(r, 20, r))) {
                            Block block = client.world.getBlockState(pos).getBlock();
                            if (isSelectedOre(block)) foundOres.add(pos.toImmutable());
                        }
                    } else foundOres.clear();
                }
            }

            // --- СНЕЖИНКИ В МИРЕ (ванильные частицы) ---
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
            } else {
                snowSpawnAccumulator = 0f;
            }

            // --- ЧАСТИЦЫ ---
            if (worldParticlesEnabled && client.player != null && client.world != null) {
                if (particles.size() < 100 && Math.random() < 0.2) {
                    Vec3d pPos = client.player.getPos();
                    double offsetX = (Math.random() - 0.5) * 20;
                    double offsetY = Math.random() * 6;
                    double offsetZ = (Math.random() - 0.5) * 20;
                    particles.add(new WorldParticle(new Vec3d(pPos.x + offsetX, pPos.y + offsetY, pPos.z + offsetZ), worldParticleType));
                }
                Iterator<WorldParticle> iterator = particles.iterator();
                while (iterator.hasNext()) {
                    WorldParticle p = iterator.next();
                    p.update();
                    if (p.life <= 0) iterator.remove();
                }
            } else particles.clear();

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
                if (hitSoundEnabled) playHitSound(player);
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

            float tickDelta = tickCounter.getTickDelta(false);
            long time = System.currentTimeMillis();

            // --- CHEST ESP ---
            if (chestEspEnabled) {
                for (BlockPos pos : foundChests) drawBlockBox(drawContext, pos, client, 0xFF00FFFF);
            }

            // --- X-RAY ---
            if (xrayEnabled) {
                for (BlockPos pos : foundOres) {
                    Block block = client.world.getBlockState(pos).getBlock();
                    int color = getOreColor(block);
                    drawBlockBox(drawContext, pos, client, color);
                }
            }

            // --- ЧАСТИЦЫ ---
            if (worldParticlesEnabled) {
                for (WorldParticle p : particles) {
                    float[] screenPos = project2D(p.pos, client);
                    if (screenPos != null) {
                        int alpha = (int) (p.life * 255);
                        drawWorldParticle(drawContext, (int)screenPos[0], (int)screenPos[1], p.type, alpha);
                    }
                }
            }

            // Уведомления
            if (System.currentTimeMillis() < notificationEndTime) {
                String text = "§b[D1dat] §f" + notificationText;
                int width = client.textRenderer.getWidth(text);
                int x = (client.getWindow().getScaledWidth() - width) / 2;
                int y = (client.getWindow().getScaledHeight() - 65);
                drawContext.fill(x - 4, y - 2, x + width + 4, y + 10, 0x90000000);
                drawContext.drawTextWithShadow(client.textRenderer, text, x, y, 0xFFFFFF);
            }

            // Компас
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
                    if (Math.abs(diff) < 90) {
                        int x = cx + (int)(diff * 1.5f);
                        drawContext.drawCenteredTextWithShadow(client.textRenderer, dirs[i], x, cy + 3, 0xFFFFFF);
                    }
                }
                drawContext.fill(cx, cy, cx + 1, cy + 14, 0xFFFF0000);
            }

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
            if (noFireEnabled) activeModules.add("NoFire");
            if (worldParticlesEnabled) activeModules.add("Particles");
            if (viewModelEnabled) activeModules.add("ViewModel");
            if (chestEspEnabled) activeModules.add("ChestESP");
            if (xrayEnabled) activeModules.add("X-Ray");
            if (worldSnowEnabled) activeModules.add("Snow");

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

            if (positionHudEnabled) {
                String posText = String.format("%.0f / %.0f / %.0f", client.player.getX(), client.player.getY(), client.player.getZ());
                drawContext.fill(positionX, positionY - 2, positionX + 70, positionY + 20, 0x90000000);
                drawContext.drawBorder(positionX, positionY - 2, 70, 22, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, "Position", positionX + 4, positionY, 0xAAAAAA);
                drawContext.drawTextWithShadow(client.textRenderer, posText, positionX + 4, positionY + 10, 0xFFFFFF);
            }

            if (armorHudEnabled) {
                int ax = armorX;
                int ay = armorY;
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

            if (client.currentScreen instanceof ConfigScreen && ((ConfigScreen) client.currentScreen).currentTab == 1) {
                if (viewModelEnabled) {
                    drawContext.fill(viewModelDragX, viewModelDragY, viewModelDragX + 60, viewModelDragY + 20, 0x90000000);
                    drawContext.drawBorder(viewModelDragX, viewModelDragY, 60, 20, 0xFFFF00FF);
                    drawContext.drawTextWithShadow(client.textRenderer, "View Model", viewModelDragX + 5, viewModelDragY + 6, 0xFFFFFF);
                }
            }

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
                                if (p == null) { valid = false; break; }
                                minX = Math.min(minX, p[0]); minY = Math.min(minY, p[1]);
                                maxX = Math.max(maxX, p[0]); maxY = Math.max(maxY, p[1]);
                            }
                            if (valid) {
                                int color = entity instanceof PlayerEntity ? 0xFFFF0000 : 0xFFFF00FF;
                                int w = (int)(maxX - minX);
                                int h = (int)(maxY - minY);
                                drawContext.drawBorder((int)minX, (int)minY, w, h, color);
                                float hp = living.getHealth() / living.getMaxHealth();
                                int hpHeight = (int)(h * hp);
                                drawContext.fill((int)minX - 4, (int)minY, (int)minX - 2, (int)minY + h, 0xFF333333);
                                drawContext.fill((int)minX - 4, (int)minY + h - hpHeight, (int)minX - 2, (int)minY + h, 0xFF00FF00);
                                String name = entity.getName().getString();
                                String dist = String.format("%.0fm", client.player.distanceTo(entity));
                                drawContext.drawTextWithShadow(client.textRenderer, name, (int)minX, (int)minY - 20, 0xFFFFFF);
                                drawContext.drawTextWithShadow(client.textRenderer, dist, (int)minX, (int)minY - 10, color);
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
                    int alphaInt = (int)(alpha * 255) << 24;
                    int color = alphaInt | (0x9B30FF);
                    if (targetEspMode == 0) {
                        double timeSec = time / 1000.0;
                        for (int i = 0; i < 4; i++) {
                            double angle = timeSec * 2.0 + (i * Math.PI / 2);
                            double yOffset = Math.sin(timeSec * 3.0 + i) * 0.4;
                            double y = lerpedPos.y + targetEntity.getHeight() / 2 + yOffset;
                            float[] p = project2D(new Vec3d(lerpedPos.x + Math.cos(angle) * 0.8, y, lerpedPos.z + Math.sin(angle) * 0.8), client);
                            if (p != null) {
                                int radius = 4 + (int)(Math.sin(timeSec * 5.0 + i) * 2);
                                drawFilledCircle(drawContext, (int)p[0], (int)p[1], radius, color);
                                drawFilledCircle(drawContext, (int)p[0], (int)p[1], radius - 1, 0xFFFFFFFF);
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
                        Vec3d topPos = lerpedPos.add(0, targetEntity.getHeight() + 0.3, 0);
                        float[] p = project2D(topPos, client);
                        if (p != null) {
                            drawDiamond(drawContext, p[0], p[1], 5, color);
                            drawDiamond(drawContext, p[0], p[1], 3, 0xFFFFFFFF);
                            drawContext.fill((int)p[0], (int)p[1] + 5, (int)p[0] + 1, (int)p[1] + 15, color);
                        }
                    }
                }
            }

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

            if (watermarkEnabled) {
                String t1 = "D1dat Client"; String t2 = "| " + client.getCurrentFps() + " FPS";
                int w = client.textRenderer.getWidth(t1) + client.textRenderer.getWidth(t2) + 15;
                drawContext.fill(watermarkX, watermarkY, watermarkX + w, watermarkY + 14, 0x90000000);
                drawContext.fill(watermarkX, watermarkY, watermarkX + 2, watermarkY + 14, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, t1, watermarkX + 6, watermarkY + 3, 0xFF9B30FF);
                drawContext.drawTextWithShadow(client.textRenderer, t2, watermarkX + 6 + client.textRenderer.getWidth(t1) + 4, watermarkY + 3, 0xFFFFFF);
            }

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

    // ================= ПЕРЕТАСКИВАНИЕ HUD В ЧАТЕ =================
    public static class HudBox {
        public String id;
        public String name;
        public int x, y, w, h;
        public HudBox(String id, String name, int x, int y, int w, int h) {
            this.id = id; this.name = name; this.x = x; this.y = y; this.w = w; this.h = h;
        }
    }

    public static List<HudBox> getHudBoxes(MinecraftClient client) {
        List<HudBox> boxes = new ArrayList<>();
        if (watermarkEnabled) {
            String t1 = "D1dat Client";
            String t2 = "| " + client.getCurrentFps() + " FPS";
            int w = client.textRenderer.getWidth(t1) + client.textRenderer.getWidth(t2) + 15;
            boxes.add(new HudBox("watermark", "Ватермарка", watermarkX, watermarkY, Math.max(w, 80), 16));
        }
        if (targetHudEnabled) {
            boxes.add(new HudBox("targetHud", "Target HUD", targetHudX, targetHudY, 122, 42));
        }
        if (arrayListEnabled) {
            boxes.add(new HudBox("arrayList", "Список модулей", arrayListX, arrayListY - 12, 90, 110));
        }
        if (keybindsHudEnabled) {
            boxes.add(new HudBox("keybinds", "Клавиши", keybindsX, keybindsY - 12, 90, 48));
        }
        if (positionHudEnabled) {
            boxes.add(new HudBox("position", "Координаты", positionX, positionY - 2, 72, 24));
        }
        if (armorHudEnabled) {
            boxes.add(new HudBox("armor", "Броня", armorX, armorY - 2, 92, 24));
        }
        if (compassEnabled) {
            int cx = (compassX >= 0) ? compassX : client.getWindow().getScaledWidth() / 2;
            boxes.add(new HudBox("compass", "Компас", cx - 100, compassY, 200, 16));
        }
        if (viewModelEnabled) {
            boxes.add(new HudBox("viewModel", "View Model", viewModelDragX, viewModelDragY, 60, 20));
        }
        return boxes;
    }

    public static boolean tryStartChatDrag(double mx, double my, int button) {
        if (button != 0 && button != 1) return false;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return false;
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
        int nx = (int) (mx - chatDragOffX);
        int ny = (int) (my - chatDragOffY);
        switch (chatDraggingHud) {
            case "watermark" -> { watermarkX = nx; watermarkY = ny; }
            case "targetHud" -> { targetHudX = nx; targetHudY = ny; }
            case "arrayList" -> { arrayListX = nx; arrayListY = ny + 12; }
            case "keybinds" -> { keybindsX = nx; keybindsY = ny + 12; }
            case "position" -> { positionX = nx; positionY = ny + 2; }
            case "armor" -> { armorX = nx; armorY = ny + 2; }
            case "compass" -> { compassX = nx + 100; compassY = ny; }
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

        String tip = "ЛКМ / ПКМ по элементу — перетаскивай HUD";
        int tw = client.textRenderer.getWidth(tip);
        int sx = (client.getWindow().getScaledWidth() - tw) / 2;
        context.fill(sx - 6, 4, sx + tw + 6, 18, 0xAA000000);
        context.drawTextWithShadow(client.textRenderer, tip, sx, 7, 0xFFFFFF);
    }

    // --- ЗВУК УДАРА ---
    private static void playHitSound(PlayerEntity player) {
        if (!hitSoundEnabled) return;
        switch (hitSoundType) {
            case 0 -> player.playSound(SoundEvents.ENTITY_CAT_AMBIENT, 0.7f, 1.0f);
            case 1 -> player.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 0.5f, 1.0f);
            case 2 -> player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 0.7f, 1.5f);
            case 3 -> player.playSound(SoundEvents.ENTITY_CAT_PURR, 0.7f, 1.0f);
        }
    }

    // --- КЛАСС СНЕЖИНКИ ---
    public static class Snowflake {
        public Vec3d pos;
        public float size;
        public float speed;
        public float drift;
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

    // --- КЛАСС ЧАСТИЦЫ ---
    public static class WorldParticle {
        public Vec3d pos; public Vec3d vel; public int type; public float life; public float maxLife;
        public WorldParticle(Vec3d pos, int type) {
            this.pos = pos; this.type = type; this.maxLife = 100 + (float)(Math.random() * 100); this.life = maxLife;
            if (type == 0) this.vel = new Vec3d((Math.random()-0.5)*0.05, (Math.random()-0.5)*0.05, (Math.random()-0.5)*0.05);
            else if (type == 1) this.vel = new Vec3d(0, -0.03, 0);
            else if (type == 2) this.vel = new Vec3d(0, 0.05, 0);
            else this.vel = new Vec3d((Math.random()-0.5)*0.02, 0.01, (Math.random()-0.5)*0.02);
        }
        public void update() {
            pos = pos.add(vel); life -= 1.0f;
            if (type == 0) {
                vel = vel.add((Math.random()-0.5)*0.01, (Math.random()-0.5)*0.01, (Math.random()-0.5)*0.01);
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
        if (showDebris && block == Blocks.ANCIENT_DEBRIS) return true;
        return false;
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

    private void drawBlockBox(net.minecraft.client.gui.DrawContext context, BlockPos pos, MinecraftClient client, int color) {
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
            drawLine2D(context, pts[0], pts[1], color); drawLine2D(context, pts[1], pts[2], color);
            drawLine2D(context, pts[2], pts[3], color); drawLine2D(context, pts[3], pts[0], color);
            drawLine2D(context, pts[4], pts[5], color); drawLine2D(context, pts[5], pts[6], color);
            drawLine2D(context, pts[6], pts[7], color); drawLine2D(context, pts[7], pts[4], color);
            drawLine2D(context, pts[0], pts[4], color); drawLine2D(context, pts[1], pts[5], color);
            drawLine2D(context, pts[2], pts[6], color); drawLine2D(context, pts[3], pts[7], color);
        }
    }

    private void drawWorldParticle(net.minecraft.client.gui.DrawContext context, int x, int y, int type, int alpha) {
        int a = Math.min(255, Math.max(0, alpha));
        int col = 0xFFFFFF;
        if (type == 0) {
            col = (a << 24) | 0xCCFF00;
            drawFilledCircle(context, x, y, 2, (a << 24) | 0x222200);
            drawFilledCircle(context, x, y, 1, col);
        } else if (type == 1) {
            col = (a << 24) | 0xCCEEFF;
            drawFilledCircle(context, x, y, 1, (a << 24) | 0x222233);
            drawFilledCircle(context, x, y, 2, col);
        } else if (type == 2) {
            col = (a << 24) | 0xFF3366;
            context.fill(x - 2, y - 1, x + 3, y + 2, col);
            context.fill(x - 1, y - 3, x + 2, y + 1, col);
            context.fill(x - 3, y - 2, x - 1, y + 1, col);
            context.fill(x + 2, y - 2, x + 4, y + 1, col);
        } else if (type == 3) {
            col = (a << 24) | 0x00FFFF;
            drawDiamond(context, x, y, 2, col);
            drawDiamond(context, x, y, 1, 0xFFFFFFFF);
        }
    }

    private void drawSkeletonESP(net.minecraft.client.gui.DrawContext context, LivingEntity entity, float tickDelta, MinecraftClient client) {
        Vec3d pos = entity.getLerpedPos(tickDelta);
        float yaw = entity.getBodyYaw() + (entity.getHeadYaw() - entity.getBodyYaw()) * 0.5f;
        int color = entity instanceof PlayerEntity ? 0xFFFF0000 : 0xFFFF00FF;
        float swingPos = entity.limbAnimator.getPos(tickDelta);
        float swingSpeed = entity.limbAnimator.getSpeed(tickDelta);
        if (swingSpeed > 1.0F) swingSpeed = 1.0F;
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
        Vec3d head = r.rotate(0, 1.6, 0);
        Vec3d neck = r.rotate(0, 1.4, 0);
        Vec3d chest = r.rotate(0, 1.1, 0);
        Vec3d pelvis = r.rotate(0, 0.8, 0);
        Vec3d lShoulder = r.rotate(0.2, 1.35, 0);
        Vec3d rShoulder = r.rotate(-0.2, 1.35, 0);
        Vec3d lElbow = r.rotate(0.4, 1.1, armSwing);
        Vec3d rElbow = r.rotate(-0.4, 1.1, -armSwing);
        Vec3d lHip = r.rotate(0.15, 0.8, 0);
        Vec3d rHip = r.rotate(-0.15, 0.8, 0);
        Vec3d lKnee = r.rotate(0.15, 0.4, legSwing);
        Vec3d rKnee = r.rotate(-0.15, 0.4, -legSwing);
        Vec3d lFoot = r.rotate(0.15, 0.0, legSwing * 1.5);
        Vec3d rFoot = r.rotate(-0.15, 0.0, -legSwing * 1.5);
        float[] pHead = project2D(head, client);
        float[] pNeck = project2D(neck, client);
        float[] pChest = project2D(chest, client);
        float[] pPelvis = project2D(pelvis, client);
        float[] pLShoulder = project2D(lShoulder, client);
        float[] pRShoulder = project2D(rShoulder, client);
        float[] pLElbow = project2D(lElbow, client);
        float[] pRElbow = project2D(rElbow, client);
        float[] pLHip = project2D(lHip, client);
        float[] pRHip = project2D(rHip, client);
        float[] pLKnee = project2D(lKnee, client);
        float[] pRKnee = project2D(rKnee, client);
        float[] pLFoot = project2D(lFoot, client);
        float[] pRFoot = project2D(rFoot, client);
        if (pHead != null && pNeck != null && pChest != null && pPelvis != null) {
            drawLine2D(context, pHead, pNeck, color);
            drawLine2D(context, pNeck, pChest, color);
            drawLine2D(context, pChest, pPelvis, color);
            drawLine2D(context, pNeck, pLShoulder, color); drawLine2D(context, pLShoulder, pLElbow, color);
            drawLine2D(context, pNeck, pRShoulder, color); drawLine2D(context, pRShoulder, pRElbow, color);
            drawLine2D(context, pPelvis, pLHip, color); drawLine2D(context, pLHip, pLKnee, color); drawLine2D(context, pLKnee, pLFoot, color);
            drawLine2D(context, pPelvis, pRHip, color); drawLine2D(context, pRHip, pRKnee, color); drawLine2D(context, pRKnee, pRFoot, color);
            drawDiamond(context, pHead[0], pHead[1], 3, color);
        }
    }

    private void drawFilledCircle(net.minecraft.client.gui.DrawContext context, int cx, int cy, int r, int color) {
        if (r <= 0) return;
        for (int y = -r; y <= r; y++) {
            for (int x = -r; x <= r; x++) {
                if (x * x + y * y <= r * r) context.fill(cx + x, cy + y, cx + x + 1, cy + y + 1, color);
            }
        }
    }

    private void drawDiamond(net.minecraft.client.gui.DrawContext context, float x, float y, int size, int color) {
        for (int i = 0; i <= size; i++) context.fill((int)x - i, (int)y + i, (int)x + i, (int)y + i + 1, color);
        for (int i = 0; i <= size; i++) context.fill((int)x - i, (int)y - i, (int)x + i, (int)y - i + 1, color);
    }

    private void drawLine2D(net.minecraft.client.gui.DrawContext context, float[] p1, float[] p2, int color) {
        if (p1 == null || p2 == null) return;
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

    // --- KILLAURA ---
    private void updateKillAura(MinecraftClient client) {
        if (client.player == null || client.world == null || client.getNetworkHandler() == null) return;

        killAuraTarget = findBestTarget(client);
        if (killAuraTarget == null) return;

        long currentTime = System.currentTimeMillis();
        int cps = Math.max(2, Math.min(killAuraCps, 10));
        long minDelay = 1000L / cps;
        if (currentTime - lastAttackTime < Math.max(minDelay, 120)) return;

        if (client.player.getAttackCooldownProgress(0.5f) < 0.98f) return;

        Vec3d eyePos = client.player.getEyePos();
        Box targetBox = killAuraTarget.getBoundingBox().expand(0.05);
        double maxReach = Math.min(Math.max(killAuraRange, 2.5f), 3.0f);

        Vec3d closest = new Vec3d(
                MathHelper.clamp(eyePos.x, targetBox.minX, targetBox.maxX),
                MathHelper.clamp(eyePos.y, targetBox.minY, targetBox.maxY),
                MathHelper.clamp(eyePos.z, targetBox.minZ, targetBox.maxZ)
        );

        double dist = eyePos.distanceTo(closest);
        if (dist > maxReach) return;

        BlockHitResult wallCheck = client.world.raycast(new RaycastContext(
                eyePos,
                closest,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                client.player
        ));
        if (wallCheck.getType() == HitResult.Type.BLOCK &&
                eyePos.distanceTo(Vec3d.ofCenter(wallCheck.getBlockPos())) < dist - 0.05) {
            return;
        }

        double dx = closest.x - eyePos.x;
        double dy = closest.y - eyePos.y;
        double dz = closest.z - eyePos.z;
        double horiz = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, horiz)));

        float curYaw = client.player.getYaw();
        float curPitch = client.player.getPitch();

        float yawDiff = MathHelper.wrapDegrees(targetYaw - curYaw);
        float pitchDiff = MathHelper.wrapDegrees(targetPitch - curPitch);

        if (Math.abs(yawDiff) > 35f || Math.abs(pitchDiff) > 35f) {
            applySmoothRotation(client, curYaw, curPitch, targetYaw, targetPitch, 22f);
            return;
        }

        float stepYaw = MathHelper.clamp(yawDiff, -28f, 28f);
        float stepPitch = MathHelper.clamp(pitchDiff, -22f, 22f);

        float sensitivity = client.options.getMouseSensitivity().getValue().floatValue();
        float f = sensitivity * 0.6f + 0.2f;
        float gcd = f * f * f * 8.0f * 0.15f;
        if (gcd > 0.0001f) {
            stepYaw = Math.round(stepYaw / gcd) * gcd;
            stepPitch = Math.round(stepPitch / gcd) * gcd;
        }

        float newYaw = curYaw + stepYaw + (random.nextFloat() - 0.5f) * 0.25f;
        float newPitch = MathHelper.clamp(curPitch + stepPitch + (random.nextFloat() - 0.5f) * 0.15f, -89f, 89f);

        client.player.setYaw(newYaw);
        client.player.setPitch(newPitch);

        if (Math.abs(MathHelper.wrapDegrees(targetYaw - newYaw)) <= 4.5f &&
                Math.abs(targetPitch - newPitch) <= 4.5f) {
            boolean wasSprinting = client.player.isSprinting();
            if (wasSprinting) client.player.setSprinting(false);

            client.interactionManager.attackEntity(client.player, killAuraTarget);
            client.player.swingHand(Hand.MAIN_HAND);
            if (hitSoundEnabled) playHitSound(client.player);

            if (wasSprinting) client.player.setSprinting(true);
            lastAttackTime = currentTime;
        }
    }

    private void applySmoothRotation(MinecraftClient client, float curYaw, float curPitch, float targetYaw, float targetPitch, float maxStep) {
        float yawDiff = MathHelper.wrapDegrees(targetYaw - curYaw);
        float pitchDiff = MathHelper.wrapDegrees(targetPitch - curPitch);
        float stepYaw = MathHelper.clamp(yawDiff, -maxStep, maxStep);
        float stepPitch = MathHelper.clamp(pitchDiff, -maxStep * 0.8f, maxStep * 0.8f);
        client.player.setYaw(curYaw + stepYaw + (random.nextFloat() - 0.5f) * 0.2f);
        client.player.setPitch(MathHelper.clamp(curPitch + stepPitch + (random.nextFloat() - 0.5f) * 0.1f, -89f, 89f));
    }

    private LivingEntity findBestTarget(MinecraftClient client) {
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        Vec3d eye = client.player.getEyePos();

        for (Entity entity : client.world.getEntities()) {
            if (entity == client.player) continue;
            if (!(entity instanceof LivingEntity living) || !living.isAlive()) continue;
            if (living.isInvisible()) continue;

            double dist = eye.distanceTo(living.getBoundingBox().getCenter());
            if (dist > 3.4) continue;

            double dx = living.getX() - client.player.getX();
            double dz = living.getZ() - client.player.getZ();
            float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
            float diff = Math.abs(MathHelper.wrapDegrees(targetYaw - client.player.getYaw()));
            if (diff > 75f) continue;

            double score = dist + diff * 0.01;
            if (score < bestScore) {
                bestScore = score;
                best = living;
            }
        }
        return best;
    }

    private void handleBinds(MinecraftClient client) {
        if (bindKillAura > 0) {
            boolean isPressed = InputUtil.isKeyPressed(client.getWindow().getHandle(), bindKillAura);
            if (isPressed && !prevKeyKillAura) { killAuraEnabled = !killAuraEnabled; sendNotification("KillAura: " + (killAuraEnabled ? "ВКЛ" : "ВЫКЛ")); ConfigManager.save(); }
            prevKeyKillAura = isPressed;
        }
        if (bindScaffold > 0) {
            boolean isPressed = InputUtil.isKeyPressed(client.getWindow().getHandle(), bindScaffold);
            if (isPressed && !prevKeyScaffold) { scaffoldEnabled = !scaffoldEnabled; sendNotification("Scaffold: " + (scaffoldEnabled ? "ВКЛ" : "ВЫКЛ")); ConfigManager.save(); }
            prevKeyScaffold = isPressed;
        }
        if (bindAutoTotem > 0) {
            boolean isPressed = InputUtil.isKeyPressed(client.getWindow().getHandle(), bindAutoTotem);
            if (isPressed && !prevKeyTotem) { autoTotemEnabled = !autoTotemEnabled; sendNotification("AutoTotem: " + (autoTotemEnabled ? "ВКЛ" : "ВЫКЛ")); ConfigManager.save(); }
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
}
