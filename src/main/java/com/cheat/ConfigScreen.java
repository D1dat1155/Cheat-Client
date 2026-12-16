package com.cheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ConfigScreen extends Screen {

    public int currentTab = 1; // оставлено для совместимости с CheatClient

    private String searchQuery = "";
    private boolean searchFocused = false;

    // Открытые настройки модуля (-1 = нет)
    private String openSettings = null;

    // Драг HUD
    private boolean isDraggingWatermark = false;
    private boolean isDraggingTargetHud = false;
    private boolean isDraggingArrayList = false;
    private boolean isDraggingKeybinds = false;
    private boolean isDraggingPosition = false;
    private boolean isDraggingArmor = false;
    private boolean isDraggingViewModel = false;
    private double dragOffsetX = 0, dragOffsetY = 0;

    private int waitingForBind = -1;

    // Цвета в стиле скрина
    private static final int COL_BG = 0xD0121118;
    private static final int COL_BORDER = 0xFF2B2838;
    private static final int COL_HEADER_BG = 0xE01A1824;
    private static final int COL_LINE = 0xFF2E2B3D;
    private static final int TEXT_MAIN = 0xFFE6E4F0;
    private static final int TEXT_DIM = 0xFF8A869C;
    private static final int ACCENT = 0xFF9B30FF;
    private static final int ACCENT_SOFT = 0xFFC45CFF;

    public ConfigScreen() {
        super(Text.literal("D1dat Client | ClickGUI"));
    }

    private boolean inRect(double mx, double my, int rx, int ry, int rw, int rh) {
        return mx >= rx && mx <= rx + rw && my >= ry && my <= ry + rh;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xA0080710);
    }

    private static class ModuleItem {
        final String name;
        final String category; // combat, movement, visuals, player, misc
        final boolean enabled;
        final boolean hasSettings;

        ModuleItem(String name, String category, boolean enabled, boolean hasSettings) {
            this.name = name;
            this.category = category;
            this.enabled = enabled;
            this.hasSettings = hasSettings;
        }
    }

    private List<ModuleItem> getModules() {
        List<ModuleItem> list = new ArrayList<>();

        // Combat
        list.add(new ModuleItem("KillAura", "Combat", CheatClient.killAuraEnabled, true));
        list.add(new ModuleItem("AutoTotem", "Combat", CheatClient.autoTotemEnabled, true));
        list.add(new ModuleItem("TriggerBot", "Combat", false, false));
        list.add(new ModuleItem("NoFriendDamage", "Combat", true, false));

        // Movement
        list.add(new ModuleItem("Scaffold", "Movement", CheatClient.scaffoldEnabled, true));
        list.add(new ModuleItem("AutoSprint", "Movement", CheatClient.autosprintEnabled, false));
        list.add(new ModuleItem("NoSlow", "Movement", false, false));
        list.add(new ModuleItem("NoJumpDelay", "Movement", false, false));
        list.add(new ModuleItem("NoPush", "Movement", false, false));

        // Visuals
        list.add(new ModuleItem("ESP", "Visuals", CheatClient.espEnabled, true));
        list.add(new ModuleItem("TargetESP", "Visuals", CheatClient.targetEspEnabled, true));
        list.add(new ModuleItem("PlayerOutline", "Visuals", CheatClient.playerOutlineEnabled, false));
        list.add(new ModuleItem("ChestESP", "Visuals", CheatClient.chestEspEnabled, true));
        list.add(new ModuleItem("X-Ray", "Visuals", CheatClient.xrayEnabled, true));
        list.add(new ModuleItem("GigaHat", "Visuals", CheatClient.gigaHatEnabled, false));
        list.add(new ModuleItem("JumpCircle", "Visuals", CheatClient.jumpCircleEnabled, false));
        list.add(new ModuleItem("BlockOverlay", "Visuals", CheatClient.blockOverlayEnabled, false));
        list.add(new ModuleItem("Weather", "Visuals", CheatClient.weatherEnabled, false));
        list.add(new ModuleItem("Fog", "Visuals", CheatClient.fogEnabled, false));
        list.add(new ModuleItem("NoFire", "Visuals", CheatClient.noFireEnabled, false));
        list.add(new ModuleItem("WorldParticles", "Visuals", CheatClient.worldParticlesEnabled, true));
        list.add(new ModuleItem("WorldSnow", "Visuals", CheatClient.worldSnowEnabled, true));
        list.add(new ModuleItem("ViewModel", "Visuals", CheatClient.viewModelEnabled, false));

        // Player / HUD
        list.add(new ModuleItem("Watermark", "Player", CheatClient.watermarkEnabled, false));
        list.add(new ModuleItem("ArrayList", "Player", CheatClient.arrayListEnabled, false));
        list.add(new ModuleItem("KeybindsHUD", "Player", CheatClient.keybindsHudEnabled, false));
        list.add(new ModuleItem("PositionHUD", "Player", CheatClient.positionHudEnabled, false));
        list.add(new ModuleItem("Compass", "Player", CheatClient.compassEnabled, false));
        list.add(new ModuleItem("ArmorHUD", "Player", CheatClient.armorHudEnabled, false));
        list.add(new ModuleItem("TargetHUD", "Player", CheatClient.targetHudEnabled, false));

        // Miscellaneous
        list.add(new ModuleItem("HitSound", "Miscellaneous", CheatClient.hitSoundEnabled, true));
        list.add(new ModuleItem("SaveConfig", "Miscellaneous", false, false));
        list.add(new ModuleItem("ResetConfig", "Miscellaneous", false, false));

        return list;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        // Снежинки на фоне меню
        Snowfall.render(context, this.width, this.height);

        String[] cols = {"Combat", "Movement", "Visuals", "Player", "Miscellaneous"};
        String[] keys = {"Combat", "Movement", "Visuals", "Player", "Miscellaneous"};

        int margin = 8;
        int gap = 5;
        int bottomBar = 34;
        int colW = Math.max(88, (this.width - margin * 2 - gap * 4) / 5);
        int totalW = colW * 5 + gap * 4;
        int startX = (this.width - totalW) / 2;
        int topY = 26;
        int colH = this.height - topY - bottomBar - 8;

        List<ModuleItem> modules = getModules();

        // Верхняя мини-плашка как в скрине (FPS/коорд)
        context.drawTextWithShadow(this.textRenderer,
                "D1dat Client  |  " + MinecraftClientFps() + " FPS",
                8, 8, 0xFFB9B4D0);

        for (int c = 0; c < 5; c++) {
            int x = startX + c * (colW + gap);
            int y = topY;

            // Панель
            context.fill(x, y, x + colW, y + colH, COL_BG);
            context.drawBorder(x, y, colW, colH, COL_BORDER);

            // Шапка
            context.fill(x + 1, y + 1, x + colW - 1, y + 24, COL_HEADER_BG);
            context.fill(x + 1, y + 24, x + colW - 1, y + 25, COL_LINE);
            context.drawCenteredTextWithShadow(this.textRenderer, cols[c], x + colW / 2, y + 8, TEXT_MAIN);

            // Модули
            int listY = y + 30;
            for (ModuleItem m : modules) {
                if (!m.category.equals(keys[c])) continue;
                if (!searchQuery.isEmpty() && !m.name.toLowerCase().contains(searchQuery.toLowerCase())) continue;

                int rowH = 16;
                boolean hover = inRect(mouseX, mouseY, x + 2, listY - 2, colW - 4, rowH);

                if (hover) {
                    context.fill(x + 2, listY - 2, x + colW - 2, listY - 2 + rowH, 0x33FFFFFF);
                }

                int nameColor = m.enabled ? ACCENT_SOFT : TEXT_MAIN;
                context.drawTextWithShadow(this.textRenderer, m.name, x + 6, listY, nameColor);

                // Индикатор справа как на скрине
                String mark = m.enabled ? "+" : "-";
                int markColor = m.enabled ? ACCENT : TEXT_DIM;
                context.drawTextWithShadow(this.textRenderer, mark, x + colW - 12, listY, markColor);

                listY += rowH;
            }
        }

        // Нижняя панель: Search + подсказка
        int searchW = Math.min(180, this.width / 2);
        int searchX = (this.width - searchW) / 2;
        int searchY = this.height - 28;

        context.fill(searchX, searchY, searchX + searchW, searchY + 18, 0xE015141F);
        context.drawBorder(searchX, searchY, searchW, 18, searchFocused ? ACCENT : COL_BORDER);
        String shown = searchQuery.isEmpty() ? "Search" : searchQuery;
        context.drawTextWithShadow(this.textRenderer, shown, searchX + 6, searchY + 5,
                searchQuery.isEmpty() ? TEXT_DIM : TEXT_MAIN);

        context.drawCenteredTextWithShadow(this.textRenderer,
                "Right click = settings | Middle click = toggle | CTRL + Alt = Reset",
                this.width / 2, this.height - 8, TEXT_DIM);

        // Подменю настроек
        if (openSettings != null) {
            renderSettingsOverlay(context, mouseX, mouseY);
        }

        // Бинд ожидание
        if (waitingForBind != -1) {
            context.fill(0, 0, this.width, this.height, 0xAA000000);
            context.drawCenteredTextWithShadow(this.textRenderer, "Press key...", this.width / 2, this.height / 2 - 10, 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer, "ESC - clear", this.width / 2, this.height / 2 + 10, 0xAAAAAA);
        }
    }

    private int MinecraftClientFps() {
        return net.minecraft.client.MinecraftClient.getInstance().getCurrentFps();
    }

    private void renderSettingsOverlay(DrawContext context, int mouseX, int mouseY) {
        int w = 280;
        int h = 220;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        context.fill(x, y, x + w, y + h, 0xF0121118);
        context.drawBorder(x, y, w, h, ACCENT);
        context.drawCenteredTextWithShadow(this.textRenderer, openSettings + " Settings", x + w / 2, y + 8, TEXT_MAIN);
        context.fill(x + 1, y + 24, x + w - 1, y + 25, COL_LINE);

        int rowY = y + 34;

        if ("KillAura".equals(openSettings)) {
            drawSetting(context, "Range", String.format("%.1f", CheatClient.killAuraRange), x + 12, rowY, mouseX, mouseY);
            drawSetting(context, "CPS", String.valueOf(CheatClient.killAuraCps), x + 12, rowY + 26, mouseX, mouseY);
            drawModeButton(context, "Bind: ", bindName(CheatClient.bindKillAura), x + 12, rowY + 52, mouseX, mouseY);
        } else if ("AutoTotem".equals(openSettings)) {
            drawSetting(context, "Health", String.format("%.1f", CheatClient.autoTotemHealth), x + 12, rowY, mouseX, mouseY);
            drawModeButton(context, "Bind: ", bindName(CheatClient.bindAutoTotem), x + 12, rowY + 26, mouseX, mouseY);
        } else if ("Scaffold".equals(openSettings)) {
            drawModeButton(context, "Mode: ", scaffoldModeName(CheatClient.scaffoldMode), x + 12, rowY, mouseX, mouseY);
            drawModeButton(context, "Bind: ", bindName(CheatClient.bindScaffold), x + 12, rowY + 26, mouseX, mouseY);
        } else if ("ESP".equals(openSettings)) {
            drawModeButton(context, "Mode: ", CheatClient.espMode == 0 ? "3D Box" : "Skeleton", x + 12, rowY, mouseX, mouseY);
        } else if ("TargetESP".equals(openSettings)) {
            String[] modes = {"Spirits", "Spiral", "Marker"};
            int m = Math.max(0, Math.min(CheatClient.targetEspMode, 2));
            drawModeButton(context, "Visual: ", modes[m], x + 12, rowY, mouseX, mouseY);
        } else if ("ChestESP".equals(openSettings)) {
            drawSetting(context, "Range", (int) CheatClient.chestEspRange + "", x + 12, rowY, mouseX, mouseY);
        } else if ("X-Ray".equals(openSettings)) {
            drawSetting(context, "Range", (int) CheatClient.xrayRange + "", x + 12, rowY, mouseX, mouseY);
            drawOreToggle(context, "Diamond", CheatClient.showDiamond, x + 12, rowY + 30, mouseX, mouseY);
            drawOreToggle(context, "Gold", CheatClient.showGold, x + 92, rowY + 30, mouseX, mouseY);
            drawOreToggle(context, "Iron", CheatClient.showIron, x + 172, rowY + 30, mouseX, mouseY);
            drawOreToggle(context, "Coal", CheatClient.showCoal, x + 12, rowY + 50, mouseX, mouseY);
            drawOreToggle(context, "Redstone", CheatClient.showRedstone, x + 92, rowY + 50, mouseX, mouseY);
            drawOreToggle(context, "Lapis", CheatClient.showLapis, x + 172, rowY + 50, mouseX, mouseY);
            drawOreToggle(context, "Emerald", CheatClient.showEmerald, x + 12, rowY + 70, mouseX, mouseY);
            drawOreToggle(context, "Debris", CheatClient.showDebris, x + 92, rowY + 70, mouseX, mouseY);
        } else if ("WorldSnow".equals(openSettings)) {
            drawSetting(context, "Range", (int) CheatClient.snowRange + "", x + 12, rowY, mouseX, mouseY);
            drawSetting(context, "Count", String.valueOf(CheatClient.snowCount), x + 12, rowY + 26, mouseX, mouseY);
            drawSetting(context, "Size", String.format("%.1f", CheatClient.snowSize), x + 12, rowY + 52, mouseX, mouseY);
        } else if ("WorldParticles".equals(openSettings)) {
            String[] modes = {"Firefly", "Snow", "Heart", "Star"};
            int m = Math.max(0, Math.min(CheatClient.worldParticleType, 3));
            drawModeButton(context, "Type: ", modes[m], x + 12, rowY, mouseX, mouseY);
        } else if ("HitSound".equals(openSettings)) {
            String[] modes = {"Cat", "Explode", "Bell", "Purr"};
            int m = Math.max(0, Math.min(CheatClient.hitSoundType, 3));
            drawModeButton(context, "Sound: ", modes[m], x + 12, rowY, mouseX, mouseY);
        } else {
            context.drawTextWithShadow(this.textRenderer, "No settings for this module.", x + 12, rowY, TEXT_DIM);
        }

        // Close button
        int closeX = x + w - 58;
        int closeY = y + 6;
        boolean hoverClose = inRect(mouseX, mouseY, closeX, closeY, 50, 14);
        context.fill(closeX, closeY, closeX + 50, closeY + 14, hoverClose ? ACCENT : 0xFF2A2738);
        context.drawCenteredTextWithShadow(this.textRenderer, "Close", closeX + 25, closeY + 3, 0xFFFFFF);
    }

    private String bindName(int key) {
        if (key <= 0 || key == GLFW.GLFW_KEY_UNKNOWN) return "None";
        return InputUtil.fromKeyCode(key, 0).getLocalizedText().getString();
    }

    private String scaffoldModeName(int mode) {
        return switch (mode) {
            case 0 -> "Normal";
            case 1 -> "Tower";
            case 2 -> "Forward";
            default -> "Normal";
        };
    }

    private void drawSetting(DrawContext context, String name, String value, int x, int y, int mouseX, int mouseY) {
        context.drawTextWithShadow(this.textRenderer, name + ": " + value, x, y + 5, TEXT_MAIN);
        boolean hMinus = inRect(mouseX, mouseY, x + 110, y, 20, 20);
        boolean hPlus = inRect(mouseX, mouseY, x + 140, y, 20, 20);
        context.fill(x + 110, y, x + 130, y + 20, hMinus ? ACCENT : 0xFF2A2738);
        context.drawCenteredTextWithShadow(this.textRenderer, "-", x + 120, y + 6, 0xFFFFFF);
        context.fill(x + 140, y, x + 160, y + 20, hPlus ? ACCENT : 0xFF2A2738);
        context.drawCenteredTextWithShadow(this.textRenderer, "+", x + 150, y + 6, 0xFFFFFF);
    }

    private void drawModeButton(DrawContext context, String prefix, String value, int x, int y, int mouseX, int mouseY) {
        boolean hover = inRect(mouseX, mouseY, x, y, 220, 20);
        context.fill(x, y, x + 220, y + 20, hover ? ACCENT : 0xFF2A2738);
        context.drawTextWithShadow(this.textRenderer, prefix + value, x + 6, y + 6, 0xFFFFFF);
    }

    private void drawOreToggle(DrawContext context, String name, boolean state, int x, int y, int mouseX, int mouseY) {
        boolean hover = inRect(mouseX, mouseY, x, y, 74, 16);
        context.fill(x, y, x + 74, y + 16, hover ? 0xFF333044 : 0xFF1C1A26);
        if (state) context.drawBorder(x, y, 74, 16, 0xFF00FF66);
        context.drawTextWithShadow(this.textRenderer, name, x + 4, y + 4, state ? 0xFFFFFF : TEXT_DIM);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (waitingForBind != -1) return true;

        // Поиск
        int searchW = Math.min(180, this.width / 2);
        int searchX = (this.width - searchW) / 2;
        int searchY = this.height - 28;
        if (inRect(mouseX, mouseY, searchX, searchY, searchW, 18)) {
            searchFocused = true;
            return true;
        } else {
            searchFocused = false;
        }

        // Если открыто окно настроек
        if (openSettings != null) {
            int w = 280, h = 220;
            int ox = (this.width - w) / 2;
            int oy = (this.height - h) / 2;

            if (inRect(mouseX, mouseY, ox + w - 58, oy + 6, 50, 14)) {
                openSettings = null;
                return true;
            }

            int rowY = oy + 34;
            if ("KillAura".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.killAuraRange = Math.max(2.0f, CheatClient.killAuraRange - 0.1f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.killAuraRange = Math.min(3.5f, CheatClient.killAuraRange + 0.1f); ConfigManager.save(); return true; }
                if (clickMinus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.killAuraCps = Math.max(2, CheatClient.killAuraCps - 1); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.killAuraCps = Math.min(16, CheatClient.killAuraCps + 1); ConfigManager.save(); return true; }
                if (inRect(mouseX, mouseY, ox + 12, rowY + 52, 220, 20)) { waitingForBind = 0; openSettings = null; return true; }
            } else if ("AutoTotem".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.autoTotemHealth = Math.max(2.0f, CheatClient.autoTotemHealth - 1.0f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.autoTotemHealth = Math.min(20.0f, CheatClient.autoTotemHealth + 1.0f); ConfigManager.save(); return true; }
                if (inRect(mouseX, mouseY, ox + 12, rowY + 26, 220, 20)) { waitingForBind = 2; openSettings = null; return true; }
            } else if ("Scaffold".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 220, 20)) { CheatClient.scaffoldMode = (CheatClient.scaffoldMode + 1) % 3; ConfigManager.save(); return true; }
                if (inRect(mouseX, mouseY, ox + 12, rowY + 26, 220, 20)) { waitingForBind = 1; openSettings = null; return true; }
            } else if ("ESP".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 220, 20)) { CheatClient.espMode = (CheatClient.espMode + 1) % 2; ConfigManager.save(); return true; }
            } else if ("TargetESP".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 220, 20)) { CheatClient.targetEspMode = (CheatClient.targetEspMode + 1) % 3; ConfigManager.save(); return true; }
            } else if ("ChestESP".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.chestEspRange = Math.max(8.0f, CheatClient.chestEspRange - 4.0f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.chestEspRange = Math.min(64.0f, CheatClient.chestEspRange + 4.0f); ConfigManager.save(); return true; }
            } else if ("X-Ray".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.xrayRange = Math.max(8.0f, CheatClient.xrayRange - 4.0f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.xrayRange = Math.min(64.0f, CheatClient.xrayRange + 4.0f); ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 12, rowY + 30)) { CheatClient.showDiamond = !CheatClient.showDiamond; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 92, rowY + 30)) { CheatClient.showGold = !CheatClient.showGold; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 172, rowY + 30)) { CheatClient.showIron = !CheatClient.showIron; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 12, rowY + 50)) { CheatClient.showCoal = !CheatClient.showCoal; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 92, rowY + 50)) { CheatClient.showRedstone = !CheatClient.showRedstone; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 172, rowY + 50)) { CheatClient.showLapis = !CheatClient.showLapis; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 12, rowY + 70)) { CheatClient.showEmerald = !CheatClient.showEmerald; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, ox + 92, rowY + 70)) { CheatClient.showDebris = !CheatClient.showDebris; ConfigManager.save(); return true; }
            } else if ("WorldSnow".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.snowRange = Math.max(5.0f, CheatClient.snowRange - 1.0f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.snowRange = Math.min(50.0f, CheatClient.snowRange + 1.0f); ConfigManager.save(); return true; }
                if (clickMinus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.snowCount = Math.max(20, CheatClient.snowCount - 10); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.snowCount = Math.min(500, CheatClient.snowCount + 10); ConfigManager.save(); return true; }
                if (clickMinus(mouseX, mouseY, ox + 12, rowY + 52)) { CheatClient.snowSize = Math.max(0.5f, CheatClient.snowSize - 0.5f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY + 52)) { CheatClient.snowSize = Math.min(5.0f, CheatClient.snowSize + 0.5f); ConfigManager.save(); return true; }
            } else if ("WorldParticles".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 220, 20)) { CheatClient.worldParticleType = (CheatClient.worldParticleType + 1) % 4; ConfigManager.save(); return true; }
            } else if ("HitSound".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 220, 20)) { CheatClient.hitSoundType = (CheatClient.hitSoundType + 1) % 4; ConfigManager.save(); return true; }
            }
            return true;
        }

        // Колонки
        String[] cols = {"Combat", "Movement", "Visuals", "Player", "Miscellaneous"};
        int margin = 8, gap = 5, bottomBar = 34;
        int colW = Math.max(88, (this.width - margin * 2 - gap * 4) / 5);
        int totalW = colW * 5 + gap * 4;
        int startX = (this.width - totalW) / 2;
        int topY = 26;
        int colH = this.height - topY - bottomBar - 8;

        List<ModuleItem> modules = getModules();

        for (int c = 0; c < 5; c++) {
            int x = startX + c * (colW + gap);
            int y = topY;
            if (!inRect(mouseX, mouseY, x, y, colW, colH)) continue;

            int listY = y + 30;
            for (ModuleItem m : modules) {
                if (!m.category.equals(cols[c])) continue;
                if (!searchQuery.isEmpty() && !m.name.toLowerCase().contains(searchQuery.toLowerCase())) continue;

                int rowH = 16;
                if (inRect(mouseX, mouseY, x + 2, listY - 2, colW - 4, rowH)) {
                    if (button == 0) {
                        if ("SaveConfig".equals(m.name)) {
                            ConfigManager.save();
                            CheatClient.sendNotification("Config saved!");
                        } else if ("ResetConfig".equals(m.name)) {
                            resetDefaults();
                            CheatClient.sendNotification("Config reset!");
                        } else {
                            toggleModule(m.name);
                        }
                    } else if (button == 1) {
                        if (m.hasSettings) openSettings = m.name;
                    }
                    return true;
                }
                listY += rowH;
            }
        }

        // Драг HUD (вкладка Player)
        if (inRect(mouseX, mouseY, startX, topY, totalW, colH)) {
            // включаем перетаскивание HUD элементов
            if (CheatClient.watermarkEnabled && inRect(mouseX, mouseY, CheatClient.watermarkX, CheatClient.watermarkY, 100, 14)) {
                isDraggingWatermark = true; dragOffsetX = mouseX - CheatClient.watermarkX; dragOffsetY = mouseY - CheatClient.watermarkY; return true;
            }
            if (CheatClient.targetHudEnabled && inRect(mouseX, mouseY, CheatClient.targetHudX, CheatClient.targetHudY, 120, 40)) {
                isDraggingTargetHud = true; dragOffsetX = mouseX - CheatClient.targetHudX; dragOffsetY = mouseY - CheatClient.targetHudY; return true;
            }
            if (CheatClient.arrayListEnabled && inRect(mouseX, mouseY, CheatClient.arrayListX, CheatClient.arrayListY - 12, 60, 27)) {
                isDraggingArrayList = true; dragOffsetX = mouseX - CheatClient.arrayListX; dragOffsetY = mouseY - CheatClient.arrayListY; return true;
            }
            if (CheatClient.keybindsHudEnabled && inRect(mouseX, mouseY, CheatClient.keybindsX, CheatClient.keybindsY - 12, 80, 27)) {
                isDraggingKeybinds = true; dragOffsetX = mouseX - CheatClient.keybindsX; dragOffsetY = mouseY - CheatClient.keybindsY; return true;
            }
            if (CheatClient.positionHudEnabled && inRect(mouseX, mouseY, CheatClient.positionX, CheatClient.positionY - 2, 70, 24)) {
                isDraggingPosition = true; dragOffsetX = mouseX - CheatClient.positionX; dragOffsetY = mouseY - CheatClient.positionY; return true;
            }
            if (CheatClient.armorHudEnabled && inRect(mouseX, mouseY, CheatClient.armorX, CheatClient.armorY - 2, 90, 22)) {
                isDraggingArmor = true; dragOffsetX = mouseX - CheatClient.armorX; dragOffsetY = mouseY - CheatClient.armorY; return true;
            }
            if (CheatClient.viewModelEnabled && inRect(mouseX, mouseY, CheatClient.viewModelDragX, CheatClient.viewModelDragY, 60, 20)) {
                isDraggingViewModel = true; dragOffsetX = mouseX - CheatClient.viewModelDragX; dragOffsetY = mouseY - CheatClient.viewModelDragY; return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void toggleModule(String name) {
        switch (name) {
            case "KillAura" -> CheatClient.killAuraEnabled = !CheatClient.killAuraEnabled;
            case "AutoTotem" -> CheatClient.autoTotemEnabled = !CheatClient.autoTotemEnabled;
            case "Scaffold" -> CheatClient.scaffoldEnabled = !CheatClient.scaffoldEnabled;
            case "AutoSprint" -> CheatClient.autosprintEnabled = !CheatClient.autosprintEnabled;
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
            case "Watermark" -> CheatClient.watermarkEnabled = !CheatClient.watermarkEnabled;
            case "ArrayList" -> CheatClient.arrayListEnabled = !CheatClient.arrayListEnabled;
            case "KeybindsHUD" -> CheatClient.keybindsHudEnabled = !CheatClient.keybindsHudEnabled;
            case "PositionHUD" -> CheatClient.positionHudEnabled = !CheatClient.positionHudEnabled;
            case "Compass" -> CheatClient.compassEnabled = !CheatClient.compassEnabled;
            case "ArmorHUD" -> CheatClient.armorHudEnabled = !CheatClient.armorHudEnabled;
            case "TargetHUD" -> CheatClient.targetHudEnabled = !CheatClient.targetHudEnabled;
            case "HitSound" -> CheatClient.hitSoundEnabled = !CheatClient.hitSoundEnabled;
        }
        ConfigManager.save();
    }

    private void resetDefaults() {
        CheatClient.snowRange = 25f;
        CheatClient.snowCount = 150;
        CheatClient.snowSize = 2f;
        CheatClient.killAuraRange = 3.0f;
        CheatClient.killAuraCps = 10;
        CheatClient.autoTotemHealth = 10f;
        CheatClient.chestEspRange = 32f;
        CheatClient.xrayRange = 80f;
        ConfigManager.save();
    }

    private boolean clickMinus(double mx, double my, int x, int y) {
        return inRect(mx, my, x + 110, y, 20, 20);
    }
    private boolean clickPlus(double mx, double my, int x, int y) {
        return inRect(mx, my, x + 140, y, 20, 20);
    }
    private boolean clickOre(double mx, double my, int x, int y) {
        return inRect(mx, my, x, y, 74, 16);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (isDraggingWatermark) { CheatClient.watermarkX = (int)(mouseX - dragOffsetX); CheatClient.watermarkY = (int)(mouseY - dragOffsetY); return true; }
        if (isDraggingTargetHud) { CheatClient.targetHudX = (int)(mouseX - dragOffsetX); CheatClient.targetHudY = (int)(mouseY - dragOffsetY); return true; }
        if (isDraggingArrayList) { CheatClient.arrayListX = (int)(mouseX - dragOffsetX); CheatClient.arrayListY = (int)(mouseY - dragOffsetY); return true; }
        if (isDraggingKeybinds) { CheatClient.keybindsX = (int)(mouseX - dragOffsetX); CheatClient.keybindsY = (int)(mouseY - dragOffsetY); return true; }
        if (isDraggingPosition) { CheatClient.positionX = (int)(mouseX - dragOffsetX); CheatClient.positionY = (int)(mouseY - dragOffsetY); return true; }
        if (isDraggingArmor) { CheatClient.armorX = (int)(mouseX - dragOffsetX); CheatClient.armorY = (int)(mouseY - dragOffsetY); return true; }
        if (isDraggingViewModel) {
            CheatClient.viewModelDragX = (int)(mouseX - dragOffsetX);
            CheatClient.viewModelDragY = (int)(mouseY - dragOffsetY);
            CheatClient.viewModelX = (CheatClient.viewModelDragX - (this.width / 2.0f)) / 100.0f;
            CheatClient.viewModelY = (CheatClient.viewModelDragY - (this.height / 2.0f)) / 100.0f;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            isDraggingWatermark = false;
            isDraggingTargetHud = false;
            isDraggingArrayList = false;
            isDraggingKeybinds = false;
            isDraggingPosition = false;
            isDraggingArmor = false;
            isDraggingViewModel = false;
            ConfigManager.save();
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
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
                else if (waitingForBind == 2) CheatClient.bindAutoTotem = GLFW.GLFW_KEY_UNKNOWN;
                waitingForBind = -1;
                ConfigManager.save();
                return true;
            }
            if (waitingForBind == 0) CheatClient.bindKillAura = keyCode;
            else if (waitingForBind == 1) CheatClient.bindScaffold = keyCode;
            else if (waitingForBind == 2) CheatClient.bindAutoTotem = keyCode;
            waitingForBind = -1;
            ConfigManager.save();
            return true;
        }

        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                if (!searchQuery.isEmpty()) {
                    searchQuery = "";
                } else {
                    searchFocused = false;
                }
                return true;
            }
        }

        if (keyCode == GLFW.GLFW_KEY_R && openSettings == null && !searchFocused) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
                                   }
