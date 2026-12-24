package com.cheat;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

public class ConfigScreen extends Screen {

    public int currentTab = 1;
    public static boolean isRussian = true;

    private String searchQuery = "";
    private boolean searchFocused = false;
    private String openSettings = null;
    private boolean swingPosOpen = false;

    private boolean musicOpen = false;
    private String musicQuery = "";
    private boolean musicSearchFocused = false;

    private boolean hudEditorOpen = false;

    private boolean isDraggingWatermark = false;
    private boolean isDraggingTargetHud = false;
    private boolean isDraggingArrayList = false;
    private boolean isDraggingKeybinds = false;
    private boolean isDraggingPosition = false;
    private boolean isDraggingArmor = false;
    private boolean isDraggingViewModel = false;
    private double dragOffsetX = 0, dragOffsetY = 0;
    private int waitingForBind = -1;

    private final Map<String, Integer> scrollOffsets = new HashMap<>();

    private static final int[] COLOR_PRESETS = {
            0xFF8B5CF6,
            0xFF3B82F6,
            0xFF06B6D4,
            0xFF22C55E,
            0xFFEC4899,
            0xFFF97316,
            0xFFEF4444
    };

    private static final String[] CAT_IDS = {"Combat", "Movement", "Visuals", "Player", "Miscellaneous"};
    private static final String[] CAT_EN = {"Combat", "Movement", "Visuals", "Player", "Miscellaneous"};
    private static final String[] CAT_RU = {"Бой", "Движение", "Визуал", "Игрок", "Разное"};

    private static final List<ModuleItem> MODULES = new ArrayList<>();

    static {
        MODULES.add(new ModuleItem("KillAura", "KillAura", "КиллАура", "Combat", () -> CheatClient.killAuraEnabled, true));
        MODULES.add(new ModuleItem("AutoTotem", "AutoTotem", "Авто-Тотем", "Combat", () -> CheatClient.autoTotemEnabled, true));
        MODULES.add(new ModuleItem("NoFriendDamage", "NoTeamDmg", "Без тиммейтов", "Combat", () -> CheatClient.noFriendDamageEnabled, false));
        MODULES.add(new ModuleItem("TeamCheck", "TeamCheck", "Авто-Тим", "Combat", () -> CheatClient.teamCheckEnabled, false));

        MODULES.add(new ModuleItem("Scaffold", "Scaffold", "Скаффолд", "Movement", () -> CheatClient.scaffoldEnabled, true));
        MODULES.add(new ModuleItem("AutoSprint", "AutoSprint", "Авто-Бег", "Movement", () -> CheatClient.autosprintEnabled, false));
        MODULES.add(new ModuleItem("FreeCam", "FreeCam", "Своб. камера", "Movement", () -> CheatClient.freeCamEnabled, true));

        MODULES.add(new ModuleItem("ESP", "ESP", "ESP", "Visuals", () -> CheatClient.espEnabled, true));
        MODULES.add(new ModuleItem("TargetESP", "TargetESP", "ESP цели", "Visuals", () -> CheatClient.targetEspEnabled, true));
        MODULES.add(new ModuleItem("PlayerOutline", "Outline", "Обводка", "Visuals", () -> CheatClient.playerOutlineEnabled, false));
        MODULES.add(new ModuleItem("ChestESP", "ChestESP", "ESP сундук.", "Visuals", () -> CheatClient.chestEspEnabled, true));
        MODULES.add(new ModuleItem("X-Ray", "X-Ray", "X-Ray", "Visuals", () -> CheatClient.xrayEnabled, true));
        MODULES.add(new ModuleItem("GigaHat", "GigaHat", "Гига-Шляпа", "Visuals", () -> CheatClient.gigaHatEnabled, true));
        MODULES.add(new ModuleItem("JumpCircle", "JumpCircle", "Круг прыжка", "Visuals", () -> CheatClient.jumpCircleEnabled, true));
        MODULES.add(new ModuleItem("BlockOverlay", "BlockOverlay", "Обводка бл.", "Visuals", () -> CheatClient.blockOverlayEnabled, false));
        MODULES.add(new ModuleItem("Weather", "Weather", "Погода", "Visuals", () -> CheatClient.weatherEnabled, false));
        MODULES.add(new ModuleItem("Fog", "Fog", "Туман", "Visuals", () -> CheatClient.fogEnabled, false));
        MODULES.add(new ModuleItem("NoFire", "NoFire", "Убрать огонь", "Visuals", () -> CheatClient.noFireEnabled, false));
        MODULES.add(new ModuleItem("WorldParticles", "Particles", "Частицы", "Visuals", () -> CheatClient.worldParticlesEnabled, true));
        MODULES.add(new ModuleItem("WorldSnow", "WorldSnow", "Снег", "Visuals", () -> CheatClient.worldSnowEnabled, true));
        MODULES.add(new ModuleItem("ViewModel", "ViewModel", "Руки (VM)", "Visuals", () -> CheatClient.viewModelEnabled, false));
        MODULES.add(new ModuleItem("SwingAnim", "SwingAnim", "Анимация рук", "Visuals", () -> CheatClient.swingAnimEnabled, true));
        MODULES.add(new ModuleItem("CustomSky", "CustomSky", "Кастом небо", "Visuals", () -> CheatClient.customSkyEnabled, true));
        MODULES.add(new ModuleItem("HitParticles", "HitParticles", "Частицы уд.", "Visuals", () -> CheatClient.hitParticlesEnabled, true));
        MODULES.add(new ModuleItem("HandGlow", "HandGlow", "Свечение руки", "Visuals", () -> CheatClient.handGlowEnabled, true));
        MODULES.add(new ModuleItem("Tracers", "Tracers", "Трассеры", "Visuals", () -> CheatClient.tracersEnabled, true));

        MODULES.add(new ModuleItem("Watermark", "Watermark", "Ватермарка", "Player", () -> CheatClient.watermarkEnabled, false));
        MODULES.add(new ModuleItem("ArrayList", "ArrayList", "Список", "Player", () -> CheatClient.arrayListEnabled, false));
        MODULES.add(new ModuleItem("KeybindsHUD", "Keybinds", "Клавиши", "Player", () -> CheatClient.keybindsHudEnabled, false));
        MODULES.add(new ModuleItem("PositionHUD", "Position", "Координ.", "Player", () -> CheatClient.positionHudEnabled, false));
        MODULES.add(new ModuleItem("Compass", "Compass", "Компас", "Player", () -> CheatClient.compassEnabled, false));
        MODULES.add(new ModuleItem("ArmorHUD", "ArmorHUD", "Броня", "Player", () -> CheatClient.armorHudEnabled, false));
        MODULES.add(new ModuleItem("TargetHUD", "TargetHUD", "Цель HUD", "Player", () -> CheatClient.targetHudEnabled, false));
        MODULES.add(new ModuleItem("MusicHUD", "MusicHUD", "Плеер HUD", "Player", () -> CheatClient.musicHudEnabled, false));
        MODULES.add(new ModuleItem("Freelook", "Freelook", "Своб. обзор", "Player", () -> CheatClient.freelookEnabled, true));
        MODULES.add(new ModuleItem("PotionHUD", "PotionHUD", "Зелья HUD", "Player", () -> CheatClient.potionHudEnabled, true));
        MODULES.add(new ModuleItem("CooldownHUD", "CooldownHUD", "Кулдаун HUD", "Player", () -> CheatClient.cooldownHudEnabled, true));

        MODULES.add(new ModuleItem("HitSound", "HitSound", "Звук удара", "Miscellaneous", () -> CheatClient.hitSoundEnabled, true));
        MODULES.add(new ModuleItem("AntiBan", "AntiBan", "Обход бана", "Miscellaneous", () -> CheatClient.deviceSpoofEnabled, true));
        MODULES.add(new ModuleItem("ItemDelay", "ItemDelay", "Задержка предм.", "Miscellaneous", () -> CheatClient.itemDelayEnabled, true));
        MODULES.add(new ModuleItem("SaveConfig", "SaveConfig", "Сохранить", "Miscellaneous", () -> false, false));
        MODULES.add(new ModuleItem("ResetConfig", "ResetConfig", "Сброс", "Miscellaneous", () -> false, false));
    }

    public ConfigScreen() {
        super(Text.literal("D1dat Client | ClickGUI"));
    }

    private boolean inRect(double mx, double my, int rx, int ry, int rw, int rh) {
        return mx >= rx && mx <= rx + rw && my >= ry && my <= ry + rh;
    }

    private String L(String en, String ru) {
        return isRussian ? ru : en;
    }

