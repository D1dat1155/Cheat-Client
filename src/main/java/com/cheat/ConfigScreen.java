package com.cheat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ConfigScreen extends Screen {

    public int currentTab = 1;
    public static boolean isRussian = true;

    private String searchQuery = "";
    private boolean searchFocused = false;
    private String openSettings = null;

    // --- MUSIC UI ---
    private boolean musicOpen = false;
    private String musicQuery = "";
    private boolean musicSearchFocused = false;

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

    private static final int COL_BG = 0xF2100F17;
    private static final int COL_BORDER = 0xFF2B2838;
    private static final int COL_HEADER_BG = 0xFF1A1824;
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

    private String L(String en, String ru) {
        return isRussian ? ru : en;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xA0080710);
    }

    private static class ModuleItem {
        final String id, enName, ruName, category;
        final boolean enabled, hasSettings;

        ModuleItem(String id, String enName, String ruName, String category, boolean enabled, boolean hasSettings) {
            this.id = id;
            this.enName = enName;
            this.ruName = ruName;
            this.category = category;
            this.enabled = enabled;
            this.hasSettings = hasSettings;
        }

        String displayName(boolean russian) {
            return russian ? ruName : enName;
        }
    }

    private List<ModuleItem> getModules() {
        List<ModuleItem> list = new ArrayList<>();
        list.add(new ModuleItem("KillAura", "KillAura", "КиллАура", "Combat", CheatClient.killAuraEnabled, true));
        list.add(new ModuleItem("AutoTotem", "AutoTotem", "Авто-Тотем", "Combat", CheatClient.autoTotemEnabled, true));
        list.add(new ModuleItem("TriggerBot", "TriggerBot", "ТриггерБот", "Combat", false, false));
        list.add(new ModuleItem("NoFriendDamage", "NoFriendDmg", "Без друзей", "Combat", true, false));

        list.add(new ModuleItem("Scaffold", "Scaffold", "Скаффолд", "Movement", CheatClient.scaffoldEnabled, true));
        list.add(new ModuleItem("AutoSprint", "AutoSprint", "Авто-Бег", "Movement", CheatClient.autosprintEnabled, false));
        list.add(new ModuleItem("NoSlow", "NoSlow", "Без замедл.", "Movement", false, false));
        list.add(new ModuleItem("NoJumpDelay", "NoJumpDelay", "Без задерж.", "Movement", false, false));
        list.add(new ModuleItem("NoPush", "NoPush", "Без толчка", "Movement", false, false));

        list.add(new ModuleItem("ESP", "ESP", "ESP", "Visuals", CheatClient.espEnabled, true));
        list.add(new ModuleItem("TargetESP", "TargetESP", "ESP цели", "Visuals", CheatClient.targetEspEnabled, true));
        list.add(new ModuleItem("PlayerOutline", "Outline", "Обводка", "Visuals", CheatClient.playerOutlineEnabled, false));
        list.add(new ModuleItem("ChestESP", "ChestESP", "ESP сундук.", "Visuals", CheatClient.chestEspEnabled, true));
        list.add(new ModuleItem("X-Ray", "X-Ray", "X-Ray", "Visuals", CheatClient.xrayEnabled, true));
        list.add(new ModuleItem("GigaHat", "GigaHat", "Гига-Шляпа", "Visuals", CheatClient.gigaHatEnabled, false));
        list.add(new ModuleItem("JumpCircle", "JumpCircle", "Круг прыжка", "Visuals", CheatClient.jumpCircleEnabled, false));
        list.add(new ModuleItem("BlockOverlay", "BlockOverlay", "Обводка бл.", "Visuals", CheatClient.blockOverlayEnabled, false));
        list.add(new ModuleItem("Weather", "Weather", "Погода", "Visuals", CheatClient.weatherEnabled, false));
        list.add(new ModuleItem("Fog", "Fog", "Туман", "Visuals", CheatClient.fogEnabled, false));
        list.add(new ModuleItem("NoFire", "NoFire", "Убрать огонь", "Visuals", CheatClient.noFireEnabled, false));
        list.add(new ModuleItem("WorldParticles", "Particles", "Частицы", "Visuals", CheatClient.worldParticlesEnabled, true));
        list.add(new ModuleItem("WorldSnow", "WorldSnow", "Снег", "Visuals", CheatClient.worldSnowEnabled, true));
        list.add(new ModuleItem("ViewModel", "ViewModel", "Руки (VM)", "Visuals", CheatClient.viewModelEnabled, false));

        list.add(new ModuleItem("Watermark", "Watermark", "Ватермарка", "Player", CheatClient.watermarkEnabled, false));
        list.add(new ModuleItem("ArrayList", "ArrayList", "Список", "Player", CheatClient.arrayListEnabled, false));
        list.add(new ModuleItem("KeybindsHUD", "Keybinds", "Клавиши", "Player", CheatClient.keybindsHudEnabled, false));
        list.add(new ModuleItem("PositionHUD", "Position", "Координ.", "Player", CheatClient.positionHudEnabled, false));
        list.add(new ModuleItem("Compass", "Compass", "Компас", "Player", CheatClient.compassEnabled, false));
        list.add(new ModuleItem("ArmorHUD", "ArmorHUD", "Броня", "Player", CheatClient.armorHudEnabled, false));
        list.add(new ModuleItem("TargetHUD", "TargetHUD", "Цель HUD", "Player", CheatClient.targetHudEnabled, false));

        list.add(new ModuleItem("HitSound", "HitSound", "Звук удара", "Miscellaneous", CheatClient.hitSoundEnabled, true));
        list.add(new ModuleItem("SaveConfig", "SaveConfig", "Сохранить", "Miscellaneous", false, false));
        list.add(new ModuleItem("ResetConfig", "ResetConfig", "Сброс", "Miscellaneous", false, false));
        return list;
    }

    private void drawRoundedRect(DrawContext context, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.min(r, Math.min(w / 2, h / 2));
        for (int i = 0; i < h; i++) {
            int inset = 0;
            if (i < r) {
                int dy = r - i;
                inset = r - (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            } else if (i >= h - r) {
                int dy = i - (h - r - 1);
                inset = r - (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            }
            context.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
        }
    }

    private void drawRoundedPanel(DrawContext context, int x, int y, int w, int h, int r, int bg, int border) {
        drawRoundedRect(context, x, y, w, h, r, border);
        drawRoundedRect(context, x + 1, y + 1, w - 2, h - 2, Math.max(1, r - 1), bg);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        Snowfall.render(context, this.width, this.height);

        String[] catIds = {"Combat", "Movement", "Visuals", "Player", "Miscellaneous"};
        String[] catEn = {"Combat", "Movement", "Visuals", "Player", "Miscellaneous"};
        String[] catRu = {"Бой", "Движение", "Визуал", "Игрок", "Разное"};

        int gap = 4;
        int totalW = Math.min(this.width - 110, 520);
        if (totalW < 300) totalW = Math.max(240, this.width - 24);
        int colW = (totalW - gap * 4) / 5;

        int maxColH = 224;
        int bottomSpace = 42;
        int colH = Math.min(maxColH, this.height - bottomSpace - 20);
        if (colH < 120) colH = Math.max(100, this.height - 30);

        int startX = (this.width - totalW) / 2;
        int topY = Math.max(14, (this.height - colH - bottomSpace) / 2 + 4);

        context.drawTextWithShadow(this.textRenderer,
                "D1dat Client  |  " + MinecraftClient.getInstance().getCurrentFps() + " FPS",
                startX, Math.max(4, topY - 12), 0xFFB9B4D0);

        List<ModuleItem> modules = getModules();
        int listAreaH = colH - 24;
        int rowH = 14;
        if (listAreaH / 14 < 14) rowH = Math.max(9, listAreaH / 14);

        for (int c = 0; c < 5; c++) {
            int x = startX + c * (colW + gap);
            int y = topY;

            drawRoundedPanel(context, x, y, colW, colH, 8, COL_BG, COL_BORDER);
            drawRoundedRect(context, x + 1, y + 1, colW - 2, 20, 7, COL_HEADER_BG);
            context.fill(x + 4, y + 20, x + colW - 4, y + 21, COL_LINE);

            String header = isRussian ? catRu[c] : catEn[c];
            context.drawCenteredTextWithShadow(this.textRenderer, header, x + colW / 2, y + 7, TEXT_MAIN);

            int listY = y + 25;
            for (ModuleItem m : modules) {
                if (!m.category.equals(catIds[c])) continue;
                String disp = m.displayName(isRussian);
                if (!searchQuery.isEmpty()) {
                    String q = searchQuery.toLowerCase();
                    if (!disp.toLowerCase().contains(q)
                            && !m.enName.toLowerCase().contains(q)
                            && !m.ruName.toLowerCase().contains(q)
                            && !m.id.toLowerCase().contains(q)) continue;
                }

                boolean hover = inRect(mouseX, mouseY, x + 2, listY, colW - 4, rowH);
                if (hover) drawRoundedRect(context, x + 2, listY, colW - 4, rowH, 3, 0x33FFFFFF);

                int nameColor = m.enabled ? ACCENT_SOFT : TEXT_MAIN;
                context.drawTextWithShadow(this.textRenderer, disp, x + 5, listY + (rowH - 8) / 2, nameColor);

                String mark = m.enabled ? "+" : "-";
                int markColor = m.enabled ? ACCENT : TEXT_DIM;
                context.drawTextWithShadow(this.textRenderer, mark, x + colW - 10, listY + (rowH - 8) / 2, markColor);
                listY += rowH;
            }
        }

        // Поиск модулей + кнопка Music рядом
        int searchW = 150;
        int searchH = 16;
        int searchX = (this.width - searchW) / 2 - 28;
        int searchY = this.height - 24;

        drawRoundedPanel(context, searchX, searchY, searchW, searchH, 5, 0xEE15141F, searchFocused ? ACCENT : COL_BORDER);
        String shown = searchQuery.isEmpty() ? L("Search", "Поиск") : searchQuery;
        context.drawTextWithShadow(this.textRenderer, shown, searchX + 6, searchY + 4,
                searchQuery.isEmpty() ? TEXT_DIM : TEXT_MAIN);

        int musicBtnX = searchX + searchW + 6;
        int musicBtnY = searchY;
        int musicBtnW = 48;
        int musicBtnH = 16;
        boolean musicHover = inRect(mouseX, mouseY, musicBtnX, musicBtnY, musicBtnW, musicBtnH);
        drawRoundedPanel(context, musicBtnX, musicBtnY, musicBtnW, musicBtnH, 5,
                0xEE15141F, musicOpen || musicHover ? ACCENT : COL_BORDER);
        context.drawCenteredTextWithShadow(this.textRenderer, "♫ Music", musicBtnX + musicBtnW / 2, musicBtnY + 4,
                musicOpen || musicHover ? ACCENT_SOFT : TEXT_MAIN);

        String hint = L("RMB = settings | LMB = toggle | R = close",
                "ПКМ = настройки | ЛКМ = вкл/выкл | R = закрыть");
        context.drawCenteredTextWithShadow(this.textRenderer, hint, this.width / 2, this.height - 8, TEXT_DIM);

        drawLangButton(context, mouseX, mouseY);

        if (musicOpen) {
            renderMusicWindow(context, mouseX, mouseY);
        } else if (openSettings != null) {
            renderSettingsOverlay(context, mouseX, mouseY);
        }

        if (waitingForBind != -1) {
            context.fill(0, 0, this.width, this.height, 0xAA000000);
            context.drawCenteredTextWithShadow(this.textRenderer, L("Press key...", "Нажми клавишу..."), this.width / 2, this.height / 2 - 10, 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer, L("ESC - clear", "ESC - очистить"), this.width / 2, this.height / 2 + 10, 0xAAAAAA);
        }
    }

    // ================= MUSIC WINDOW (без лирики) =================
    private void renderMusicWindow(DrawContext context, int mouseX, int mouseY) {
        int w = 260;
        int h = 175;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        drawRoundedPanel(context, x, y, w, h, 10, 0xF5121118, ACCENT);

        context.drawTextWithShadow(this.textRenderer, "♫ Music Player", x + 10, y + 7, TEXT_MAIN);
        context.fill(x + 8, y + 20, x + w - 8, y + 21, COL_LINE);

        // Close
        int closeW = 46;
        int closeX = x + w - closeW - 6;
        int closeY = y + 4;
        boolean hClose = inRect(mouseX, mouseY, closeX, closeY, closeW, 14);
        drawRoundedRect(context, closeX, closeY, closeW, 14, 4, hClose ? ACCENT : 0xFF2A2738);
        context.drawCenteredTextWithShadow(this.textRenderer, L("Close", "Закр."), closeX + closeW / 2, closeY + 3, 0xFFFFFF);

        // Поиск музыки
        int sX = x + 8, sY = y + 26, sW = w - 66, sH = 16;
        drawRoundedPanel(context, sX, sY, sW, sH, 4, 0xEE15141F, musicSearchFocused ? ACCENT : COL_BORDER);
        String ms = musicQuery.isEmpty() ? L("Search music...", "Поиск музыки...") : musicQuery;
        context.drawTextWithShadow(this.textRenderer, ms, sX + 5, sY + 4, musicQuery.isEmpty() ? TEXT_DIM : TEXT_MAIN);

        // Кнопка поиска
        int findX = sX + sW + 4, findY = sY, findW = 46, findH = 16;
        boolean hFind = inRect(mouseX, mouseY, findX, findY, findW, findH);
        drawRoundedRect(context, findX, findY, findW, findH, 4, hFind ? ACCENT : 0xFF2A2738);
        context.drawCenteredTextWithShadow(this.textRenderer, MusicManager.isLoading() ? "..." : L("Find", "Найти"), findX + findW / 2, findY + 4, 0xFFFFFF);

        // Быстрые жанры
        String[] tags = {"Phonk", "LoFi", "Synthwave", "Pop"};
        int tagX = x + 8;
        int tagY = y + 45;
        for (int i = 0; i < tags.length; i++) {
            int tw = 42;
            boolean ht = inRect(mouseX, mouseY, tagX, tagY, tw, 13);
            drawRoundedRect(context, tagX, tagY, tw, 13, 3, ht ? ACCENT : 0xFF232030);
            context.drawCenteredTextWithShadow(this.textRenderer, tags[i], tagX + tw / 2, tagY + 3, 0xFFFFFF);
            tagX += tw + 4;
        }

        // Список треков (до 5 строк)
        int listY = y + 62;
        List<MusicManager.Station> list = MusicManager.getResults();
        if (list.isEmpty()) {
            context.drawTextWithShadow(this.textRenderer, L("Press Find or pick genre", "Нажми Найти или жанр"), x + 10, listY + 4, TEXT_DIM);
        } else {
            int max = Math.min(list.size(), 5);
            for (int i = 0; i < max; i++) {
                MusicManager.Station st = list.get(i);
                boolean hover = inRect(mouseX, mouseY, x + 6, listY, w - 12, 14);
                if (hover) drawRoundedRect(context, x + 6, listY, w - 12, 14, 3, 0x33FFFFFF);
                String title = st.name;
                if (title.length() > 30) title = title.substring(0, 29) + "…";
                context.drawTextWithShadow(this.textRenderer, (i + 1) + ". " + title, x + 10, listY + 3, st.builtin ? ACCENT_SOFT : TEXT_MAIN);
                listY += 15;
            }
        }

        // Управление плеером
        int ctrlY = y + h - 42;
        context.fill(x + 8, ctrlY - 4, x + w - 8, ctrlY - 3, COL_LINE);

        int ctrlX = x + 8;
        // Play/Pause
        boolean hPlay = inRect(mouseX, mouseY, ctrlX, ctrlY, 58, 15);
        drawRoundedRect(context, ctrlX, ctrlY, 58, 15, 4, hPlay ? ACCENT : 0xFF2A2738);
        String playTxt = MusicManager.isPlaying() ? L("Pause", "Пауза") : L("Play", "Плей");
        context.drawCenteredTextWithShadow(this.textRenderer, playTxt, ctrlX + 29, ctrlY + 3, 0xFFFFFF);
        ctrlX += 62;

        // Stop
        boolean hStop = inRect(mouseX, mouseY, ctrlX, ctrlY, 46, 15);
        drawRoundedRect(context, ctrlX, ctrlY, 46, 15, 4, hStop ? ACCENT : 0xFF2A2738);
        context.drawCenteredTextWithShadow(this.textRenderer, "Stop", ctrlX + 23, ctrlY + 3, 0xFFFFFF);
        ctrlX += 50;

        // Vol - / +
        boolean hMinus = inRect(mouseX, mouseY, ctrlX, ctrlY, 18, 15);
        drawRoundedRect(context, ctrlX, ctrlY, 18, 15, 4, hMinus ? ACCENT : 0xFF2A2738);
        context.drawCenteredTextWithShadow(this.textRenderer, "-", ctrlX + 9, ctrlY + 3, 0xFFFFFF);
        ctrlX += 20;

        boolean hPlus = inRect(mouseX, mouseY, ctrlX, ctrlY, 18, 15);
        drawRoundedRect(context, ctrlX, ctrlY, 18, 15, 4, hPlus ? ACCENT : 0xFF2A2738);
        context.drawCenteredTextWithShadow(this.textRenderer, "+", ctrlX + 9, ctrlY + 3, 0xFFFFFF);

        // Громкость
        context.drawTextWithShadow(this.textRenderer, (int)(MusicManager.getVolume() * 100) + "%", ctrlX + 24, ctrlY + 3, TEXT_DIM);

        // Текущий трек (без лирики)
        String cur = L("Now: ", "Сейчас: ") + MusicManager.getCurrentName();
        if (cur.length() > 38) cur = cur.substring(0, 37) + "…";
        context.drawTextWithShadow(this.textRenderer, cur, x + 10, y + h - 14, ACCENT_SOFT);
    }

    private void drawLangButton(DrawContext context, int mouseX, int mouseY) {
        int bx = 8, by = this.height - 22, bw = 54, bh = 16;
        drawRoundedPanel(context, bx, by, bw, bh, 5, 0xEE15141F, COL_BORDER);
        boolean ruHover = inRect(mouseX, mouseY, bx, by, bw / 2, bh);
        boolean enHover = inRect(mouseX, mouseY, bx + bw / 2, by, bw / 2, bh);
        context.fill(bx + bw / 2, by + 2, bx + bw / 2 + 1, by + bh - 2, COL_LINE);

        int ruBg = isRussian ? ACCENT : (ruHover ? 0x44FFFFFF : 0);
        if (ruBg != 0) drawRoundedRect(context, bx + 1, by + 1, bw / 2 - 1, bh - 2, 4, ruBg);
        context.drawCenteredTextWithShadow(this.textRenderer, "RU", bx + bw / 4, by + 4,
                isRussian ? 0xFFFFFF : (ruHover ? TEXT_MAIN : TEXT_DIM));

        int enBg = !isRussian ? ACCENT : (enHover ? 0x44FFFFFF : 0);
        if (enBg != 0) drawRoundedRect(context, bx + bw / 2 + 1, by + 1, bw / 2 - 2, bh - 2, 4, enBg);
        context.drawCenteredTextWithShadow(this.textRenderer, "EN", bx + bw * 3 / 4, by + 4,
                !isRussian ? 0xFFFFFF : (enHover ? TEXT_MAIN : TEXT_DIM));
    }

    private void renderSettingsOverlay(DrawContext context, int mouseX, int mouseY) {
        int w = 220, h = 185;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        drawRoundedPanel(context, x, y, w, h, 10, 0xF5121118, ACCENT);
        String title = getModuleDisplayName(openSettings) + " - " + L("Settings", "Настройки");
        context.drawCenteredTextWithShadow(this.textRenderer, title, x + w / 2, y + 8, TEXT_MAIN);
        context.fill(x + 10, y + 22, x + w - 10, y + 23, COL_LINE);

        int rowY = y + 30;
        if ("KillAura".equals(openSettings)) {
            drawSetting(context, L("Range", "Дистанция"), String.format("%.1f", CheatClient.killAuraRange), x + 12, rowY, mouseX, mouseY);
            drawSetting(context, L("CPS", "КПС"), String.valueOf(CheatClient.killAuraCps), x + 12, rowY + 26, mouseX, mouseY);
            drawModeButton(context, L("Bind: ", "Клавиша: "), bindName(CheatClient.bindKillAura), x + 12, rowY + 52, mouseX, mouseY);
        } else if ("AutoTotem".equals(openSettings)) {
            drawSetting(context, L("Health", "Здоровье"), String.format("%.1f", CheatClient.autoTotemHealth), x + 12, rowY, mouseX, mouseY);
            drawModeButton(context, L("Bind: ", "Клавиша: "), bindName(CheatClient.bindAutoTotem), x + 12, rowY + 26, mouseX, mouseY);
        } else if ("Scaffold".equals(openSettings)) {
            drawModeButton(context, L("Mode: ", "Режим: "), scaffoldModeName(CheatClient.scaffoldMode), x + 12, rowY, mouseX, mouseY);
            drawModeButton(context, L("Bind: ", "Клавиша: "), bindName(CheatClient.bindScaffold), x + 12, rowY + 26, mouseX, mouseY);
        } else if ("ESP".equals(openSettings)) {
            String mode = CheatClient.espMode == 0 ? L("3D Box", "3D Бокс") : L("Skeleton", "Скелет");
            drawModeButton(context, L("Mode: ", "Режим: "), mode, x + 12, rowY, mouseX, mouseY);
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
            context.drawTextWithShadow(this.textRenderer, L("No settings.", "Нет настроек."), x + 12, rowY, TEXT_DIM);
        }

        int closeW = 52, closeX = x + w - closeW - 6, closeY = y + 5;
        boolean hoverClose = inRect(mouseX, mouseY, closeX, closeY, closeW, 14);
        drawRoundedRect(context, closeX, closeY, closeW, 14, 4, hoverClose ? ACCENT : 0xFF2A2738);
        context.drawCenteredTextWithShadow(this.textRenderer, L("Close", "Закрыть"), closeX + closeW / 2, closeY + 3, 0xFFFFFF);
    }

    private String getModuleDisplayName(String id) {
        for (ModuleItem m : getModules()) {
            if (m.id.equals(id)) return m.displayName(isRussian);
        }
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
        context.drawTextWithShadow(this.textRenderer, name + ": " + value, x, y + 5, TEXT_MAIN);
        boolean hMinus = inRect(mouseX, mouseY, x + 110, y, 20, 18);
        boolean hPlus = inRect(mouseX, mouseY, x + 136, y, 20, 18);
        drawRoundedRect(context, x + 110, y, 20, 18, 4, hMinus ? ACCENT : 0xFF2A2738);
        context.drawCenteredTextWithShadow(this.textRenderer, "-", x + 120, y + 5, 0xFFFFFF);
        drawRoundedRect(context, x + 136, y, 20, 18, 4, hPlus ? ACCENT : 0xFF2A2738);
        context.drawCenteredTextWithShadow(this.textRenderer, "+", x + 146, y + 5, 0xFFFFFF);
    }

    private void drawModeButton(DrawContext context, String prefix, String value, int x, int y, int mouseX, int mouseY) {
        boolean hover = inRect(mouseX, mouseY, x, y, 190, 18);
        drawRoundedRect(context, x, y, 190, 18, 4, hover ? ACCENT : 0xFF2A2738);
        context.drawTextWithShadow(this.textRenderer, prefix + value, x + 6, y + 5, 0xFFFFFF);
    }

    private void drawOreToggle(DrawContext context, String name, boolean state, int x, int y, int mouseX, int mouseY) {
        boolean hover = inRect(mouseX, mouseY, x, y, 64, 15);
        drawRoundedRect(context, x, y, 64, 15, 3, hover ? 0xFF333044 : 0xFF1C1A26);
        if (state) drawRoundedRect(context, x, y, 64, 15, 3, 0x3300FF66);
        context.drawTextWithShadow(this.textRenderer, name, x + 4, y + 4, state ? 0xFFFFFF : TEXT_DIM);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // RU/EN
        int bx = 8, by = this.height - 22, bw = 54, bh = 16;
        if (inRect(mouseX, mouseY, bx, by, bw, bh)) {
            isRussian = mouseX < bx + bw / 2;
            return true;
        }
        if (waitingForBind != -1) return true;

        int searchW = 150, searchH = 16;
        int searchX = (this.width - searchW) / 2 - 28;
        int searchY = this.height - 24;

        // Кнопка Music рядом с поиском
        int musicBtnX = searchX + searchW + 6;
        if (inRect(mouseX, mouseY, musicBtnX, searchY, 48, 16)) {
            musicOpen = !musicOpen;
            if (musicOpen) openSettings = null;
            musicSearchFocused = false;
            searchFocused = false;
            if (musicOpen && MusicManager.getResults().isEmpty()) {
                MusicManager.searchMusic("");
            }
            return true;
        }

        // Клики внутри окна Music
        if (musicOpen) {
            int w = 260, h = 175;
            int ox = (this.width - w) / 2;
            int oy = (this.height - h) / 2;

            if (inRect(mouseX, mouseY, ox + w - 52, oy + 4, 46, 14)) {
                musicOpen = false;
                musicSearchFocused = false;
                return true;
            }

            int sX = ox + 8, sY = oy + 26, sW = w - 66;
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

            // Теги жанров
            String[] tags = {"Phonk", "LoFi", "Synthwave", "Pop"};
            int tagX = ox + 8, tagY = oy + 45;
            for (String tag : tags) {
                if (inRect(mouseX, mouseY, tagX, tagY, 42, 13)) {
                    musicQuery = tag;
                    MusicManager.searchMusic(tag);
                    return true;
                }
                tagX += 46;
            }

            // Выбор трека из списка
            int listY = oy + 62;
            List<MusicManager.Station> list = MusicManager.getResults();
            int max = Math.min(list.size(), 5);
            for (int i = 0; i < max; i++) {
                if (inRect(mouseX, mouseY, ox + 6, listY, w - 12, 14)) {
                    MusicManager.playStation(i);
                    return true;
                }
                listY += 15;
            }

            // Управление
            int ctrlY = oy + h - 42;
            int ctrlX = ox + 8;
            if (inRect(mouseX, mouseY, ctrlX, ctrlY, 58, 15)) {
                MusicManager.togglePause();
                return true;
            }
            ctrlX += 62;
            if (inRect(mouseX, mouseY, ctrlX, ctrlY, 46, 15)) {
                MusicManager.stop();
                return true;
            }
            ctrlX += 50;
            if (inRect(mouseX, mouseY, ctrlX, ctrlY, 18, 15)) {
                MusicManager.setVolume(MusicManager.getVolume() - 0.1f);
                return true;
            }
            ctrlX += 20;
            if (inRect(mouseX, mouseY, ctrlX, ctrlY, 18, 15)) {
                MusicManager.setVolume(MusicManager.getVolume() + 0.1f);
                return true;
            }
            return true;
        }

        // Поиск модулей
        if (inRect(mouseX, mouseY, searchX, searchY, searchW, searchH)) {
            searchFocused = true;
            return true;
        } else {
            searchFocused = false;
        }

        if (openSettings != null) {
            int w = 220, h = 185;
            int ox = (this.width - w) / 2;
            int oy = (this.height - h) / 2;

            if (inRect(mouseX, mouseY, ox + w - 58, oy + 5, 52, 14)) {
                openSettings = null;
                return true;
            }

            int rowY = oy + 30;
            if ("KillAura".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.killAuraRange = Math.max(2.0f, CheatClient.killAuraRange - 0.1f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.killAuraRange = Math.min(3.5f, CheatClient.killAuraRange + 0.1f); ConfigManager.save(); return true; }
                if (clickMinus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.killAuraCps = Math.max(2, CheatClient.killAuraCps - 1); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY + 26)) { CheatClient.killAuraCps = Math.min(16, CheatClient.killAuraCps + 1); ConfigManager.save(); return true; }
                if (inRect(mouseX, mouseY, ox + 12, rowY + 52, 190, 18)) { waitingForBind = 0; openSettings = null; return true; }
            } else if ("AutoTotem".equals(openSettings)) {
                if (clickMinus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.autoTotemHealth = Math.max(2.0f, CheatClient.autoTotemHealth - 1.0f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, ox + 12, rowY)) { CheatClient.autoTotemHealth = Math.min(20.0f, CheatClient.autoTotemHealth + 1.0f); ConfigManager.save(); return true; }
                if (inRect(mouseX, mouseY, ox + 12, rowY + 26, 190, 18)) { waitingForBind = 2; openSettings = null; return true; }
            } else if ("Scaffold".equals(openSettings)) {
                if (inRect(mouseX, mouseY, ox + 12, rowY, 190, 18)) { CheatClient.scaffoldMode = (CheatClient.scaffoldMode + 1) % 3; ConfigManager.save(); return true; }
                if (inRect(mouseX, mouseY, ox + 12, rowY + 26, 190, 18)) { waitingForBind = 1; openSettings = null; return true; }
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

        // Колонки модулей
        String[] catIds = {"Combat", "Movement", "Visuals", "Player", "Miscellaneous"};
        int gap = 4;
        int totalW = Math.min(this.width - 110, 520);
        if (totalW < 300) totalW = Math.max(240, this.width - 24);
        int colW = (totalW - gap * 4) / 5;

        int maxColH = 224;
        int bottomSpace = 42;
        int colH = Math.min(maxColH, this.height - bottomSpace - 20);
        if (colH < 120) colH = Math.max(100, this.height - 30);

        int startX = (this.width - totalW) / 2;
        int topY = Math.max(14, (this.height - colH - bottomSpace) / 2 + 4);

        int listAreaH = colH - 24;
        int rowH = 14;
        if (listAreaH / 14 < 14) rowH = Math.max(9, listAreaH / 14);

        List<ModuleItem> modules = getModules();

        for (int c = 0; c < 5; c++) {
            int x = startX + c * (colW + gap);
            int y = topY;
            if (!inRect(mouseX, mouseY, x, y, colW, colH)) continue;

            int listY = y + 25;
            for (ModuleItem m : modules) {
                if (!m.category.equals(catIds[c])) continue;
                String disp = m.displayName(isRussian);
                if (!searchQuery.isEmpty()) {
                    String q = searchQuery.toLowerCase();
                    if (!disp.toLowerCase().contains(q)
                            && !m.enName.toLowerCase().contains(q)
                            && !m.ruName.toLowerCase().contains(q)
                            && !m.id.toLowerCase().contains(q)) continue;
                }

                if (inRect(mouseX, mouseY, x + 2, listY, colW - 4, rowH)) {
                    if (button == 0 || button == 2) {
                        if ("SaveConfig".equals(m.id)) {
                            ConfigManager.save();
                            CheatClient.sendNotification(isRussian ? "Конфиг сохранен!" : "Config saved!");
                        } else if ("ResetConfig".equals(m.id)) {
                            resetDefaults();
                            CheatClient.sendNotification(isRussian ? "Конфиг сброшен!" : "Config reset!");
                        } else {
                            toggleModule(m.id);
                        }
                    } else if (button == 1) {
                        if (m.hasSettings) openSettings = m.id;
                    }
                    return true;
                }
                listY += rowH;
            }
        }

        if (inRect(mouseX, mouseY, startX, topY, totalW, colH)) {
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
        return inRect(mx, my, x + 110, y, 20, 18);
    }
    private boolean clickPlus(double mx, double my, int x, int y) {
        return inRect(mx, my, x + 136, y, 20, 18);
    }
    private boolean clickOre(double mx, double my, int x, int y) {
        return inRect(mx, my, x, y, 64, 15);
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
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
                             }
