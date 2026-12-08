package com.cheat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.MinecraftClient;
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

    // --- CHEST ESP ---
    public static boolean chestEspEnabled = false;
    public static float chestEspRange = 32.0f;
    public static List<BlockPos> foundChests = new ArrayList<>();
    
    // --- X-RAY (Block ESP) ---
    public static boolean xrayEnabled = false;
    public static float xrayRange = 32.0f;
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

    public static int watermarkX = 10; public static int watermarkY = 10;
    public static int targetHudX = 10; public static int targetHudY = 60;
    public static int arrayListX = 10; public static int arrayListY = 120;
    public static int keybindsX = 10; public static int keybindsY = 200;
    public static int positionX = 10; public static int positionY = 260;
    public static int armorX = 10; public static int armorY = 300;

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

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.currentScreen != null && client.currentScreen.getClass() == TitleScreen.class) {
                client.setScreen(new CustomTitleScreen());
            }

            while (guiKey.wasPressed()) client.setScreen(new ConfigScreen());
            
            if (autosprintEnabled && client.player != null && client.currentScreen == null) {
                if (client.options.forwardKey.isPressed()) client.player.setSprinting(true);
            }
            if (hitTicks > 0) hitTicks--;

            // --- СКАНЕР БЛОКОВ (Раз в секунду, чтобы не лагало) ---
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastBlockScan > 1000) {
                lastBlockScan = currentTime;
                
                if (client.player != null && client.world != null) {
                    // Сканер сундуков
                    if (chestEspEnabled) {
                        foundChests.clear();
                        int r = (int) chestEspRange;
                        BlockPos pPos = client.player.getBlockPos();
                        for (BlockPos pos : BlockPos.iterate(pPos.add(-r, -r, -r), pPos.add(r, r, r))) {
                            BlockEntity be = client.world.getBlockEntity(pos);
                            if (be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity || be instanceof EnderChestBlockEntity || be instanceof ShulkerBoxBlockEntity) {
                                foundChests.add(pos.toImmutable());
                            }
                        }
                    } else foundChests.clear();

                    // Сканер руд
                    if (xrayEnabled) {
                        foundOres.clear();
                        int r = (int) xrayRange;
                        BlockPos pPos = client.player.getBlockPos();
                        for (BlockPos pos : BlockPos.iterate(pPos.add(-r, -r, -r), pPos.add(r, r, r))) {
                            BlockState state = client.world.getBlockState(pos);
                            if (isSelectedOre(state.getBlock())) {
                                foundOres.add(pos.toImmutable());
                            }
                        }
                    } else foundOres.clear();
                }
            }
            // ---------------------------------------------------

            // ЛОГИКА ЧАСТИЦ В МИРЕ
            if (worldParticlesEnabled && client.player != null && client.world != null) {
                if (particles.size() < 100 && Math.random() < 0.2) {
                    Vec3d pPos = client.player.getPos();
                    double offsetX = (Math.random() - 0.5) * 20;
                    double offsetY = Math.random() * 6;
                    double offsetZ = (Math.random() - 0.5) * 20;
                    Vec3d spawnPos = new Vec3d(pPos.x + offsetX, pPos.y + offsetY, pPos.z + offsetZ);
                    particles.add(new WorldParticle(spawnPos, worldParticleType));
                }

                Iterator<WorldParticle> iterator = particles.iterator();
                while (iterator.hasNext()) {
                    WorldParticle p = iterator.next();
                    p.update();
                    if (p.life <= 0) iterator.remove();
                }
            } else {
                particles.clear();
            }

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

            // --- ОТРИСОВКА CHEST ESP ---
            if (chestEspEnabled) {
                for (BlockPos pos : foundChests) {
                    drawBlockBox(drawContext, pos, client, 0xFF00FFFF); // Бирюзовый
                }
            }

            // --- ОТРИСОВКА X-RAY ---
            if (xrayEnabled) {
                for (BlockPos pos : foundOres) {
                    BlockState state = client.world.getBlockState(pos);
                    int color = getOreColor(state.getBlock());
                    drawBlockBox(drawContext, pos, client, color);
                }
            }

            // --- ОТРИСОВКА ЧАСТИЦ В МИРЕ ---
            if (worldParticlesEnabled) {
                for (WorldParticle p : particles) {
                    float[] screenPos = project2D(p.pos, client);
                    if (screenPos != null) {
                        int alpha = (int) (p.life * 255);
                        drawWorldParticle(drawContext, (int)screenPos[0], (int)screenPos[1], p.type, alpha);
                    }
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

            // (Остальная отрисовка HUD, ESP, Target ESP, GigaHat и т.д. остается без изменений)
            if (compassEnabled) { /* ... */ }
            // ... (пропущено для краткости, но ты вставляешь свой старый код HUD)
            
            // ВАЖНО: Вставь сюда старый код HUD (ArrayList, Keybinds, Position, Armor, GigaHat, ESP, Target ESP, Block Overlay, Jump Circle, Watermark, Target HUD)
        });
    }

    // --- ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ДЛЯ БЛОКОВ ---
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
        if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) return 0xFF00FFFF; // Голубой
        if (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE) return 0xFFFFD700; // Золотой
        if (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE) return 0xFFD3D3D3; // Светло-серый
        if (block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE) return 0xFF333333; // Темно-серый
        if (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE) return 0xFFFF0000; // Красный
        if (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE) return 0xFF0000FF; // Синий
        if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) return 0xFF00FF00; // Зеленый
        if (block == Blocks.ANCIENT_DEBRIS) return 0xFF8B4513; // Коричневый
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
            // Легкая заливка
            float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
            for (float[] p : pts) {
                minX = Math.min(minX, p[0]); minY = Math.min(minY, p[1]);
                maxX = Math.max(maxX, p[0]); maxY = Math.max(maxY, p[1]);
            }
            context.fill((int)minX, (int)minY, (int)maxX, (int)maxY, (color & 0x00FFFFFF) | 0x30000000);
        }
    }

    // (Все остальные методы: project2D, drawLine2D, updateKillAura и т.д. остаются как в прошлом коде. 
    // Для экономии места я их не дублирую, вставь свои старые реализации).
    // ...
            }