    private int accent() { return CheatClient.menuAccentColor; }
    private int colBg() { return CheatClient.menuLightTheme ? 0xC8F4F6FF : 0xD8141424; }
    private int colHeader() { return CheatClient.menuLightTheme ? 0xE8FFFFFF : 0xE81E1B32; }
    private int colBorder() { return CheatClient.menuLightTheme ? 0x88FFFFFF : 0x66FFFFFF; }
    private int colLine() { return CheatClient.menuLightTheme ? 0x339B8FB8 : 0x44FFFFFF; }
    private int textMain() { return CheatClient.menuLightTheme ? 0xFF14162A : 0xFFF4F2FF; }
    private int textDim() { return CheatClient.menuLightTheme ? 0xFF6B7189 : 0xFF9C98B8; }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        if (CheatClient.menuBlurEnabled && this.client != null && this.client.world != null) {
            this.applyBlur(delta);
        }
        if (CheatClient.menuLightTheme) {
            context.fill(0, 0, this.width, this.height, 0x66E4E9F5);
        } else {
            context.fill(0, 0, this.width, this.height, 0xA0080812);
        }
    }

    private static class ModuleItem {
        final String id, enName, ruName, category;
        final BooleanSupplier enabledSupplier;
        final boolean hasSettings;
        final String searchKey;

        ModuleItem(String id, String enName, String ruName, String category, BooleanSupplier enabledSupplier, boolean hasSettings) {
            this.id = id;
            this.enName = enName;
            this.ruName = ruName;
            this.category = category;
            this.enabledSupplier = enabledSupplier;
            this.hasSettings = hasSettings;
            this.searchKey = (id + " " + enName + " " + ruName).toLowerCase();
        }

        boolean isEnabled() { return enabledSupplier.getAsBoolean(); }
        String displayName(boolean russian) { return russian ? ruName : enName; }
    }

    private void drawRoundedRect(DrawContext context, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        if (r <= 0) {
            context.fill(x, y, x + w, y + h, color);
            return;
        }
        r = Math.min(r, Math.min(w / 2, h / 2));
        if (r > 4) r = 4;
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

    private void drawGlassGlow(DrawContext context, int x, int y, int w, int h, int r, float strength) {
        if (strength <= 0.01f) return;
        int acc = accent();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        int baseA = (int) (Math.min(1f, strength) * 55f);
        for (int i = 2; i >= 1; i--) {
            int a = Math.max(4, baseA / i);
            int col = (a << 24) | (acc & 0x00FFFFFF);
            drawRoundedRect(context, x - i, y - i, w + i * 2, h + i * 2, r + i, col);
        }
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private void drawGlassPanel(DrawContext context, int x, int y, int w, int h, int r, float glow) {
        drawGlassGlow(context, x, y, w, h, r, glow * CheatClient.menuGlowIntensity);
        drawRoundedRect(context, x, y, w, h, r, colBorder());
        drawRoundedRect(context, x + 1, y + 1, w - 2, h - 2, Math.max(1, r - 1), colBg());
        drawRoundedRect(context, x + 2, y + 2, w - 4, Math.min(h - 4, 14), Math.max(1, r - 2), 0x22FFFFFF);
        drawRoundedRect(context, x + 2, y + h - 7, w - 4, 5, Math.max(1, r - 3), 0x18000000);
        drawRoundedRect(context, x + 3, y + 3, 3, Math.max(4, h - 6), 2, (0xCC << 24) | (accent() & 0x00FFFFFF));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        if (hudEditorOpen) {
            renderHudEditor(context, mouseX, mouseY);
            return;
        }

        int previewW = 86;
        int previewGap = 4;
        int colGap = 4;
        int maxMenuW = 540;

        int avail = this.width - 8;
        int menuW = Math.min(maxMenuW, avail - previewW - previewGap);
        if (menuW < 240) menuW = Math.max(200, avail - previewW - previewGap);

        int totalBlockW = previewW + previewGap + menuW;
        int blockStartX = Math.max(4, (this.width - totalBlockW) / 2);
        int menuStartX = blockStartX + previewW + previewGap;
        int previewX = menuStartX - previewGap - previewW;
        int colW = (menuW - colGap * 4) / 5;

        int bottomSpace = 40;
        int colH = Math.min(286, Math.max(120, this.height - bottomSpace - 18));
        int topY = Math.max(18, (this.height - colH - bottomSpace) / 2 + 8);

        drawPreviewPanel(context, previewX, topY, previewW, colH);

        context.drawTextWithShadow(this.textRenderer,
                "D1dat Client | " + MinecraftClient.getInstance().getCurrentFps() + " FPS",
                menuStartX, Math.max(4, topY - 13), accent());

        int gearW = 64, gearH = 15;
        int gearX = menuStartX + menuW - gearW;
        int gearY = Math.max(3, topY - 16);
        boolean gearHover = inRect(mouseX, mouseY, gearX, gearY, gearW, gearH);
        drawGlassPanel(context, gearX, gearY, gearW, gearH, 6, gearHover ? 1.0f : 0.35f);
        context.drawCenteredTextWithShadow(this.textRenderer,
                "⚙ HUD", gearX + gearW / 2, gearY + 4, gearHover ? accent() : textMain());

        String q = searchQuery.isEmpty() ? null : searchQuery.toLowerCase();

        for (int c = 0; c < 5; c++) {
            int x = menuStartX + c * (colW + colGap);
            int y = topY;

            List<ModuleItem> visible = new ArrayList<>();
            for (ModuleItem m : MODULES) {
                if (!m.category.equals(CAT_IDS[c])) continue;
                if (q != null && !m.searchKey.contains(q)) continue;
                visible.add(m);
            }

            drawGlassPanel(context, x, y, colW, colH, 8, 0.35f);
            drawRoundedRect(context, x + 1, y + 1, colW - 2, 19, 7, colHeader());
            context.fill(x + 4, y + 19, x + colW - 4, y + 20, colLine());

            String header = isRussian ? CAT_RU[c] : CAT_EN[c];
            context.drawCenteredTextWithShadow(this.textRenderer, header, x + colW / 2, y + 6, textMain());

            int listAreaH = colH - 22;
            int count = Math.max(1, visible.size());
            int rowH = Math.max(9, Math.min(13, listAreaH / count));

            int maxScroll = Math.max(0, visible.size() * rowH - listAreaH);
            int scroll = Math.min(maxScroll, scrollOffsets.getOrDefault(CAT_IDS[c], 0));

            context.enableScissor(x + 2, y + 20, x + colW - 2, y + colH - 2);

            int listY = y + 22 - scroll;
            for (ModuleItem m : visible) {
                if (listY + rowH >= y + 20 && listY <= y + colH) {
                    boolean enabled = m.isEnabled();
                    boolean hover = inRect(mouseX, mouseY, x + 2, listY, colW - 4, rowH);
                    if (hover) drawRoundedRect(context, x + 2, listY, colW - 4, rowH, 3, 0x33FFFFFF);

                    int nameColor = enabled ? accent() : textMain();
                    context.drawTextWithShadow(this.textRenderer, m.displayName(isRussian), x + 5, listY + (rowH - 8) / 2, nameColor);

                    String mark = m.hasSettings ? "⚙" : (enabled ? "+" : "-");
                    int markColor = m.hasSettings ? accent() : (enabled ? accent() : textDim());
                    context.drawTextWithShadow(this.textRenderer, mark, x + colW - 12, listY + (rowH - 8) / 2, markColor);
                }
                listY += rowH;
            }
            context.disableScissor();

            if (maxScroll > 0) {
                int trackH = listAreaH - 6;
                int thumbH = Math.max(12, (int) (trackH * (listAreaH / (float) (visible.size() * rowH))));
                int thumbY = y + 23 + (int) ((trackH - thumbH) * (scroll / (float) maxScroll));
                drawRoundedRect(context, x + colW - 4, y + 23, 2, trackH, 1, 0x33FFFFFF);
                drawRoundedRect(context, x + colW - 4, thumbY, 2, thumbH, 1, accent());
            }
        }

        if (musicOpen) context.fill(0, 0, this.width, this.height, 0x90000000);

        int searchW = 150, searchH = 16;
        int searchX = (this.width - searchW) / 2 - 28;
        int searchY = this.height - 24;

        drawGlassPanel(context, searchX, searchY, searchW, searchH, 6, searchFocused ? 0.9f : 0.2f);
        String shown = searchQuery.isEmpty() ? L("Search", "Поиск") : searchQuery;
        context.drawTextWithShadow(this.textRenderer, shown, searchX + 6, searchY + 4,
                searchQuery.isEmpty() ? textDim() : textMain());

        int musicBtnX = searchX + searchW + 6;
        boolean musicHover = inRect(mouseX, mouseY, musicBtnX, searchY, 48, 16);
        drawGlassPanel(context, musicBtnX, searchY, 48, 16, 6, musicOpen || musicHover ? 0.9f : 0.2f);
        context.drawCenteredTextWithShadow(this.textRenderer, "♫ Music", musicBtnX + 24, searchY + 4,
                musicOpen || musicHover ? accent() : textMain());

        int circlesStartX = musicBtnX + 48 + 8;
        int circleY = searchY + 8;
        for (int i = 0; i < COLOR_PRESETS.length; i++) {
            int cx = circlesStartX + i * 13;
            boolean hov = inRect(mouseX, mouseY, cx - 5, circleY - 5, 10, 10);
            boolean sel = CheatClient.menuAccentColor == COLOR_PRESETS[i];
            if (sel || hov) {
                RenderSystem.enableBlend();
                RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
                drawFilledCircle(context, cx, circleY, 6, 0x55FFFFFF);
                RenderSystem.defaultBlendFunc();
                RenderSystem.disableBlend();
            }
            drawFilledCircle(context, cx, circleY, 4, COLOR_PRESETS[i]);
            if (sel) drawFilledCircle(context, cx, circleY, 1, 0xFFFFFFFF);
        }

        String hint = L("LMB name = toggle | LMB icon = settings | R = close",
                "Тап по названию = вкл/выкл | Тап по значку = настройки | R = закрыть");
        context.drawCenteredTextWithShadow(this.textRenderer, hint, this.width / 2, this.height - 8, textDim());

        drawLangButton(context, mouseX, mouseY);

        if (musicOpen) renderMusicWindow(context, mouseX, mouseY);
        else if (openSettings != null) renderSettingsOverlay(context, mouseX, mouseY);

        if (waitingForBind != -1) {
            context.fill(0, 0, this.width, this.height, 0xAA000000);
            context.drawCenteredTextWithShadow(this.textRenderer, L("Press key...", "Нажми клавишу..."), this.width / 2, this.height / 2 - 10, 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer, L("ESC - clear", "ESC - очистить"), this.width / 2, this.height / 2 + 10, 0xAAAAAA);
        }
    }

    private void renderHudEditor(DrawContext context, int mouseX, int mouseY) {
        int gridStep = 20;
        for (int x = 0; x < this.width; x += gridStep) context.fill(x, 0, x + 1, this.height, 0x14FFFFFF);
        for (int y = 0; y < this.height; y += gridStep) context.fill(0, y, this.width, y + 1, 0x14FFFFFF);

        MinecraftClient client = MinecraftClient.getInstance();

        int barW = Math.min(520, this.width - 16);
        int barH = 24;
        int barX = (this.width - barW) / 2;
        int barY = 6;
        CheatClient.drawHudGlassPanel(context, barX, barY, barW, barH, 8, 0.8f);
        context.drawTextWithShadow(this.textRenderer, L("HUD EDITOR", "РЕДАКТОР HUD"), barX + 10, barY + 8, accent());

        int bx = barX + 86;
        boolean hTheme = inRect(mouseX, mouseY, bx, barY + 4, 74, 16);
        drawRoundedRect(context, bx, barY + 4, 74, 16, 5, hTheme ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                L("Theme: ", "Тема: ") + (CheatClient.menuLightTheme ? L("Light", "Светл") : L("Dark", "Тёмн")),
                bx + 37, barY + 8, hTheme ? 0xFFFFFF : textMain());
        bx += 80;

        boolean hBlur = inRect(mouseX, mouseY, bx, barY + 4, 64, 16);
        drawRoundedRect(context, bx, barY + 4, 64, 16, 5, hBlur ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                L("Blur: ", "Блюр: ") + (CheatClient.menuBlurEnabled ? "ON" : "OFF"),
                bx + 32, barY + 8, hBlur ? 0xFFFFFF : textMain());
        bx += 70;

        boolean hGlowMinus = inRect(mouseX, mouseY, bx, barY + 4, 18, 16);
        drawRoundedRect(context, bx, barY + 4, 18, 16, 5, hGlowMinus ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "-", bx + 9, barY + 8, textMain());
        bx += 22;

        context.drawTextWithShadow(this.textRenderer, (int) (CheatClient.menuGlowIntensity * 100) + "%", bx, barY + 8, textMain());
        bx += 30;

        boolean hGlowPlus = inRect(mouseX, mouseY, bx, barY + 4, 18, 16);
        drawRoundedRect(context, bx, barY + 4, 18, 16, 5, hGlowPlus ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "+", bx + 9, barY + 8, textMain());
        bx += 24;

        boolean hReset = inRect(mouseX, mouseY, bx, barY + 4, 56, 16);
        drawRoundedRect(context, bx, barY + 4, 56, 16, 5, hReset ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, L("Reset", "Сброс"), bx + 28, barY + 8, hReset ? 0xFFFFFF : textMain());

        int closeW = 54;
        int closeX = barX + barW - closeW - 6;
        boolean hClose = inRect(mouseX, mouseY, closeX, barY + 4, closeW, 16);
        drawRoundedRect(context, closeX, barY + 4, closeW, 16, 5, hClose ? accent() : 0xFF3A2A4A);
        context.drawCenteredTextWithShadow(this.textRenderer, L("Back", "Назад"), closeX + closeW / 2, barY + 8, 0xFFFFFF);

        if (client.player != null && client.world != null) {
            List<CheatClient.HudBox> boxes = CheatClient.getHudBoxes(client);
            for (CheatClient.HudBox b : boxes) {
                boolean active = b.id.equals(CheatClient.chatDraggingHud);
                boolean hover = inRect(mouseX, mouseY, b.x, b.y, b.w, b.h);
                float glow = active ? 1.2f : (hover ? 0.8f : 0.35f);
                CheatClient.drawHudGlassPanel(context, b.x, b.y, b.w, b.h, 7, glow);
                context.drawTextWithShadow(this.textRenderer, b.name, b.x + 6, b.y + 4, textMain());
                if (active) context.drawBorder(b.x, b.y, b.w, b.h, accent());
            }
        }

        context.drawCenteredTextWithShadow(this.textRenderer,
                L("Drag HUD widgets to move | R / Back = close editor",
                        "Перетаскивай виджеты HUD | R / Назад = закрыть"),
                this.width / 2, this.height - 12, textDim());
    }

    private void drawFilledCircle(DrawContext context, int cx, int cy, int r, int color) {
        if (r <= 0) return;
        for (int y = -r; y <= r; y++) {
            for (int x = -r; x <= r; x++) {
                if (x * x + y * y <= r * r) {
                    context.fill(cx + x, cy + y, cx + x + 1, cy + y + 1, color);
                }
            }
        }
    }

    // ================= 3D PREVIEW =================

    private static class PreviewQuad {
        final float[][] pts = new float[4][2];
        final float u1, v1, u2, v2;
        final float depth;

        PreviewQuad(float[][] pts, float u1, float v1, float u2, float v2, float depth) {
            for (int i = 0; i < 4; i++) {
                this.pts[i][0] = pts[i][0];
                this.pts[i][1] = pts[i][1];
            }
            this.u1 = u1;
            this.v1 = v1;
            this.u2 = u2;
            this.v2 = v2;
            this.depth = depth;
        }
    }

    private void drawPreviewPanel(DrawContext context, int px, int py, int pw, int ph) {
        drawGlassPanel(context, px, py, pw, ph, 8, CheatClient.playerOutlineEnabled ? 0.8f : 0.3f);
        drawRoundedRect(context, px + 1, py + 1, pw - 2, 18, 7, colHeader());
        context.drawCenteredTextWithShadow(this.textRenderer, "PREVIEW", px + pw / 2, py + 6, textMain());
        context.fill(px + 4, py + 20, px + pw - 4, py + 21, colLine());

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        Identifier skin = client.player.getSkinTextures().texture();
        if (skin != null) {
            float cx = px + pw / 2.0f;
            float cy = py + 24.0f + (ph - 40.0f) / 2.0f;

            float perspBase = 35f / 45f;
            float scaleByH = (ph - 48f) / (32f * perspBase);
            float scaleByW = (pw - 14f) / (16f * perspBase);
            float scale = Math.max(2.4f, Math.min(scaleByH, scaleByW));

            long time = System.currentTimeMillis();
            float yaw = (float) Math.toRadians((time % 6000) / 6000.0 * 360.0);
            float pitch = (float) Math.toRadians(-10.0 + Math.sin(time / 700.0) * 4.0);
            float bob = (float) Math.sin(time / 450.0) * 1.0f;

            boolean slim = client.player.getSkinTextures().model() == SkinTextures.Model.SLIM;
            int armW = slim ? 3 : 4;
            int armOutX = slim ? 2 : 4;

            List<PreviewQuad> quads = new ArrayList<>();
            float tw = 64f, th = 64f;

            addSkinBox(quads, cx, cy + bob, scale, yaw, pitch, -4, 0, -2, 0, 12, 2, 0, 16, 4, 12, 4, tw, th);
            addSkinBox(quads, cx, cy + bob, scale, yaw, pitch, 0, 0, -2, 4, 12, 2, 16, 48, 4, 12, 4, tw, th);
            addSkinBox(quads, cx, cy + bob, scale, yaw, pitch, -4, 12, -2, 4, 24, 2, 16, 16, 8, 12, 4, tw, th);
            addSkinBox(quads, cx, cy + bob, scale, yaw, pitch, -4 - armOutX, 12, -2, -4, 24, 2, 40, 16, armW, 12, 4, tw, th);
            addSkinBox(quads, cx, cy + bob, scale, yaw, pitch, 4, 12, -2, 4 + armOutX, 24, 2, 32, 48, armW, 12, 4, tw, th);
            addSkinBox(quads, cx, cy + bob, scale, yaw, pitch, -4, 24, -4, 4, 32, 4, 0, 0, 8, 8, 8, tw, th);

            quads.sort(Comparator.comparingDouble(q -> -q.depth));

            RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
            RenderSystem.setShaderTexture(0, skin);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();

            Matrix4f mat = context.getMatrices().peek().getPositionMatrix();
            BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            for (PreviewQuad q : quads) {
                buffer.vertex(mat, q.pts[0][0], q.pts[0][1], 0).texture(q.u1, q.v1).color(255, 255, 255, 255);
                buffer.vertex(mat, q.pts[1][0], q.pts[1][1], 0).texture(q.u2, q.v1).color(255, 255, 255, 255);
                buffer.vertex(mat, q.pts[2][0], q.pts[2][1], 0).texture(q.u2, q.v2).color(255, 255, 255, 255);
                buffer.vertex(mat, q.pts[3][0], q.pts[3][1], 0).texture(q.u1, q.v2).color(255, 255, 255, 255);
            }
            var built = buffer.end();
            if (built != null) BufferRenderer.drawWithGlobalProgram(built);
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();

            if (CheatClient.espEnabled) {
                drawPreviewEspBox(context, cx, cy + bob, scale, yaw, pitch, -4.8f, -0.5f, -4.8f, 4.8f, 32.8f, 4.8f, 0xFFFF3333);
            }

            if (CheatClient.targetEspEnabled) {
                float[] hp = projectPreview(cx, cy + bob, scale, yaw, pitch, 0f, 34.5f, 0f);
                float pulse = (float) (Math.sin(time / 160.0) * 1.5);
                int mx = (int) hp[0];
                int my = (int) (hp[1] - 4 + pulse);
                context.fill(mx - 3, my, mx + 4, my + 1, accent());
                context.fill(mx, my - 3, mx + 1, my + 4, accent());
                context.fill(mx - 2, my - 2, mx + 3, my + 3, (0x66 << 24) | (accent() & 0x00FFFFFF));
            }
        }

        String nick = client.player.getGameProfile().getName();
        if (nick.length() > 10) nick = nick.substring(0, 9) + "…";
        context.drawCenteredTextWithShadow(this.textRenderer, nick, px + pw / 2, py + ph - 14,
                CheatClient.espEnabled ? 0xFFFF3333 : accent());
    }

    private float[] projectPreview(float cx, float cy, float scale, float yaw, float pitch, float x, float y, float z) {
        float y0 = y - 16f;
        float cosY = (float) Math.cos(yaw), sinY = (float) Math.sin(yaw);
        float cosP = (float) Math.cos(pitch), sinP = (float) Math.sin(pitch);

        float rx = x * cosY + z * sinY;
        float rz = -x * sinY + z * cosY;
        float ry = y0 * cosP - rz * sinP;
        float rz2 = y0 * sinP + rz * cosP;

        float zCam = rz2 + 45f;
        float persp = 35f / zCam;
        float sx = cx + rx * scale * persp;
        float sy = cy - ry * scale * persp;
        return new float[]{sx, sy, rx, ry, rz2};
    }

    private void addSkinBox(List<PreviewQuad> out, float cx, float cy, float scale, float yaw, float pitch,
                            float x1, float y1, float z1, float x2, float y2, float z2,
                            int u, int v, int w, int h, int d, float tw, float th) {
        addSkinQuad(out, cx, cy, scale, yaw, pitch,
                new float[]{x1, y2, z1}, new float[]{x2, y2, z1}, new float[]{x2, y1, z1}, new float[]{x1, y1, z1},
                (u + d) / tw, (v + d) / th, (u + d + w) / tw, (v + d + h) / th);
        addSkinQuad(out, cx, cy, scale, yaw, pitch,
                new float[]{x2, y2, z2}, new float[]{x1, y2, z2}, new float[]{x1, y1, z2}, new float[]{x2, y1, z2},
                (u + d + w + d) / tw, (v + d) / th, (u + d + w + d + w) / tw, (v + d + h) / th);
        addSkinQuad(out, cx, cy, scale, yaw, pitch,
                new float[]{x1, y2, z2}, new float[]{x1, y2, z1}, new float[]{x1, y1, z1}, new float[]{x1, y1, z2},
                u / tw, (v + d) / th, (u + d) / tw, (v + d + h) / th);
        addSkinQuad(out, cx, cy, scale, yaw, pitch,
                new float[]{x2, y2, z1}, new float[]{x2, y2, z2}, new float[]{x2, y1, z2}, new float[]{x2, y1, z1},
                (u + d + w) / tw, (v + d) / th, (u + d + w + d) / tw, (v + d + h) / th);
        addSkinQuad(out, cx, cy, scale, yaw, pitch,
                new float[]{x1, y2, z2}, new float[]{x2, y2, z2}, new float[]{x2, y2, z1}, new float[]{x1, y2, z1},
                (u + d) / tw, v / th, (u + d + w) / tw, (v + d) / th);
        addSkinQuad(out, cx, cy, scale, yaw, pitch,
                new float[]{x1, y1, z1}, new float[]{x2, y1, z1}, new float[]{x2, y1, z2}, new float[]{x1, y1, z2},
                (u + d + w) / tw, v / th, (u + d + w + w) / tw, (v + d) / th);
    }

    private void addSkinQuad(List<PreviewQuad> out, float cx, float cy, float scale, float yaw, float pitch,
                             float[] p1, float[] p2, float[] p3, float[] p4,
                             float u1, float v1, float u2, float v2) {
        float[] a = projectPreview(cx, cy, scale, yaw, pitch, p1[0], p1[1], p1[2]);
        float[] b = projectPreview(cx, cy, scale, yaw, pitch, p2[0], p2[1], p2[2]);
        float[] c = projectPreview(cx, cy, scale, yaw, pitch, p3[0], p3[1], p3[2]);
        float[] e = projectPreview(cx, cy, scale, yaw, pitch, p4[0], p4[1], p4[2]);

        float[][] proj = {
                {a[0], a[1]}, {b[0], b[1]}, {c[0], c[1]}, {e[0], e[1]}
        };
        float depth = (a[4] + b[4] + c[4] + e[4]) * 0.25f;
        out.add(new PreviewQuad(proj, u1, v1, u2, v2, depth));
    }

    private void drawPreviewEspBox(DrawContext context, float cx, float cy, float scale, float yaw, float pitch,
                                   float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        float[][] p = new float[8][];
        p[0] = projectPreview(cx, cy, scale, yaw, pitch, x1, y1, z1);
        p[1] = projectPreview(cx, cy, scale, yaw, pitch, x1, y1, z2);
        p[2] = projectPreview(cx, cy, scale, yaw, pitch, x2, y1, z2);
        p[3] = projectPreview(cx, cy, scale, yaw, pitch, x2, y1, z1);
        p[4] = projectPreview(cx, cy, scale, yaw, pitch, x1, y2, z1);
        p[5] = projectPreview(cx, cy, scale, yaw, pitch, x1, y2, z2);
        p[6] = projectPreview(cx, cy, scale, yaw, pitch, x2, y2, z2);
        p[7] = projectPreview(cx, cy, scale, yaw, pitch, x2, y2, z1);

        int[][] edges = {
                {0, 1}, {1, 2}, {2, 3}, {3, 0},
                {4, 5}, {5, 6}, {6, 7}, {7, 4},
                {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };
        for (int[] e : edges) drawPreviewLine(context, p[e[0]], p[e[1]], color);

        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (float[] pt : p) {
            minX = Math.min(minX, pt[0]);
            minY = Math.min(minY, pt[1]);
            maxY = Math.max(maxY, pt[1]);
        }
        int bx = (int) minX - 5;
        int by = (int) minY;
        int bh = (int) (maxY - minY);
        context.fill(bx, by, bx + 2, by + bh, 0xFF222222);
        context.fill(bx, by, bx + 2, by + bh, 0xFF00FF66);
    }

    private void drawPreviewLine(DrawContext context, float[] p1, float[] p2, int color) {
        if (p1 == null || p2 == null) return;
        int x1 = (int) p1[0], y1 = (int) p1[1], x2 = (int) p2[0], y2 = (int) p2[1];
        int dx = Math.abs(x2 - x1), dy = Math.abs(y2 - y1);
        int sx = x1 < x2 ? 1 : -1, sy = y1 < y2 ? 1 : -1;
        int err = dx - dy;
        while (true) {
            context.fill(x1, y1, x1 + 1, y1 + 1, color);
            if (x1 == x2 && y1 == y2) break;
            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x1 += sx; }
            if (e2 < dx) { err += dx; y1 += sy; }
        }
    }

    // ================= MUSIC =================

    private void renderMusicWindow(DrawContext context, int mouseX, int mouseY) {
        int w = 320, h = 210;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        drawGlassPanel(context, x, y, w, h, 10, 1.0f);
        context.drawTextWithShadow(this.textRenderer, "♫ Music Player", x + 12, y + 8, textMain());

        int closeX = x + w - 52, closeY = y + 6;
        boolean hClose = inRect(mouseX, mouseY, closeX, closeY, 44, 14);
        drawRoundedRect(context, closeX, closeY, 44, 14, 4, hClose ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, L("Close", "Закр."), closeX + 22, closeY + 3, hClose ? 0xFFFFFF : textMain());
        context.fill(x + 8, y + 24, x + w - 8, y + 25, colLine());

        int sX = x + 8, sY = y + 30, sW = w - 62;
        drawGlassPanel(context, sX, sY, sW, 16, 4, musicSearchFocused ? 0.8f : 0.1f);
        String ms = musicQuery.isEmpty() ? "кошмары / Причины..." : musicQuery;
        context.drawTextWithShadow(this.textRenderer, ms, sX + 5, sY + 4, musicQuery.isEmpty() ? textDim() : textMain());

        int findX = sX + sW + 4;
        boolean hFind = inRect(mouseX, mouseY, findX, sY, 46, 16);
        drawRoundedRect(context, findX, sY, 46, 16, 4, hFind ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, MusicManager.isLoading() ? "..." : L("Find", "Найти"), findX + 23, sY + 4, hFind ? 0xFFFFFF : textMain());

        int listY = y + 52;
        List<MusicManager.Track> list = MusicManager.getResults();
        if (list.isEmpty()) {
            context.drawTextWithShadow(this.textRenderer, L("Enter song and press Find", "Введи песню и нажми Найти"), x + 10, listY + 4, textDim());
        } else {
            int max = Math.min(list.size(), 6);
            for (int i = 0; i < max; i++) {
                MusicManager.Track tr = list.get(i);
                boolean hover = inRect(mouseX, mouseY, x + 6, listY, w - 12, 14);
                if (hover) drawRoundedRect(context, x + 6, listY, w - 12, 14, 3, 0x33FFFFFF);
                String title = tr.title + " - " + tr.artist;
                if (title.length() > 40) title = title.substring(0, 39) + "…";
                context.drawTextWithShadow(this.textRenderer, (i + 1) + ". " + title, x + 10, listY + 3,
                        MusicManager.isPlaying() && MusicManager.getCurrentName().startsWith(tr.title) ? accent() : textMain());
                listY += 15;
            }
        }

        int ctrlY = y + h - 44;
        context.fill(x + 8, ctrlY - 4, x + w - 8, ctrlY - 3, colLine());
        int ctrlX = x + 8;

        boolean hPlay = inRect(mouseX, mouseY, ctrlX, ctrlY, 54, 15);
        drawRoundedRect(context, ctrlX, ctrlY, 54, 15, 4, hPlay ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, MusicManager.isPlaying() ? L("Pause", "Пауза") : L("Play", "Плей"), ctrlX + 27, ctrlY + 3, hPlay ? 0xFFFFFF : textMain());
        ctrlX += 58;

        boolean hStop = inRect(mouseX, mouseY, ctrlX, ctrlY, 44, 15);
        drawRoundedRect(context, ctrlX, ctrlY, 44, 15, 4, hStop ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "Stop", ctrlX + 22, ctrlY + 3, hStop ? 0xFFFFFF : textMain());
        ctrlX += 48;

        boolean hPrev = inRect(mouseX, mouseY, ctrlX, ctrlY, 20, 15);
        drawRoundedRect(context, ctrlX, ctrlY, 20, 15, 4, hPrev ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "|<", ctrlX + 10, ctrlY + 3, hPrev ? 0xFFFFFF : textMain());
        ctrlX += 24;

        boolean hNext = inRect(mouseX, mouseY, ctrlX, ctrlY, 20, 15);
        drawRoundedRect(context, ctrlX, ctrlY, 20, 15, 4, hNext ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, ">|", ctrlX + 10, ctrlY + 3, hNext ? 0xFFFFFF : textMain());
        ctrlX += 24;

        boolean hMinus = inRect(mouseX, mouseY, ctrlX, ctrlY, 18, 15);
        drawRoundedRect(context, ctrlX, ctrlY, 18, 15, 4, hMinus ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "-", ctrlX + 9, ctrlY + 3, hMinus ? 0xFFFFFF : textMain());
        ctrlX += 22;

        boolean hPlus = inRect(mouseX, mouseY, ctrlX, ctrlY, 18, 15);
        drawRoundedRect(context, ctrlX, ctrlY, 18, 15, 4, hPlus ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "+", ctrlX + 9, ctrlY + 3, hPlus ? 0xFFFFFF : textMain());

        context.drawTextWithShadow(this.textRenderer, (int) (MusicManager.getVolume() * 100) + "%", x + w - 40, ctrlY + 3, textDim());
        String cur = L("Now: ", "Сейчас: ") + MusicManager.getCurrentName();
        if (cur.length() > 44) cur = cur.substring(0, 43) + "…";
        context.drawTextWithShadow(this.textRenderer, cur, x + 10, y + h - 14, accent());
    }

    private void drawLangButton(DrawContext context, int mouseX, int mouseY) {
        int bx = 8, by = this.height - 22, bw = 54, bh = 16;
        drawGlassPanel(context, bx, by, bw, bh, 5, 0.2f);
        boolean ruHover = inRect(mouseX, mouseY, bx, by, bw / 2, bh);
        boolean enHover = inRect(mouseX, mouseY, bx + bw / 2, by, bw / 2, bh);
        context.fill(bx + bw / 2, by + 2, bx + bw / 2 + 1, by + bh - 2, colLine());

        if (isRussian) drawRoundedRect(context, bx + 1, by + 1, bw / 2 - 1, bh - 2, 4, accent());
        else if (ruHover) drawRoundedRect(context, bx + 1, by + 1, bw / 2 - 1, bh - 2, 4, 0x44FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "RU", bx + bw / 4, by + 4, isRussian ? 0xFFFFFF : textDim());

        if (!isRussian) drawRoundedRect(context, bx + bw / 2 + 1, by + 1, bw / 2 - 2, bh - 2, 4, accent());
        else if (enHover) drawRoundedRect(context, bx + bw / 2 + 1, by + 1, bw / 2 - 2, bh - 2, 4, 0x44FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "EN", bx + bw * 3 / 4, by + 4, !isRussian ? 0xFFFFFF : textDim());
    }

    // ================= SETTINGS =================

    private int settingsOverlayHeight() {
        if ("SwingAnim".equals(openSettings) && swingPosOpen) return 294;
        return 200;
    }

    private void renderSettingsOverlay(DrawContext context, int mouseX, int mouseY) {
        int w = 220, h = settingsOverlayHeight();
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        drawGlassPanel(context, x, y, w, h, 10, 1.0f);
        String title = getModuleDisplayName(openSettings) + " - " + L("Settings", "Настройки");
        context.drawCenteredTextWithShadow(this.textRenderer, title, x + w / 2, y + 8, textMain());
        context.fill(x + 10, y + 22, x + w - 10, y + 23, colLine());

        int rowY = y + 30;
        if ("KillAura".equals(openSettings)) {
            drawSetting(context, L("Range", "Дистанция"), String.format("%.1f", CheatClient.killAuraRange), x + 12, rowY, mouseX, mouseY);
            drawSetting(context, L("CPS", "КПС"), String.valueOf(CheatClient.killAuraCps), x + 12, rowY + 26, mouseX, mouseY);
            drawModeButton(context, L("TeamCheck: ", "Авто-Тим: "), CheatClient.teamCheckEnabled ? L("ON", "ВКЛ") : L("OFF", "ВЫКЛ"), x + 12, rowY + 52, mouseX, mouseY);
            drawModeButton(context, L("Bind: ", "Клавиша: "), bindName(CheatClient.bindKillAura), x + 12, rowY + 78, mouseX, mouseY);
        } else if ("Scaffold".equals(openSettings)) {
            drawModeButton(context, L("Mode: ", "Режим: "), scaffoldModeName(CheatClient.scaffoldMode), x + 12, rowY, mouseX, mouseY);
            drawModeButton(context, L("Bind: ", "Клавиша: "), bindName(CheatClient.bindScaffold), x + 12, rowY + 26, mouseX, mouseY);
        } else if ("FreeCam".equals(openSettings)) {
            drawModeButton(context, L("Bind: ", "Клавиша: "), bindName(CheatClient.bindFreeCam), x + 12, rowY, mouseX, mouseY);
        } else if ("Freelook".equals(openSettings)) {
            drawModeButton(context, L("Bind: ", "Клавиша: "), bindName(CheatClient.bindFreelook), x + 12, rowY, mouseX, mouseY);
        } else if ("SwingAnim".equals(openSettings)) {
            int animMode = Math.min(Math.max(CheatClient.swingAnimMode, 0), 5);
            String mode = switch (animMode) {
                case 0 -> L("Default", "Стандарт");
                case 1 -> L("Smooth", "Плавная");
                case 2 -> L("Slide", "Сдвиг");
                case 3 -> L("Rotate", "Вращение");
                case 4 -> L("Wave", "Волна");
                case 5 -> L("Custom", "Кастом");
                default -> L("Default", "Стандарт");
            };
            drawModeButton(context, L("Animation: ", "Анимация: "), mode, x + 12, rowY, mouseX, mouseY);
            drawModeButton(context, L("Position: ", "Положение: "), swingPosOpen ? L("OPEN", "ОТКР") : L("CLOSED", "ЗАКР"), x + 12, rowY + 26, mouseX, mouseY);
            if (swingPosOpen) {
                drawModeButton(context, L("PosOn: ", "Поз: "), CheatClient.swingPosEnabled ? "ON" : "OFF", x + 12, rowY + 52, mouseX, mouseY);
                drawSetting(context, "X", String.format("%.2f", CheatClient.swingPosX), x + 12, rowY + 78, mouseX, mouseY);
                drawSetting(context, "Y", String.format("%.2f", CheatClient.swingPosY), x + 12, rowY + 104, mouseX, mouseY);
                drawSetting(context, "Z", String.format("%.2f", CheatClient.swingPosZ), x + 12, rowY + 130, mouseX, mouseY);
                drawSetting(context, "RotX", String.format("%.0f", CheatClient.swingRotX), x + 12, rowY + 156, mouseX, mouseY);
                drawSetting(context, "RotY", String.format("%.0f", CheatClient.swingRotY), x + 12, rowY + 182, mouseX, mouseY);
                drawSetting(context, "RotZ", String.format("%.0f", CheatClient.swingRotZ), x + 12, rowY + 208, mouseX, mouseY);
                drawModeButton(context, L("Preset: ", "Пресет: "), L("SIDE (Боком)", "БОКОМ"), x + 12, rowY + 234, mouseX, mouseY);
            }
        } else if ("CustomSky".equals(openSettings)) {
            drawSetting(context, L("Alpha", "Прозрачность"), String.format("%.2f", CheatClient.skyAlpha), x + 12, rowY, mouseX, mouseY);
            context.drawTextWithShadow(this.textRenderer, L("File: config/d1dat/sky.png", "Файл: config/d1dat/sky.png"), x + 12, rowY + 30, textDim());
        } else if ("HitParticles".equals(openSettings)) {
            String[] enModes = {"Crit", "Ench", "Flame", "Heart", "Totem"};
            String[] ruModes = {"Крит", "Зачар", "Огонь", "Сердце", "Тотем"};
            int m = Math.max(0, Math.min(CheatClient.hitParticleType, 4));
            drawModeButton(context, L("Type: ", "Тип: "), isRussian ? ruModes[m] : enModes[m], x + 12, rowY, mouseX, mouseY);
            drawSetting(context, L("Count", "Кол-во"), String.valueOf(CheatClient.hitParticleCount), x + 12, rowY + 26, mouseX, mouseY);
        } else if ("HandGlow".equals(openSettings)) {
            String[] enColors = {"White", "Blue", "Red", "Purple", "Cyan", "Green"};
            String[] ruColors = {"Белый", "Синий", "Красный", "Фиолетовый", "Голубой", "Зелёный"};
            int ci = Math.max(0, Math.min(CheatClient.handGlowColorIndex, 5));
            drawModeButton(context, L("Color: ", "Цвет: "), isRussian ? ruColors[ci] : enColors[ci], x + 12, rowY, mouseX, mouseY);
            drawSetting(context, L("Intensity", "Яркость"), String.format("%.2f", CheatClient.handGlowIntensity), x + 12, rowY + 26, mouseX, mouseY);
        } else if ("Tracers".equals(openSettings)) {
            String[] enColors = {"Purple", "Red", "Cyan", "Green", "White", "Gold"};
            String[] ruColors = {"Фиолет", "Красный", "Голубой", "Зелёный", "Белый", "Золото"};
            int ci = Math.max(0, Math.min(CheatClient.tracersColorIndex, 5));
            drawModeButton(context, L("Color: ", "Цвет: "), isRussian ? ruColors[ci] : enColors[ci], x + 12, rowY, mouseX, mouseY);
            drawSetting(context, L("Thickness", "Толщина"), String.format("%.1f", CheatClient.tracersThickness), x + 12, rowY + 26, mouseX, mouseY);
            drawModeButton(context, L("Players Only: ", "Только игроки: "), CheatClient.tracersPlayersOnly ? "ON" : "OFF", x + 12, rowY + 52, mouseX, mouseY);
        } else if ("AntiBan".equals(openSettings)) {
            String[] enProfiles = {"Vanilla", "Fabric", "Forge", "Lunar", "Feather"};
            String[] ruProfiles = {"Ванилла", "Fabric", "Forge", "Lunar", "Feather"};
            int p = Math.max(0, Math.min(CheatClient.deviceProfile, 4));
            drawModeButton(context, L("Device: ", "Устройство: "), isRussian ? ruProfiles[p] : enProfiles[p], x + 12, rowY, mouseX, mouseY);
            drawModeButton(context, L("Spoof UA: ", "Подмена UA: "), CheatClient.spoofUserAgent ? "ON" : "OFF", x + 12, rowY + 26, mouseX, mouseY);
            drawModeButton(context, L("New ID", "Новый ID"), CheatClient.fakeDeviceId == null || CheatClient.fakeDeviceId.isEmpty() ? "EMPTY" : CheatClient.fakeDeviceId.substring(0, 8) + "…", x + 12, rowY + 52, mouseX, mouseY);
        } else if ("ItemDelay".equals(openSettings)) {
            drawSetting(context, L("Delay ms", "Задержка мс"), String.valueOf(CheatClient.itemDelayMs), x + 12, rowY, mouseX, mouseY);
            drawModeButton(context, L("Throwables Only: ", "Только метат.: "), CheatClient.itemDelayThrowablesOnly ? "ON" : "OFF", x + 12, rowY + 26, mouseX, mouseY);
        } else if ("PotionHUD".equals(openSettings)) {
            drawModeButton(context, L("Timer: ", "Таймер: "), CheatClient.potionHudShowTimer ? "ON" : "OFF", x + 12, rowY, mouseX, mouseY);
        } else if ("CooldownHUD".equals(openSettings)) {
            drawModeButton(context, L("Show Name: ", "Имя: "), CheatClient.cooldownHudShowName ? "ON" : "OFF", x + 12, rowY, mouseX, mouseY);
        } else if ("GigaHat".equals(openSettings)) {
            drawSetting(context, L("Size", "Размер"), String.format("%.2f", CheatClient.gigaHatSize), x + 12, rowY, mouseX, mouseY);
            drawSetting(context, L("Speed", "Скорость"), String.format("%.2f", CheatClient.gigaHatSpeed), x + 12, rowY + 26, mouseX, mouseY);
        } else if ("JumpCircle".equals(openSettings)) {
            drawSetting(context, L("Time", "Время"), CheatClient.jumpCircleTime + "", x + 12, rowY, mouseX, mouseY);
            drawSetting(context, L("Radius", "Радиус"), String.format("%.1f", CheatClient.jumpCircleRadius), x + 12, rowY + 26, mouseX, mouseY);
        } else if ("ESP".equals(openSettings)) {
            drawModeButton(context, L("Mode: ", "Режим: "), CheatClient.espMode == 0 ? L("3D Box", "3D Бокс") : L("Skeleton", "Скелет"), x + 12, rowY, mouseX, mouseY);
        } else if ("TargetESP".equals(openSettings)) {
            String[] enModes = {"Spirits", "Spiral", "Marker"};
            String[] ruModes = {"Духи", "Спираль", "Маркер"};
            int m = Math.max(0, Math.min(CheatClient.targetEspMode, 2));
            drawModeButton(context, L("Visual: ", "Визуал: "), isRussian ? ruModes[m] : enModes[m], x + 12, rowY, mouseX, mouseY);
        } else if ("ChestESP".equals(openSettings)) {
            drawSetting(context, L("Range", "Дистанция"), (int) CheatClient.chestEspRange + "", x + 12, rowY, mouseX, mouseY);
        } else if ("X-Ray".equals(openSettings)) {
            drawSetting(context, L("Range", "Дистанция"), (int) CheatClient.xrayRange + "", x + 12, rowY, mouseX, mouseY);
            drawOreToggle(context, L("Diamond", "Алмаз"), CheatClient.showDiamond, x + 12, rowY + 28, mouseX, mouseY);
            drawOreToggle(context, L("Gold", "Золото"), CheatClient.showGold, x + 80, rowY + 28, mouseX, mouseY);
            drawOreToggle(context, L("Iron", "Железо"), CheatClient.showIron, x + 148, rowY + 28, mouseX, mouseY);
            drawOreToggle(context, L("Coal", "Уголь"), CheatClient.showCoal, x + 12, rowY + 46, mouseX, mouseY);
            drawOreToggle(context, L("Redstone", "Редстоун"), CheatClient.showRedstone, x + 80, rowY + 46, mouseX, mouseY);
            drawOreToggle(context, L("Lapis", "Лазурит"), CheatClient.showLapis, x + 148, rowY + 46, mouseX, mouseY);
            drawOreToggle(context, L("Emerald", "Изумруд"), CheatClient.showEmerald, x + 12, rowY + 64, mouseX, mouseY);
            drawOreToggle(context, L("Debris", "Обломок"), CheatClient.showDebris, x + 80, rowY + 64, mouseX, mouseY);
        } else if ("WorldSnow".equals(openSettings)) {
            drawSetting(context, L("Range", "Дистанция"), (int) CheatClient.snowRange + "", x + 12, rowY, mouseX, mouseY);
            drawSetting(context, L("Count", "Количество"), String.valueOf(CheatClient.snowCount), x + 12, rowY + 26, mouseX, mouseY);
            drawSetting(context, L("Size", "Размер"), String.format("%.1f", CheatClient.snowSize), x + 12, rowY + 52, mouseX, mouseY);
        } else if ("WorldParticles".equals(openSettings)) {
            String[] enModes = {"Firefly", "Snow", "Heart", "Star"};
            String[] ruModes = {"Светлячок", "Снег", "Сердечко", "Звезда"};
            int m = Math.max(0, Math.min(CheatClient.worldParticleType, 3));
            drawModeButton(context, L("Type: ", "Тип: "), isRussian ? ruModes[m] : enModes[m], x + 12, rowY, mouseX, mouseY);
        } else if ("HitSound".equals(openSettings)) {
            String[] enModes = {"Cat", "Explode", "Bell", "Purr"};
            String[] ruModes = {"Кошка", "Взрыв", "Колокол", "Мурчание"};
            int m = Math.max(0, Math.min(CheatClient.hitSoundType, 3));
            drawModeButton(context, L("Sound: ", "Звук: "), isRussian ? ruModes[m] : enModes[m], x + 12, rowY, mouseX, mouseY);
        } else {
            context.drawTextWithShadow(this.textRenderer, L("No settings.", "Нет настроек."), x + 12, rowY, textDim());
        }

        int closeX = x + w - 58, closeY = y + 5;
        boolean hoverClose = inRect(mouseX, mouseY, closeX, closeY, 52, 14);
        drawRoundedRect(context, closeX, closeY, 52, 14, 4, hoverClose ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, L("Close", "Закрыть"), closeX + 26, closeY + 3, hoverClose ? 0xFFFFFF : textMain());
    }

    private String getModuleDisplayName(String id) {
        for (ModuleItem m : MODULES) if (m.id.equals(id)) return m.displayName(isRussian);
        return id;
    }

    private String bindName(int key) {
        if (key <= 0 || key == GLFW.GLFW_KEY_UNKNOWN) return L("None", "Нет");
        return InputUtil.fromKeyCode(key, 0).getLocalizedText().getString();
    }

    private String scaffoldModeName(int mode) {
        return switch (mode) {
            case 0 -> L("Normal", "Обычный");
            case 1 -> L("Tower", "Башня");
            case 2 -> L("Forward", "Вперед");
            default -> L("Normal", "Обычный");
        };
    }

    private void drawSetting(DrawContext context, String name, String value, int x, int y, int mouseX, int mouseY) {
        context.drawTextWithShadow(this.textRenderer, name + ": " + value, x, y + 5, textMain());
        boolean hMinus = inRect(mouseX, mouseY, x + 110, y, 20, 18);
        boolean hPlus = inRect(mouseX, mouseY, x + 136, y, 20, 18);
        drawRoundedRect(context, x + 110, y, 20, 18, 4, hMinus ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "-", x + 120, y + 5, hMinus ? 0xFFFFFF : textMain());
        drawRoundedRect(context, x + 136, y, 20, 18, 4, hPlus ? accent() : 0x33FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "+", x + 146, y + 5, hPlus ? 0xFFFFFF : textMain());
    }

    private void drawModeButton(DrawContext context, String prefix, String value, int x, int y, int mouseX, int mouseY) {
        boolean hover = inRect(mouseX, mouseY, x, y, 190, 18);
        drawRoundedRect(context, x, y, 190, 18, 4, hover ? accent() : 0x33FFFFFF);
        context.drawTextWithShadow(this.textRenderer, prefix + value, x + 6, y + 5, hover ? 0xFFFFFF : textMain());
    }

    private void drawOreToggle(DrawContext context, String name, boolean state, int x, int y, int mouseX, int mouseY) {
        boolean hover = inRect(mouseX, mouseY, x, y, 64, 15);
        drawRoundedRect(context, x, y, 64, 15, 3, hover ? 0x44FFFFFF : 0x22FFFFFF);
        if (state) drawRoundedRect(context, x, y, 64, 15, 3, (0x44 << 24) | (accent() & 0x00FFFFFF));
        context.drawTextWithShadow(this.textRenderer, name, x + 4, y + 4, state ? accent() : textDim());
    }

    private void applySidePreset() {
        CheatClient.swingPosEnabled = true;
        CheatClient.swingPosX = 0.0f;
        CheatClient.swingPosY = -0.10f;
        CheatClient.swingPosZ = 0.0f;
        CheatClient.swingRotX = -10.0f;
        CheatClient.swingRotY = 75.0f;
        CheatClient.swingRotZ = -25.0f;
        ConfigManager.save();
    }

    private void resetHudPositions() {
        CheatClient.watermarkX = 10; CheatClient.watermarkY = 10;
        CheatClient.targetHudX = 10; CheatClient.targetHudY = 60;
        CheatClient.arrayListX = 10; CheatClient.arrayListY = 120;
        CheatClient.keybindsX = 10; CheatClient.keybindsY = 200;
        CheatClient.positionX = 10; CheatClient.positionY = 260;
        CheatClient.armorX = 10; CheatClient.armorY = 300;
        CheatClient.compassX = -1; CheatClient.compassY = 10;
        CheatClient.musicHudX = 10; CheatClient.musicHudY = 340;
        CheatClient.potionHudX = 10; CheatClient.potionHudY = 360;
        CheatClient.cooldownHudX = 10; CheatClient.cooldownHudY = 420;
        ConfigManager.save();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int bx = 8, by = this.height - 22, bw = 54, bh = 16;
        if (inRect(mouseX, mouseY, bx, by, bw, bh)) {
            isRussian = mouseX < bx + bw / 2;
            return true;
        }
        if (waitingForBind != -1) return true;

        if (hudEditorOpen) {
            int barW = Math.min(520, this.width - 16);
            int barX = (this.width - barW) / 2;
            int barY = 6;
            int closeX = barX + barW - 60;
            if (inRect(mouseX, mouseY, closeX, barY + 4, 54, 16)) { hudEditorOpen = false; return true; }

            int tbx = barX + 86;
            if (inRect(mouseX, mouseY, tbx, barY + 4, 74, 16)) { CheatClient.menuLightTheme = !CheatClient.menuLightTheme; ConfigManager.save(); return true; }
            tbx += 80;
            if (inRect(mouseX, mouseY, tbx, barY + 4, 64, 16)) { CheatClient.menuBlurEnabled = !CheatClient.menuBlurEnabled; ConfigManager.save(); return true; }
            tbx += 70;
            if (inRect(mouseX, mouseY, tbx, barY + 4, 18, 16)) { CheatClient.menuGlowIntensity = Math.max(0f, CheatClient.menuGlowIntensity - 0.1f); ConfigManager.save(); return true; }
            tbx += 52;
            if (inRect(mouseX, mouseY, tbx, barY + 4, 18, 16)) { CheatClient.menuGlowIntensity = Math.min(1.5f, CheatClient.menuGlowIntensity + 0.1f); ConfigManager.save(); return true; }
            tbx += 24;
            if (inRect(mouseX, mouseY, tbx, barY + 4, 56, 16)) { resetHudPositions(); return true; }

            CheatClient.tryStartChatDrag(mouseX, mouseY, button);
            return true;
        }

        int searchW = 150, searchH = 16;
        int searchX = (this.width - searchW) / 2 - 28;
        int searchY = this.height - 24;

        int musicBtnX = searchX + searchW + 6;
        if (inRect(mouseX, mouseY, musicBtnX, searchY, 48, 16)) {
            musicOpen = !musicOpen;
            if (musicOpen) {
                openSettings = null;
                if (MusicManager.getResults().isEmpty() && !MusicManager.isLoading()) MusicManager.loadDabbackwood();
            }
            musicSearchFocused = false;
            searchFocused = false;
            return true;
        }

        int circlesStartX = musicBtnX + 48 + 8;
        int circleY = searchY + 8;
        for (int i = 0; i < COLOR_PRESETS.length; i++) {
            int cx = circlesStartX + i * 13;
            if (inRect(mouseX, mouseY, cx - 6, circleY - 6, 12, 12)) {
                CheatClient.menuAccentColor = COLOR_PRESETS[i];
                ConfigManager.save();
                return true;
            }
        }

        if (musicOpen) {
            int w = 320, h = 210;
            int ox = (this.width - w) / 2, oy = (this.height - h) / 2;
            if (inRect(mouseX, mouseY, ox + w - 52, oy + 6, 44, 14)) {
                musicOpen = false;
                musicSearchFocused = false;
                return true;
            }
            int sX = ox + 8, sY = oy + 30, sW = w - 62;
            if (inRect(mouseX, mouseY, sX, sY, sW, 16)) {
                musicSearchFocused = true;
                searchFocused = false;
                return true;
            }
            musicSearchFocused = false;
            if (inRect(mouseX, mouseY, sX + sW + 4, sY, 46, 16)) {
                MusicManager.searchMusic(musicQuery);
                return true;
            }
            int listY = oy + 52;
            List<MusicManager.Track> list = MusicManager.getResults();
            int max = Math.min(list.size(), 6);
            for (int i = 0; i < max; i++) {
                if (inRect(mouseX, mouseY, ox + 6, listY, w - 12, 14)) {
                    MusicManager.playTrack(i);
                    return true;
                }
                listY += 15;
            }
            int ctrlY = oy + h - 44, ctrlX = ox + 8;
            if (inRect(mouseX, mouseY, ctrlX, ctrlY, 54, 15)) { MusicManager.togglePause(); return true; }
            ctrlX += 58;
            if (inRect(mouseX, mouseY, ctrlX, ctrlY, 44, 15)) { MusicManager.stop(); return true; }
            ctrlX += 48;
            if (inRect(mouseX, mouseY, ctrlX, ctrlY, 20, 15)) { MusicManager.prevTrack(); return true; }
            ctrlX += 24;
            if (inRect(mouseX, mouseY, ctrlX, ctrlY, 20, 15)) { MusicManager.nextTrack(); return true; }
            ctrlX += 24;
            if (inRect(mouseX, mouseY, ctrlX, ctrlY, 18, 15)) { MusicManager.setVolume(MusicManager.getVolume() - 0.1f); return true; }
            ctrlX += 22;
            if (inRect(mouseX, mouseY, ctrlX, ctrlY, 18, 15)) { MusicManager.setVolume(MusicManager.getVolume() + 0.1f); return true; }
            return true;
        }

        if (inRect(mouseX, mouseY, searchX, searchY, searchW, searchH)) {
            searchFocused = true;
            return true;
        } else searchFocused = false;

        int previewW = 86, previewGap = 4, colGap = 4, maxMenuW = 540;
        int avail = this.width - 8;
        int menuW = Math.min(maxMenuW, avail - previewW - previewGap);
        if (menuW < 240) menuW = Math.max(200, avail - previewW - previewGap);
        int totalBlockW = previewW + previewGap + menuW;
        int blockStartX = Math.max(4, (this.width - totalBlockW) / 2);
        int menuStartX = blockStartX + previewW + previewGap;
        int colW = (menuW - colGap * 4) / 5;
        int bottomSpace = 40;
        int colH = Math.min(286, Math.max(120, this.height - bottomSpace - 18));
        int topY = Math.max(18, (this.height - colH - bottomSpace) / 2 + 8);

        int gearW = 64, gearH = 15;
        int gearX = menuStartX + menuW - gearW;
        int gearY = Math.max(3, topY - 16);
        if (inRect(mouseX, mouseY, gearX, gearY, gearW, gearH)) {
            hudEditorOpen = true;
            openSettings = null;
            musicOpen = false;
            searchFocused = false;
            return true;
        }

        if (openSettings != null) {
            int w = 220, h = settingsOverlayHeight();
            int ox = (this.width - w) / 2, oy = (this.height - h) / 2;
            if (inRect(mouseX, mouseY, ox + w - 58, oy + 5, 52, 14)) {
                openSettings = null;
                swingPosOpen = false;
                return true;
            }
            int rowY = oy + 30;
            if ("KillAura".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.killAuraRange = Math.max(2.0f, CheatClient.killAuraRange - 0.1f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.killAuraRange = Math.min(3.2f, CheatClient.killAuraRange + 0.1f); ConfigManager.save(); return true; }
                if (clickMinus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.killAuraCps = Math.max(2, CheatClient.killAuraCps - 1); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.killAuraCps = Math.min(8, CheatClient.killAuraCps + 1); ConfigManager.save(); return true; }
                if (inRect(mouseX, mouseY, ox + 12, rowY + 52, 190, 18)) { CheatClient.teamCheckEnabled = !CheatClient.teamCheckEnabled; ConfigManager.save(); return true; }
                if (inRect(mouseX, mouseY, ox + 12, rowY + 78, 190, 18)) { waitingForBind = 0; openSettings = null; return true; }
            } else if ("Scaffold".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) { CheatClient.scaffoldMode = (CheatClient.scaffoldMode + 1) % 3; ConfigManager.save(); return true; }
                if (inRect(mouseX, mouseY, ox + 12, rowY + 26, 190, 18)) { waitingForBind = 1; openSettings = null; return true; }
            } else if ("FreeCam".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) { waitingForBind = 2; openSettings = null; return true; }
            } else if ("Freelook".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) { waitingForBind = 3; openSettings = null; return true; }
            } else if ("SwingAnim".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) {
                    int animMode = Math.min(Math.max(CheatClient.swingAnimMode, 0), 5);
                    CheatClient.swingAnimMode = (animMode + 1) % 6;
                    ConfigManager.save();
                    return true;
                }
                if (inRect(mouseX, mouseY, ox + 12, rowY + 26, 190, 18)) { swingPosOpen = !swingPosOpen; return true; }
                if (swingPosOpen) {
                    if (inRect(mouseX, mouseY, ox + 12, rowY + 52, 190, 18)) { CheatClient.swingPosEnabled = !CheatClient.swingPosEnabled; ConfigManager.save(); return true; }
                    if (clickMinus(mouseX, mouseY, ox + 12, rowY + 78)) { CheatClient.swingPosX -= 0.02f; ConfigManager.save(); return true; }
                    if (clickPlus(mouseX, mouseY, ox + 12, rowY + 78)) { CheatClient.swingPosX += 0.02f; ConfigManager.save(); return true; }
                    if (clickMinus(mouseX, mouseY, ox + 12, rowY + 104)) { CheatClient.swingPosY -= 0.02f; ConfigManager.save(); return true; }
                    if (clickPlus(mouseX, mouseY, ox + 12, rowY + 104)) { CheatClient.swingPosY += 0.02f; ConfigManager.save(); return true; }
                    if (clickMinus(mouseX, mouseY, ox + 12, rowY + 130)) { CheatClient.swingPosZ -= 0.02f; ConfigManager.save(); return true; }
                    if (clickPlus(mouseX, mouseY, ox + 12, rowY + 130)) { CheatClient.swingPosZ += 0.02f; ConfigManager.save(); return true; }
                    if (clickMinus(mouseX, mouseY, ox + 12, rowY + 156)) { CheatClient.swingRotX -= 5f; ConfigManager.save(); return true; }
                    if (clickPlus(mouseX, mouseY, ox + 12, rowY + 156)) { CheatClient.swingRotX += 5f; ConfigManager.save(); return true; }
                    if (clickMinus(mouseX, mouseY, ox + 12, rowY + 182)) { CheatClient.swingRotY -= 5f; ConfigManager.save(); return true; }
                    if (clickPlus(mouseX, mouseY, ox + 12, rowY + 182)) { CheatClient.swingRotY += 5f; ConfigManager.save(); return true; }
                    if (clickMinus(mouseX, mouseY, ox + 12, rowY + 208)) { CheatClient.swingRotZ -= 5f; ConfigManager.save(); return true; }
                    if (clickPlus(mouseX, mouseY, ox + 12, rowY + 208)) { CheatClient.swingRotZ += 5f; ConfigManager.save(); return true; }
                    if (inRect(mouseX, mouseY, ox + 12, rowY + 234, 190, 18)) { applySidePreset(); return true; }
                }
            } else if ("CustomSky".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.skyAlpha = Math.max(0.05f, CheatClient.skyAlpha - 0.05f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.skyAlpha = Math.min(1.0f, CheatClient.skyAlpha + 0.05f); ConfigManager.save(); return true; }
            } else if ("HitParticles".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) { CheatClient.hitParticleType = (CheatClient.hitParticleType + 1) % 5; ConfigManager.save(); return true; }
                if (clickMinus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.hitParticleCount = Math.max(1, CheatClient.hitParticleCount - 1); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.hitParticleCount = Math.min(30, CheatClient.hitParticleCount + 1); ConfigManager.save(); return true; }
            } else if ("HandGlow".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) { CheatClient.handGlowColorIndex = (CheatClient.handGlowColorIndex + 1) % 6; ConfigManager.save(); return true; }
                if (clickMinus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.handGlowIntensity = Math.max(0.05f, CheatClient.handGlowIntensity - 0.05f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.handGlowIntensity = Math.min(1.0f, CheatClient.handGlowIntensity + 0.05f); ConfigManager.save(); return true; }
            } else if ("Tracers".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) { CheatClient.tracersColorIndex = (CheatClient.tracersColorIndex + 1) % 6; ConfigManager.save(); return true; }
                if (clickMinus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.tracersThickness = Math.max(0.5f, CheatClient.tracersThickness - 0.5f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.tracersThickness = Math.min(4.0f, CheatClient.tracersThickness + 0.5f); ConfigManager.save(); return true; }
                if (inRect(mouseX, mouseY, ox + 12, rowY + 52, 190, 18)) { CheatClient.tracersPlayersOnly = !CheatClient.tracersPlayersOnly; ConfigManager.save(); return true; }
            } else if ("AntiBan".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) { CheatClient.deviceProfile = (CheatClient.deviceProfile + 1) % 5; CheatClient.applyDeviceSpoof(); ConfigManager.save(); return true; }
                if (inRect(mouseX, mouseY, ox + 12, rowY + 26, 190, 18)) { CheatClient.spoofUserAgent = !CheatClient.spoofUserAgent; CheatClient.applyDeviceSpoof(); ConfigManager.save(); return true; }
                if (inRect(mouseX, mouseY, ox + 12, rowY + 52, 190, 18)) { CheatClient.fakeDeviceId = CheatClient.generateFakeDeviceId(); CheatClient.applyDeviceSpoof(); ConfigManager.save(); return true; }
            } else if ("ItemDelay".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.itemDelayMs = Math.max(50, CheatClient.itemDelayMs - 50); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.itemDelayMs = Math.min(2000, CheatClient.itemDelayMs + 50); ConfigManager.save(); return true; }
                if (inRect(mouseX, mouseY, ox + 12, rowY + 26, 190, 18)) { CheatClient.itemDelayThrowablesOnly = !CheatClient.itemDelayThrowablesOnly; ConfigManager.save(); return true; }
            } else if ("PotionHUD".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) { CheatClient.potionHudShowTimer = !CheatClient.potionHudShowTimer; ConfigManager.save(); return true; }
            } else if ("CooldownHUD".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) { CheatClient.cooldownHudShowName = !CheatClient.cooldownHudShowName; ConfigManager.save(); return true; }
            } else if ("GigaHat".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.gigaHatSize = Math.max(0.2f, CheatClient.gigaHatSize - 0.05f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.gigaHatSize = Math.min(1.0f, CheatClient.gigaHatSize + 0.05f); ConfigManager.save(); return true; }
                if (clickMinus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.gigaHatSpeed = Math.max(0.2f, CheatClient.gigaHatSpeed - 0.1f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.gigaHatSpeed = Math.min(3.0f, CheatClient.gigaHatSpeed + 0.1f); ConfigManager.save(); return true; }
            } else if ("JumpCircle".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.jumpCircleTime = Math.max(10, CheatClient.jumpCircleTime - 5); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.jumpCircleTime = Math.min(80, CheatClient.jumpCircleTime + 5); ConfigManager.save(); return true; }
                if (clickMinus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.jumpCircleRadius = Math.max(0.5f, CheatClient.jumpCircleRadius - 0.1f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.jumpCircleRadius = Math.min(3.0f, CheatClient.jumpCircleRadius + 0.1f); ConfigManager.save(); return true; }
            } else if ("ESP".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) { CheatClient.espMode = (CheatClient.espMode + 1) % 2; ConfigManager.save(); return true; }
            } else if ("TargetESP".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) { CheatClient.targetEspMode = (CheatClient.targetEspMode + 1) % 3; ConfigManager.save(); return true; }
            } else if ("ChestESP".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.chestEspRange = Math.max(8.0f, CheatClient.chestEspRange - 4.0f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.chestEspRange = Math.min(64.0f, CheatClient.chestEspRange + 4.0f); ConfigManager.save(); return true; }
            } else if ("X-Ray".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.xrayRange = Math.max(8.0f, CheatClient.xrayRange - 4.0f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.xrayRange = Math.min(64.0f, CheatClient.xrayRange + 4.0f); ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 12, rowY + 28)) { CheatClient.showDiamond = !CheatClient.showDiamond; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 80, rowY + 28)) { CheatClient.showGold = !CheatClient.showGold; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 148, rowY + 28)) { CheatClient.showIron = !CheatClient.showIron; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 12, rowY + 46)) { CheatClient.showCoal = !CheatClient.showCoal; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 80, rowY + 46)) { CheatClient.showRedstone = !CheatClient.showRedstone; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 148, rowY + 46)) { CheatClient.showLapis = !CheatClient.showLapis; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 12, rowY + 64)) { CheatClient.showEmerald = !CheatClient.showEmerald; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 80, rowY + 64)) { CheatClient.showDebris = !CheatClient.showDebris; ConfigManager.save(); return true; }
            } else if ("WorldSnow".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.snowRange = Math.max(5.0f, CheatClient.snowRange - 1.0f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.snowRange = Math.min(50.0f, CheatClient.snowRange + 1.0f); ConfigManager.save(); return true; }
                if (clickMinus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.snowCount = Math.max(20, CheatClient.snowCount - 10); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.snowCount = Math.min(500, CheatClient.snowCount + 10); ConfigManager.save(); return true; }
                if (clickMinus(mouseX, mouseY, ox + 12, rowY + 52)) { CheatClient.snowSize = Math.max(0.5f, CheatClient.snowSize - 0.5f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY + 52)) { CheatClient.snowSize = Math.min(5.0f, CheatClient.snowSize + 0.5f); ConfigManager.save(); return true; }
            } else if ("WorldParticles".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) { CheatClient.worldParticleType = (CheatClient.worldParticleType + 1) % 4; ConfigManager.save(); return true; }
            } else if ("HitSound".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) { CheatClient.hitSoundType = (CheatClient.hitSoundType + 1) % 4; ConfigManager.save(); return true; }
            }
            return true;
        }

        String q = searchQuery.isEmpty() ? null : searchQuery.toLowerCase();

        for (int c = 0; c < 5; c++) {
            int x = menuStartX + c * (colW + colGap);
            int y = topY;
            if (!inRect(mouseX, mouseY, x, y, colW, colH)) continue;

            List<ModuleItem> visible = new ArrayList<>();
            for (ModuleItem m : MODULES) {
                if (!m.category.equals(CAT_IDS[c])) continue;
                if (q != null && !m.searchKey.contains(q)) continue;
                visible.add(m);
            }

            int listAreaH = colH - 22;
            int count = Math.max(1, visible.size());
            int rowH = Math.max(9, Math.min(13, listAreaH / count));
            int scroll = scrollOffsets.getOrDefault(CAT_IDS[c], 0);

            int listY = y + 22 - scroll;
            for (ModuleItem m : visible) {
                if (inRect(mouseX, mouseY, x + 2, listY, colW - 4, rowH)) {
                    int rightZoneX = x + (int) (colW * 0.72);
                    if (mouseX >= rightZoneX && m.hasSettings) {
                        openSettings = m.id;
                        swingPosOpen = false;
                        return true;
                    } else {
                        if ("SaveConfig".equals(m.id)) {
                            ConfigManager.save();
                            CheatClient.sendNotification(isRussian ? "Конфиг сохранен!" : "Config saved!");
                        } else if ("ResetConfig".equals(m.id)) {
                            resetDefaults();
                            CheatClient.sendNotification(isRussian ? "Конфиг сброшен!" : "Config reset!");
                        } else {
                            toggleModule(m.id);
                        }
                        return true;
                    }
                }
                listY += rowH;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!hudEditorOpen) {
            int previewW = 86, previewGap = 4, colGap = 4, maxMenuW = 540;
            int avail = this.width - 8;
            int menuW = Math.min(maxMenuW, avail - previewW - previewGap);
            if (menuW < 240) menuW = Math.max(200, avail - previewW - previewGap);
            int totalBlockW = previewW + previewGap + menuW;
            int blockStartX = Math.max(4, (this.width - totalBlockW) / 2);
            int menuStartX = blockStartX + previewW + previewGap;
            int colW = (menuW - colGap * 4) / 5;
            int bottomSpace = 40;
            int colH = Math.min(286, Math.max(120, this.height - bottomSpace - 18));
            int topY = Math.max(18, (this.height - colH - bottomSpace) / 2 + 8);

            String q = searchQuery.isEmpty() ? null : searchQuery.toLowerCase();
            for (int c = 0; c < 5; c++) {
                int x = menuStartX + c * (colW + colGap);
                if (!inRect(mouseX, mouseY, x, topY, colW, colH)) continue;
                int cnt = 0;
                for (ModuleItem m : MODULES) {
                    if (!m.category.equals(CAT_IDS[c])) continue;
                    if (q != null && !m.searchKey.contains(q)) continue;
                    cnt++;
                }
                int listAreaH = colH - 22;
                int rowH = Math.max(9, Math.min(13, listAreaH / Math.max(1, cnt)));
                int maxScroll = Math.max(0, cnt * rowH - listAreaH);
                if (maxScroll > 0) {
                    int cur = scrollOffsets.getOrDefault(CAT_IDS[c], 0);
                    cur = (int) (cur - verticalAmount * rowH * 2);
                    cur = Math.max(0, Math.min(maxScroll, cur));
                    scrollOffsets.put(CAT_IDS[c], cur);
                    return true;
                }
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private void toggleModule(String name) {
        switch (name) {
            case "KillAura" -> CheatClient.killAuraEnabled = !CheatClient.killAuraEnabled;
            case "AutoTotem" -> CheatClient.autoTotemEnabled = !CheatClient.autoTotemEnabled;
            case "NoFriendDamage" -> CheatClient.noFriendDamageEnabled = !CheatClient.noFriendDamageEnabled;
            case "TeamCheck" -> CheatClient.teamCheckEnabled = !CheatClient.teamCheckEnabled;
            case "Scaffold" -> CheatClient.scaffoldEnabled = !CheatClient.scaffoldEnabled;
            case "AutoSprint" -> CheatClient.autosprintEnabled = !CheatClient.autosprintEnabled;
            case "FreeCam" -> CheatClient.freeCamEnabled = !CheatClient.freeCamEnabled;
            case "ESP" -> CheatClient.espEnabled = !CheatClient.espEnabled;
            case "TargetESP" -> CheatClient.targetEspEnabled = !CheatClient.targetEspEnabled;
            case "PlayerOutline" -> CheatClient.playerOutlineEnabled = !CheatClient.playerOutlineEnabled;
            case "ChestESP" -> CheatClient.chestEspEnabled = !CheatClient.chestEspEnabled;
            case "X-Ray" -> CheatClient.xrayEnabled = !CheatClient.xrayEnabled;
            case "GigaHat" -> CheatClient.gigaHatEnabled = !CheatClient.gigaHatEnabled;
            case "JumpCircle" -> CheatClient.jumpCircleEnabled = !CheatClient.jumpCircleEnabled;
            case "BlockOverlay" -> CheatClient.blockOverlayEnabled = !CheatClient.blockOverlayEnabled;
            case "Weather" -> CheatClient.weatherEnabled = !CheatClient.weatherEnabled;
            case "Fog" -> CheatClient.fogEnabled = !CheatClient.fogEnabled;
            case "NoFire" -> CheatClient.noFireEnabled = !CheatClient.noFireEnabled;
            case "WorldParticles" -> CheatClient.worldParticlesEnabled = !CheatClient.worldParticlesEnabled;
            case "WorldSnow" -> CheatClient.worldSnowEnabled = !CheatClient.worldSnowEnabled;
            case "ViewModel" -> CheatClient.viewModelEnabled = !CheatClient.viewModelEnabled;
            case "SwingAnim" -> CheatClient.swingAnimEnabled = !CheatClient.swingAnimEnabled;
            case "CustomSky" -> CheatClient.customSkyEnabled = !CheatClient.customSkyEnabled;
            case "HitParticles" -> CheatClient.hitParticlesEnabled = !CheatClient.hitParticlesEnabled;
            case "HandGlow" -> CheatClient.handGlowEnabled = !CheatClient.handGlowEnabled;
            case "Tracers" -> CheatClient.tracersEnabled = !CheatClient.tracersEnabled;
            case "AntiBan" -> {
                CheatClient.deviceSpoofEnabled = !CheatClient.deviceSpoofEnabled;
                CheatClient.applyDeviceSpoof();
            }
            case "ItemDelay" -> CheatClient.itemDelayEnabled = !CheatClient.itemDelayEnabled;
            case "PotionHUD" -> CheatClient.potionHudEnabled = !CheatClient.potionHudEnabled;
            case "CooldownHUD" -> CheatClient.cooldownHudEnabled = !CheatClient.cooldownHudEnabled;
            case "Watermark" -> CheatClient.watermarkEnabled = !CheatClient.watermarkEnabled;
            case "ArrayList" -> CheatClient.arrayListEnabled = !CheatClient.arrayListEnabled;
            case "KeybindsHUD" -> CheatClient.keybindsHudEnabled = !CheatClient.keybindsHudEnabled;
            case "PositionHUD" -> CheatClient.positionHudEnabled = !CheatClient.positionHudEnabled;
            case "Compass" -> CheatClient.compassEnabled = !CheatClient.compassEnabled;
            case "ArmorHUD" -> CheatClient.armorHudEnabled = !CheatClient.armorHudEnabled;
            case "TargetHUD" -> CheatClient.targetHudEnabled = !CheatClient.targetHudEnabled;
            case "MusicHUD" -> CheatClient.musicHudEnabled = !CheatClient.musicHudEnabled;
            case "Freelook" -> CheatClient.freelookEnabled = !CheatClient.freelookEnabled;
            case "HitSound" -> CheatClient.hitSoundEnabled = !CheatClient.hitSoundEnabled;
        }
        ConfigManager.save();
    }

    private void resetDefaults() {
        CheatClient.snowRange = 25f;
        CheatClient.snowCount = 150;
        CheatClient.snowSize = 2f;
        CheatClient.killAuraRange = 2.8f;
        CheatClient.killAuraCps = 5;
        CheatClient.autoTotemHealth = 10f;
        CheatClient.chestEspRange = 32f;
        CheatClient.xrayRange = 80f;
        CheatClient.swingAnimMode = 0;
        CheatClient.swingAnimIntensity = 1f;
        CheatClient.swingHandRotX = 0f;
        CheatClient.swingHandRotY = 0f;
        CheatClient.swingHandRotZ = 0f;
        CheatClient.swingPosEnabled = false;
        CheatClient.swingPosX = 0;
        CheatClient.swingPosY = 0;
        CheatClient.swingPosZ = 0;
        CheatClient.swingRotX = 0;
        CheatClient.swingRotY = 0;
        CheatClient.swingRotZ = 0;
        CheatClient.skyAlpha = 0.35f;
        CheatClient.hitParticleCount = 5;
        CheatClient.handGlowEnabled = false;
        CheatClient.handGlowColorIndex = 0;
        CheatClient.handGlowIntensity = 0.55f;
        CheatClient.tracersEnabled = false;
        CheatClient.tracersColorIndex = 0;
        CheatClient.tracersThickness = 1.5f;
        CheatClient.tracersPlayersOnly = true;
        CheatClient.deviceSpoofEnabled = false;
        CheatClient.deviceProfile = 0;
        CheatClient.spoofUserAgent = true;
        CheatClient.fakeDeviceId = "";
        CheatClient.itemDelayEnabled = false;
        CheatClient.itemDelayMs = 450;
        CheatClient.itemDelayThrowablesOnly = true;
        CheatClient.potionHudEnabled = true;
        CheatClient.potionHudShowTimer = true;
        CheatClient.cooldownHudEnabled = true;
        CheatClient.cooldownHudShowName = true;
        CheatClient.gigaHatSize = 0.45f;
        CheatClient.gigaHatSpeed = 1.0f;
        CheatClient.jumpCircleTime = 20;
        CheatClient.jumpCircleRadius = 1.5f;
        CheatClient.menuAccentColor = 0xFF8B5CF6;
        CheatClient.menuGlowIntensity = 0.75f;
        CheatClient.menuBlurEnabled = false;
        CheatClient.menuLightTheme = false;
        ConfigManager.save();
    }

    private boolean clickMinus(double mx, double my, int x, int y) { return inRect(mx, my, x + 110, y, 20, 18); }
    private boolean clickPlus(double mx, double my, int x, int y) { return inRect(mx, my, x + 136, y, 20, 18); }
    private boolean clickOre(double mx, double my, int x, int y) { return inRect(mx, my, x, y, 64, 15); }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (hudEditorOpen) {
            CheatClient.updateChatDrag(mouseX, mouseY);
            return true;
        }
        if (isDraggingWatermark) { CheatClient.watermarkX = (int) (mouseX - dragOffsetX); CheatClient.watermarkY = (int) (mouseY - dragOffsetY); return true; }
        if (isDraggingTargetHud) { CheatClient.targetHudX = (int) (mouseX - dragOffsetX); CheatClient.targetHudY = (int) (mouseY - dragOffsetY); return true; }
        if (isDraggingArrayList) { CheatClient.arrayListX = (int) (mouseX - dragOffsetX); CheatClient.arrayListY = (int) (mouseY - dragOffsetY); return true; }
        if (isDraggingKeybinds) { CheatClient.keybindsX = (int) (mouseX - dragOffsetX); CheatClient.keybindsY = (int) (mouseY - dragOffsetY); return true; }
        if (isDraggingPosition) { CheatClient.positionX = (int) (mouseX - dragOffsetX); CheatClient.positionY = (int) (mouseY - dragOffsetY); return true; }
        if (isDraggingArmor) { CheatClient.armorX = (int) (mouseX - dragOffsetX); CheatClient.armorY = (int) (mouseY - dragOffsetY); return true; }
        if (isDraggingViewModel) {
            CheatClient.viewModelDragX = (int) (mouseX - dragOffsetX);
            CheatClient.viewModelDragY = (int) (mouseY - dragOffsetY);
            CheatClient.viewModelX = (CheatClient.viewModelDragX - (this.width / 2.0f)) / 100.0f;
            CheatClient.viewModelY = (CheatClient.viewModelDragY - (this.height / 2.0f)) / 100.0f;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (hudEditorOpen) {
            CheatClient.stopChatDrag();
            return true;
        }
        if (button == 0) {
            isDraggingWatermark = isDraggingTargetHud = isDraggingArrayList = false;
            isDraggingKeybinds = isDraggingPosition = isDraggingArmor = isDraggingViewModel = false;
            ConfigManager.save();
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (musicSearchFocused && musicQuery.length() < 30 && chr >= 32 && chr != 127) {
            musicQuery += chr;
            return true;
        }
        if (searchFocused && searchQuery.length() < 20 && chr >= 32 && chr != 127) {
            searchQuery += chr;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForBind != -1) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
                if (waitingForBind == 0) CheatClient.bindKillAura = GLFW.GLFW_KEY_UNKNOWN;
                else if (waitingForBind == 1) CheatClient.bindScaffold = GLFW.GLFW_KEY_UNKNOWN;
                else if (waitingForBind == 2) CheatClient.bindFreeCam = GLFW.GLFW_KEY_UNKNOWN;
                else if (waitingForBind == 3) CheatClient.bindFreelook = GLFW.GLFW_KEY_UNKNOWN;
                waitingForBind = -1;
                ConfigManager.save();
                return true;
            }
            if (keyCode <= 0) return true;
            if (waitingForBind == 0) CheatClient.bindKillAura = keyCode;
            else if (waitingForBind == 1) CheatClient.bindScaffold = keyCode;
            else if (waitingForBind == 2) CheatClient.bindFreeCam = keyCode;
            else if (waitingForBind == 3) CheatClient.bindFreelook = keyCode;
            waitingForBind = -1;
            ConfigManager.save();
            return true;
        }
        if (musicSearchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !musicQuery.isEmpty()) {
                musicQuery = musicQuery.substring(0, musicQuery.length() - 1);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                MusicManager.searchMusic(musicQuery);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                musicSearchFocused = false;
                return true;
            }
        }
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                if (!searchQuery.isEmpty()) searchQuery = "";
                else searchFocused = false;
                return true;
            }
        }
        if (keyCode == GLFW.GLFW_KEY_R && openSettings == null && !searchFocused && !musicSearchFocused) {
            if (hudEditorOpen) {
                hudEditorOpen = false;
                return true;
            }
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
