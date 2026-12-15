package com.cheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ConfigScreen extends Screen {

    public int currentTab = 0; 
    private int currentCategory = 0; 
    private boolean isKillAuraSettingsOpen = false;
    private boolean isScaffoldSettingsOpen = false;
    private boolean isTotemSettingsOpen = false;
    private boolean isEspSettingsOpen = false;
    private boolean isTargetEspSettingsOpen = false;
    private boolean isChestEspSettingsOpen = false;
    private boolean isXraySettingsOpen = false;
    private boolean isDraggingWatermark = false;
    private boolean isDraggingTargetHud = false;
    private boolean isDraggingArrayList = false;
    private boolean isDraggingKeybinds = false;
    private boolean isDraggingPosition = false;
    private boolean isDraggingArmor = false;
    private boolean isDraggingViewModel = false;
    private double dragOffsetX = 0, dragOffsetY = 0;
    private int waitingForBind = -1; 

    public ConfigScreen() {
        super(Text.literal("D1dat Client | Настройки"));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xB0101010);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int width = 600; int height = 350;
        int x = (this.width - width) / 2; int y = (this.height - height) / 2;
        context.fill(x, y, x + width, y + height, 0xF0181818);
        context.drawBorder(x, y, width, height, 0xFF3A3A3A);
        context.fill(x, y, x + width, y + 30, 0xFF202020);
        context.drawTextWithShadow(this.textRenderer, "D1dat Client", x + 10, y + 10, 0xFF9B30FF);
        drawTabButton(context, "Модули", x + 100, y + 5, 80, 20, currentTab == 0, mouseX, mouseY);
        drawTabButton(context, "HUD", x + 190, y + 5, 80, 20, currentTab == 1, mouseX, mouseY);
        drawTabButton(context, "Графика", x + 280, y + 5, 80, 20, currentTab == 2, mouseX, mouseY);

        if (currentTab == 0) {
            context.fill(x, y + 30, x + 120, y + height, 0xFF151515);
            String[] cats = {"Бой", "Движение", "Визуал", "Разное"};
            for (int i = 0; i < cats.length; i++) {
                int catY = y + 40 + (i * 20);
                boolean hover = mouseX >= x && mouseX <= x + 120 && mouseY >= catY && mouseY <= catY + 18;
                boolean selected = currentCategory == i;
                if (selected) {
                    context.fill(x, catY, x + 120, catY + 18, 0xFF2A2A2A);
                    context.fill(x, catY, x + 3, catY + 18, 0xFF9B30FF);
                } else if (hover) context.fill(x, catY, x + 120, catY + 18, 0xFF222222);
                context.drawTextWithShadow(this.textRenderer, cats[i], x + 10, catY + 5, selected ? 0xFFFFFF : 0xAAAAAA);
            }
            int modX = x + 130; int modY = y + 40;
            if (isKillAuraSettingsOpen) {
                drawSubMenu(context, "Настройки KillAura", modX, modY, mouseX, mouseY);
                drawSetting(context, "Дистанция", CheatClient.killAuraRange + "", modX + 10, modY + 40, mouseX, mouseY);
                drawSetting(context, "CPS (Скорость)", CheatClient.killAuraCps + "", modX + 10, modY + 70, mouseX, mouseY);
            } else if (isScaffoldSettingsOpen) {
                drawSubMenu(context, "Настройки Scaffold", modX, modY, mouseX, mouseY);
                drawModeButton(context, "Режим: ", CheatClient.scaffoldMode, modX + 10, modY + 40, mouseX, mouseY, 2);
            } else if (isTotemSettingsOpen) {
                drawSubMenu(context, "Настройки Авто-Тотема", modX, modY, mouseX, mouseY);
                drawSetting(context, "Здоровье", CheatClient.autoTotemHealth + "", modX + 10, modY + 40, mouseX, mouseY);
            } else if (isEspSettingsOpen) {
                drawSubMenu(context, "Настройки ESP", modX, modY, mouseX, mouseY);
                drawModeButton(context, "Режим: ", CheatClient.espMode, modX + 10, modY + 40, mouseX, mouseY, 0);
            } else if (isTargetEspSettingsOpen) {
                drawSubMenu(context, "Настройки Target ESP", modX, modY, mouseX, mouseY);
                drawModeButton(context, "Визуал: ", CheatClient.targetEspMode, modX + 10, modY + 40, mouseX, mouseY, 1);
            } else if (isChestEspSettingsOpen) {
                drawSubMenu(context, "Настройки Chest ESP", modX, modY, mouseX, mouseY);
                drawSetting(context, "Дистанция", CheatClient.chestEspRange + "", modX + 10, modY + 40, mouseX, mouseY);
            } else if (isXraySettingsOpen) {
                drawSubMenu(context, "Настройки X-Ray", modX, modY, mouseX, mouseY);
                drawSetting(context, "Дистанция", CheatClient.xrayRange + "", modX + 10, modY + 40, mouseX, mouseY);
                int startX = modX + 10; int startY = modY + 70;
                drawOreToggle(context, "Алмаз", CheatClient.showDiamond, startX, startY, mouseX, mouseY);
                drawOreToggle(context, "Золото", CheatClient.showGold, startX + 80, startY, mouseX, mouseY);
                drawOreToggle(context, "Железо", CheatClient.showIron, startX + 160, startY, mouseX, mouseY);
                drawOreToggle(context, "Уголь", CheatClient.showCoal, startX, startY + 20, mouseX, mouseY);
                drawOreToggle(context, "Редстоун", CheatClient.showRedstone, startX + 80, startY + 20, mouseX, mouseY);
                drawOreToggle(context, "Лазурит", CheatClient.showLapis, startX + 160, startY + 20, mouseX, mouseY);
                drawOreToggle(context, "Изумруд", CheatClient.showEmerald, startX, startY + 40, mouseX, mouseY);
                drawOreToggle(context, "Обломок", CheatClient.showDebris, startX + 80, startY + 40, mouseX, mouseY);
            } else {
                if (currentCategory == 0) {
                    drawCardWithSettings(context, "KillAura", "Атака ближних врагов", modX, modY, CheatClient.killAuraEnabled, mouseX, mouseY, CheatClient.bindKillAura);
                    drawCardWithSettings(context, "Авто-Тотем", "Меняет руку на тотем", modX, modY + 45, CheatClient.autoTotemEnabled, mouseX, mouseY, CheatClient.bindAutoTotem);
                } else if (currentCategory == 1) {
                    drawCardWithSettings(context, "Scaffold", "Ставит блоки под ноги", modX, modY, CheatClient.scaffoldEnabled, mouseX, mouseY, CheatClient.bindScaffold);
                    drawCard(context, "Авто-Спринт", "Всегда бежит", modX, modY + 45, CheatClient.autosprintEnabled, mouseX, mouseY);
                } else if (currentCategory == 2) {
                    drawCardWithSettings(context, "ESP", "Подсветка сущностей", modX, modY, CheatClient.espEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                    drawCardWithSettings(context, "Target ESP", "Эффекты на цели", modX + 270, modY, CheatClient.targetEspEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                    drawCard(context, "Обводка игроков", "Белое свечение", modX, modY + 45, CheatClient.playerOutlineEnabled, mouseX, mouseY);
                    drawCard(context, "GigaHat", "Крутая шляпа", modX + 270, modY + 45, CheatClient.gigaHatEnabled, mouseX, mouseY);
                    drawCard(context, "Jump Circle", "Круг при прыжке", modX, modY + 90, CheatClient.jumpCircleEnabled, mouseX, mouseY);
                    drawCard(context, "Block Overlay", "Обводка блока", modX + 270, modY + 90, CheatClient.blockOverlayEnabled, mouseX, mouseY);
                    drawCardWithSettings(context, "Chest ESP", "Подсветка контейнеров", modX, modY + 135, CheatClient.chestEspEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                    drawCardWithSettings(context, "X-Ray", "Подсветка руд", modX + 270, modY + 135, CheatClient.xrayEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                } else if (currentCategory == 3) {
                    boolean hover = mouseX >= modX && mouseX <= modX + 260 && mouseY >= modY && mouseY <= modY + 40;
                    context.fill(modX, modY, modX + 260, modY + 40, hover ? 0xFF252525 : 0xFF1C1C1C);
                    context.drawBorder(modX, modY, 260, 40, 0xFF9B30FF);
                    context.drawCenteredTextWithShadow(this.textRenderer, "СОХРАНИТЬ КОНФИГ", modX + 130, modY + 15, 0xFFFFFF);
                }
            }
        } else if (currentTab == 1) {
            context.drawTextWithShadow(this.textRenderer, "Перетаскивай элементы мышкой", x + 20, y + 40, 0xAAAAAA);
            if (CheatClient.watermarkEnabled) {
                context.fill(CheatClient.watermarkX, CheatClient.watermarkY, CheatClient.watermarkX + 100, CheatClient.watermarkY + 14, 0x80000000);
                context.drawTextWithShadow(this.textRenderer, "D1dat Client", CheatClient.watermarkX + 5, CheatClient.watermarkY + 3, 0xFF9B30FF);
            }
            if (CheatClient.targetHudEnabled) {
                context.fill(CheatClient.targetHudX, CheatClient.targetHudY, CheatClient.targetHudX + 120, CheatClient.targetHudY + 40, 0x90151515);
                context.drawBorder(CheatClient.targetHudX, CheatClient.targetHudY, 120, 40, 0xFF9B30FF);
                context.drawTextWithShadow(this.textRenderer, "Target HUD", CheatClient.targetHudX + 10, CheatClient.targetHudY + 10, 0xFFFFFF);
            }
            if (CheatClient.arrayListEnabled) {
                context.fill(CheatClient.arrayListX, CheatClient.arrayListY - 12, CheatClient.arrayListX + 60, CheatClient.arrayListY - 2, 0xFF9B30FF);
                context.drawTextWithShadow(this.textRenderer, "Active", CheatClient.arrayListX + 5, CheatClient.arrayListY - 10, 0xFFFFFF);
                context.fill(CheatClient.arrayListX, CheatClient.arrayListY, CheatClient.arrayListX + 50, CheatClient.arrayListY + 10, 0x90000000);
                context.drawTextWithShadow(this.textRenderer, "• KillAura", CheatClient.arrayListX + 4, CheatClient.arrayListY, 0xFFFFFF);
            }
            if (CheatClient.keybindsHudEnabled) {
                context.fill(CheatClient.keybindsX, CheatClient.keybindsY - 12, CheatClient.keybindsX + 70, CheatClient.keybindsY - 2, 0xFF9B30FF);
                context.drawTextWithShadow(this.textRenderer, "Keybinds", CheatClient.keybindsX + 5, CheatClient.keybindsY - 10, 0xFFFFFF);
                context.fill(CheatClient.keybindsX, CheatClient.keybindsY, CheatClient.keybindsX + 80, CheatClient.keybindsY + 10, 0x90000000);
                context.drawTextWithShadow(this.textRenderer, "Scaffold: G", CheatClient.keybindsX + 4, CheatClient.keybindsY, 0xFFFFFF);
            }
            if (CheatClient.positionHudEnabled) {
                context.fill(CheatClient.positionX, CheatClient.positionY - 2, CheatClient.positionX + 70, CheatClient.positionY + 20, 0x90000000);
                context.drawBorder(CheatClient.positionX, CheatClient.positionY - 2, 70, 22, 0xFF9B30FF); 
                context.drawTextWithShadow(this.textRenderer, "Position", CheatClient.positionX + 4, CheatClient.positionY, 0xAAAAAA);
                context.drawTextWithShadow(this.textRenderer, "100 / 64 / -200", CheatClient.positionX + 4, CheatClient.positionY + 10, 0xFFFFFF);
            }
            if (CheatClient.armorHudEnabled) {
                context.fill(CheatClient.armorX, CheatClient.armorY - 2, CheatClient.armorX + 90, CheatClient.armorY + 20, 0x90000000);
                context.drawTextWithShadow(this.textRenderer, "Armor", CheatClient.armorX + 4, CheatClient.armorY, 0xAAAAAA);
            }
            if (CheatClient.viewModelEnabled) {
                context.fill(CheatClient.viewModelDragX, CheatClient.viewModelDragY, CheatClient.viewModelDragX + 60, CheatClient.viewModelDragY + 20, 0x90000000);
                context.drawBorder(CheatClient.viewModelDragX, CheatClient.viewModelDragY, 60, 20, 0xFF00FF);
                context.drawTextWithShadow(this.textRenderer, "View Model", CheatClient.viewModelDragX + 5, CheatClient.viewModelDragY + 6, 0xFFFFFF);
            }
        } else if (currentTab == 2) {
            int modX = x + 130; int modY = y + 40;
            drawCard(context, "Погода (Дождь)", "Включает осадки", modX, modY, CheatClient.weatherEnabled, mouseX, mouseY);
            drawCard(context, "Туман (Виньетка)", "Красивое затемнение", modX, modY + 40, CheatClient.fogEnabled, mouseX, mouseY);
            drawCard(context, "Свечение игроков", "Видно от 3-го лица", modX, modY + 80, CheatClient.playerOutlineEnabled, mouseX, mouseY);
            drawCard(context, "Убрать огонь", "No Fire Overlay", modX, modY + 120, CheatClient.noFireEnabled, mouseX, mouseY);
            int modX2 = modX + 270;
            drawCard(context, "Частицы в мире", "Летающие эффекты", modX2, modY, CheatClient.worldParticlesEnabled, mouseX, mouseY);
            drawCard(context, "View Model", "Движение рук", modX2, modY + 40, CheatClient.viewModelEnabled, mouseX, mouseY);
            drawCard(context, "Снег в мире", "Новогодние снежинки", modX2, modY + 80, CheatClient.worldSnowEnabled, mouseX, mouseY);
            drawCard(context, "Звук удара", "Звуки при ударе", modX2, modY + 120, CheatClient.hitSoundEnabled, mouseX, mouseY);
            drawSetting(context, "Дальность снега", (int)CheatClient.snowRange + "", modX2, modY + 160, mouseX, mouseY);
            drawSetting(context, "Кол-во снега", CheatClient.snowCount + "", modX2, modY + 185, mouseX, mouseY);
            drawSetting(context, "Размер снега", CheatClient.snowSize + "", modX2, modY + 210, mouseX, mouseY);
            drawModeButton(context, "Звук: ", CheatClient.hitSoundType, modX2, modY + 240, mouseX, mouseY, 4);
            drawModeButton(context, "Тип частиц: ", CheatClient.worldParticleType, modX, modY + 160, mouseX, mouseY, 3);
        }

        context.drawTextWithShadow(this.textRenderer, "Нажми R чтобы закрыть", x + width - 150, y + height - 15, 0x888888);
        if (waitingForBind != -1) {
            context.fill(0, 0, this.width, this.height, 0xAA000000);
            context.drawCenteredTextWithShadow(this.textRenderer, "Нажми клавишу...", this.width / 2, this.height / 2 - 10, 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer, "ESC - очистить", this.width / 2, this.height / 2 + 10, 0xAAAAAA);
        }
        
        // СНЕЖИНКИ В МЕНЮ
        Snowfall.render(context, this.width, this.height);
    }

    private void drawOreToggle(DrawContext context, String name, boolean state, int x, int y, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + 75 && mouseY >= y && mouseY <= y + 16;
        context.fill(x, y, x + 75, y + 16, hover ? 0xFF333333 : 0xFF1C1C1C);
        if (state) context.drawBorder(x, y, 75, 16, 0xFF00FF00);
        context.drawTextWithShadow(this.textRenderer, name, x + 5, y + 4, state ? 0xFFFFFF : 0xAAAAAA);
    }
    private void drawSubMenu(DrawContext context, String title, int x, int y, int mouseX, int mouseY) {
        context.drawTextWithShadow(this.textRenderer, title, x + 10, y + 10, 0xFFFFFF);
        boolean hover = mouseX >= x + 200 && mouseX <= x + 260 && mouseY >= y + 10 && mouseY <= y + 25;
        context.fill(x + 200, y + 10, x + 260, y + 25, hover ? 0xFF9B30FF : 0xFF333333);
        context.drawCenteredTextWithShadow(this.textRenderer, "Назад", x + 230, y + 14, 0xFFFFFF);
    }
    private void drawCardWithSettings(DrawContext context, String title, String desc, int x, int y, boolean enabled, int mouseX, int mouseY, int bind) {
        context.fill(x, y, x + 260, y + 40, mouseX >= x && mouseX <= x + 260 && mouseY >= y && mouseY <= y + 40 ? 0xFF252525 : 0xFF1C1C1C);
        context.drawBorder(x, y, 260, 40, enabled ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, title, x + 10, y + 6, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, desc, x + 10, y + 20, 0x888888);
        int toggleX = x + 260 - 35;
        context.fill(toggleX, y + 12, toggleX + 25, y + 24, enabled ? 0xFF9B30FF : 0xFF444444);
        int circleX = enabled ? toggleX + 14 : toggleX + 2;
        context.fill(circleX, y + 14, circleX + 8, y + 22, 0xFFFFFFFF);
        boolean gearHover = mouseX >= x + 200 && mouseX <= x + 215 && mouseY >= y + 12 && mouseY <= y + 27;
        context.drawCenteredTextWithShadow(this.textRenderer, "Н", x + 207, y + 16, gearHover ? 0xFFFFFF : 0x9B30FF);
        if (bind != 0) {
            String bindName = bind == GLFW.GLFW_KEY_UNKNOWN ? "Нет" : InputUtil.fromKeyCode(bind, 0).getLocalizedText().getString();
            context.drawTextWithShadow(this.textRenderer, "[" + bindName + "]", x + 220, y + 16, 0xAAAAAA);
        }
    }
    private void drawCard(DrawContext context, String title, String desc, int x, int y, boolean enabled, int mouseX, int mouseY) {
        context.fill(x, y, x + 260, y + 40, mouseX >= x && mouseX <= x + 260 && mouseY >= y && mouseY <= y + 40 ? 0xFF252525 : 0xFF1C1C1C);
        context.drawBorder(x, y, 260, 40, enabled ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, title, x + 10, y + 6, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, desc, x + 10, y + 20, 0x888888);
        int toggleX = x + 260 - 35;
        context.fill(toggleX, y + 12, toggleX + 25, y + 24, enabled ? 0xFF9B30FF : 0xFF444444);
        int circleX = enabled ? toggleX + 14 : toggleX + 2;
        context.fill(circleX, y + 14, circleX + 8, y + 22, 0xFFFFFFFF);
    }
    private void drawSetting(DrawContext context, String name, String value, int x, int y, int mouseX, int mouseY) {
        context.drawTextWithShadow(this.textRenderer, name + ": " + value, x, y + 5, 0xFFFFFF);
        context.fill(x + 110, y, x + 130, y + 20, mouseX >= x + 110 && mouseX <= x + 130 && mouseY >= y && mouseY <= y + 20 ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, "-", x + 117, y + 6, 0xFFFFFF);
        context.fill(x + 140, y, x + 160, y + 20, mouseX >= x + 140 && mouseX <= x + 160 && mouseY >= y && mouseY <= y + 20 ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, "+", x + 147, y + 6, 0xFFFFFF);
    }
    private void drawModeButton(DrawContext context, String prefix, int mode, int x, int y, int mouseX, int mouseY, int type) {
        context.fill(x, y, x + 150, y + 20, mouseX >= x && mouseX <= x + 150 && mouseY >= y && mouseY <= y + 20 ? 0xFF9B30FF : 0xFF333333);
        String modeName = "";
        if (type == 0) modeName = switch (mode) { case 0 -> "3D Бокс"; case 1 -> "Скелет"; default -> "Неизвестно"; };
        else if (type == 1) modeName = switch (mode) { case 0 -> "Духи"; case 1 -> "Спираль"; case 2 -> "Маркер"; default -> "Неизвестно"; };
        else if (type == 2) modeName = switch (mode) { case 0 -> "Обычный"; case 1 -> "Башня"; case 2 -> "Вперед"; default -> "Неизвестно"; };
        else if (type == 3) modeName = switch (mode) { case 0 -> "Светлячок"; case 1 -> "Снег"; case 2 -> "Сердечко"; case 3 -> "Звезда"; default -> "Неизвестно"; };
        else if (type == 4) modeName = switch (mode) { case 0 -> "Кошка"; case 1 -> "Взрыв"; case 2 -> "Колокольчик"; case 3 -> "Мурчание"; default -> "Неизвестно"; };
        context.drawTextWithShadow(this.textRenderer, prefix + modeName, x + 5, y + 6, 0xFFFFFF);
    }
    private void drawTabButton(DrawContext context, String text, int x, int y, int w, int h, boolean active, int mouseX, int mouseY) {
        context.fill(x, y, x + w, y + h, active ? 0xFF9B30FF : (mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h ? 0xFF333333 : 0xFF202020));
        context.drawCenteredTextWithShadow(this.textRenderer, text, x + w / 2, y + 6, active ? 0xFFFFFF : 0xAAAAAA);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (waitingForBind != -1) return true; 
        int x = (this.width - 600) / 2; int y = (this.height - 350) / 2;
        if (mouseX >= x + 100 && mouseX <= x + 180 && mouseY >= y + 5 && mouseY <= y + 25) { currentTab = 0; return true; }
        if (mouseX >= x + 190 && mouseX <= x + 270 && mouseY >= y + 5 && mouseY <= y + 25) { currentTab = 1; return true; }
        if (mouseX >= x + 280 && mouseX <= x + 360 && mouseY >= y + 5 && mouseY <= y + 25) { currentTab = 2; return true; }
        if (currentTab == 0) {
            String[] cats = {"Бой", "Движение", "Визуал", "Разное"};
            for (int i = 0; i < cats.length; i++) {
                if (mouseX >= x && mouseX <= x + 120 && mouseY >= y + 40 + (i * 20) && mouseY <= y + 58 + (i * 20)) {
                    currentCategory = i; 
                    isKillAuraSettingsOpen = false; isScaffoldSettingsOpen = false; isTotemSettingsOpen = false; 
                    isEspSettingsOpen = false; isTargetEspSettingsOpen = false; isChestEspSettingsOpen = false; isXraySettingsOpen = false;
                    return true;
                }
            }
            int modX = x + 130; int modY = y + 40;
            if (isKillAuraSettingsOpen) {
                if (mouseX >= modX + 200 && mouseX <= modX + 260 && mouseY >= modY + 10 && mouseY <= modY + 25) { isKillAuraSettingsOpen = false; return true; }
                if (mouseX >= modX + 120 && mouseX <= modX + 140 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.killAuraRange = Math.max(1.0f, CheatClient.killAuraRange - 0.5f); ConfigManager.save(); return true; }
                if (mouseX >= modX + 150 && mouseX <= modX + 170 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.killAuraRange = Math.min(6.0f, CheatClient.killAuraRange + 0.5f); ConfigManager.save(); return true; }
            } else if (isScaffoldSettingsOpen) {
                if (mouseX >= modX + 200 && mouseX <= modX + 260 && mouseY >= modY + 10 && mouseY <= modY + 25) { isScaffoldSettingsOpen = false; return true; }
                if (mouseX >= modX + 10 && mouseX <= modX + 160 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.scaffoldMode = (CheatClient.scaffoldMode + 1) % 3; ConfigManager.save(); return true; }
            } else if (isTotemSettingsOpen) {
                if (mouseX >= modX + 200 && mouseX <= modX + 260 && mouseY >= modY + 10 && mouseY <= modY + 25) { isTotemSettingsOpen = false; return true; }
                if (mouseX >= modX + 120 && mouseX <= modX + 140 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.autoTotemHealth = Math.max(1.0f, CheatClient.autoTotemHealth - 1.0f); ConfigManager.save(); return true; }
                if (mouseX >= modX + 150 && mouseX <= modX + 170 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.autoTotemHealth = Math.min(20.0f, CheatClient.autoTotemHealth + 1.0f); ConfigManager.save(); return true; }
            } else if (isEspSettingsOpen) {
                if (mouseX >= modX + 200 && mouseX <= modX + 260 && mouseY >= modY + 10 && mouseY <= modY + 25) { isEspSettingsOpen = false; return true; }
                if (mouseX >= modX + 10 && mouseX <= modX + 160 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.espMode = (CheatClient.espMode + 1) % 2; ConfigManager.save(); return true; }
            } else if (isTargetEspSettingsOpen) {
                if (mouseX >= modX + 200 && mouseX <= modX + 260 && mouseY >= modY + 10 && mouseY <= modY + 25) { isTargetEspSettingsOpen = false; return true; }
                if (mouseX >= modX + 10 && mouseX <= modX + 160 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.targetEspMode = (CheatClient.targetEspMode + 1) % 3; ConfigManager.save(); return true; }
            } else if (isChestEspSettingsOpen) {
                if (mouseX >= modX + 200 && mouseX <= modX + 260 && mouseY >= modY + 10 && mouseY <= modY + 25) { isChestEspSettingsOpen = false; return true; }
                if (mouseX >= modX + 120 && mouseX <= modX + 140 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.chestEspRange = Math.max(8.0f, CheatClient.chestEspRange - 4.0f); ConfigManager.save(); return true; }
                if (mouseX >= modX + 150 && mouseX <= modX + 170 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.chestEspRange = Math.min(64.0f, CheatClient.chestEspRange + 4.0f); ConfigManager.save(); return true; }
            } else if (isXraySettingsOpen) {
                if (mouseX >= modX + 200 && mouseX <= modX + 260 && mouseY >= modY + 10 && mouseY <= modY + 25) { isXraySettingsOpen = false; return true; }
                if (mouseX >= modX + 120 && mouseX <= modX + 140 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.xrayRange = Math.max(8.0f, CheatClient.xrayRange - 4.0f); ConfigManager.save(); return true; }
                if (mouseX >= modX + 150 && mouseX <= modX + 170 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.xrayRange = Math.min(64.0f, CheatClient.xrayRange + 4.0f); ConfigManager.save(); return true; }
                int startX = modX + 10; int startY = modY + 70;
                if (clickOre(mouseX, mouseY, startX, startY)) { CheatClient.showDiamond = !CheatClient.showDiamond; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, startX + 80, startY)) { CheatClient.showGold = !CheatClient.showGold; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, startX + 160, startY)) { CheatClient.showIron = !CheatClient.showIron; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, startX, startY + 20)) { CheatClient.showCoal = !CheatClient.showCoal; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, startX + 80, startY + 20)) { CheatClient.showRedstone = !CheatClient.showRedstone; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, startX + 160, startY + 20)) { CheatClient.showLapis = !CheatClient.showLapis; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, startX, startY + 40)) { CheatClient.showEmerald = !CheatClient.showEmerald; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, startX + 80, startY + 40)) { CheatClient.showDebris = !CheatClient.showDebris; ConfigManager.save(); return true; }
            } else {
                if (currentCategory == 0) {
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 12 && mouseY <= modY + 24) { CheatClient.killAuraEnabled = !CheatClient.killAuraEnabled; ConfigManager.save(); return true; }
                    if (mouseX >= modX + 200 && mouseX <= modX + 215 && mouseY >= modY + 12 && mouseY <= modY + 27) { isKillAuraSettingsOpen = true; return true; }
                    if (mouseX >= modX + 220 && mouseX <= modX + 260 && mouseY >= modY + 12 && mouseY <= modY + 27) { waitingForBind = 0; return true; }
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 57 && mouseY <= modY + 69) { CheatClient.autoTotemEnabled = !CheatClient.autoTotemEnabled; ConfigManager.save(); return true; }
                    if (mouseX >= modX + 200 && mouseX <= modX + 215 && mouseY >= modY + 57 && mouseY <= modY + 72) { isTotemSettingsOpen = true; return true; }
                    if (mouseX >= modX + 220 && mouseX <= modX + 260 && mouseY >= modY + 57 && mouseY <= modY + 72) { waitingForBind = 2; return true; }
                } else if (currentCategory == 1) {
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 12 && mouseY <= modY + 24) { CheatClient.scaffoldEnabled = !CheatClient.scaffoldEnabled; ConfigManager.save(); return true; }
                    if (mouseX >= modX + 200 && mouseX <= modX + 215 && mouseY >= modY + 12 && mouseY <= modY + 27) { isScaffoldSettingsOpen = true; return true; }
                    if (mouseX >= modX + 220 && mouseX <= modX + 260 && mouseY >= modY + 12 && mouseY <= modY + 27) { waitingForBind = 1; return true; }
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 57 && mouseY <= modY + 69) { CheatClient.autosprintEnabled = !CheatClient.autosprintEnabled; ConfigManager.save(); return true; }
                } else if (currentCategory == 2) {
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 12 && mouseY <= modY + 24) { CheatClient.espEnabled = !CheatClient.espEnabled; ConfigManager.save(); return true; }
                    if (mouseX >= modX + 200 && mouseX <= modX + 215 && mouseY >= modY + 12 && mouseY <= modY + 27) { isEspSettingsOpen = true; return true; }
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 57 && mouseY <= modY + 69) { CheatClient.targetEspEnabled = !CheatClient.targetEspEnabled; ConfigManager.save(); return true; }
                    if (mouseX >= modX + 200 && mouseX <= modX + 215 && mouseY >= modY + 57 && mouseY <= modY + 72) { isTargetEspSettingsOpen = true; return true; }
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 102 && mouseY <= modY + 114) { CheatClient.playerOutlineEnabled = !CheatClient.playerOutlineEnabled; ConfigManager.save(); return true; }
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 147 && mouseY <= modY + 159) { CheatClient.gigaHatEnabled = !CheatClient.gigaHatEnabled; ConfigManager.save(); return true; }
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 192 && mouseY <= modY + 204) { CheatClient.jumpCircleEnabled = !CheatClient.jumpCircleEnabled; ConfigManager.save(); return true; }
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 237 && mouseY <= modY + 249) { CheatClient.blockOverlayEnabled = !CheatClient.blockOverlayEnabled; ConfigManager.save(); return true; }
                    if (mouseX >= modX + 270 + 200 && mouseX <= modX + 270 + 215 && mouseY >= modY + 12 && mouseY <= modY + 27) { isChestEspSettingsOpen = true; return true; }
                    if (mouseX >= modX + 270 + 200 && mouseX <= modX + 270 + 215 && mouseY >= modY + 57 && mouseY <= modY + 72) { isXraySettingsOpen = true; return true; }
                    if (mouseX >= modX + 270 + 225 && mouseX <= modX + 270 + 255 && mouseY >= modY + 12 && mouseY <= modY + 24) { CheatClient.chestEspEnabled = !CheatClient.chestEspEnabled; ConfigManager.save(); return true; }
                    if (mouseX >= modX + 270 + 225 && mouseX <= modX + 270 + 255 && mouseY >= modY + 57 && mouseY <= modY + 69) { CheatClient.xrayEnabled = !CheatClient.xrayEnabled; ConfigManager.save(); return true; }
                } else if (currentCategory == 3) {
                    if (mouseX >= modX && mouseX <= modX + 260 && mouseY >= modY && mouseY <= modY + 40) {
                        ConfigManager.save();
                        CheatClient.sendNotification("Конфиг успешно сохранен!");
                        return true;
                    }
                }
            }
        } else if (currentTab == 1) {
            if (mouseX >= CheatClient.watermarkX && mouseX <= CheatClient.watermarkX + 100 && mouseY >= CheatClient.watermarkY && mouseY <= CheatClient.watermarkY + 14) { isDraggingWatermark = true; dragOffsetX = mouseX - CheatClient.watermarkX; dragOffsetY = mouseY - CheatClient.watermarkY; return true; }
            if (mouseX >= CheatClient.targetHudX && mouseX <= CheatClient.targetHudX + 120 && mouseY >= CheatClient.targetHudY && mouseY <= CheatClient.targetHudY + 40) { isDraggingTargetHud = true; dragOffsetX = mouseX - CheatClient.targetHudX; dragOffsetY = mouseY - CheatClient.targetHudY; return true; }
            if (mouseX >= CheatClient.arrayListX && mouseX <= CheatClient.arrayListX + 60 && mouseY >= CheatClient.arrayListY - 12 && mouseY <= CheatClient.arrayListY + 15) { isDraggingArrayList = true; dragOffsetX = mouseX - CheatClient.arrayListX; dragOffsetY = mouseY - CheatClient.arrayListY; return true; }
            if (mouseX >= CheatClient.keybindsX && mouseX <= CheatClient.keybindsX + 70 && mouseY >= CheatClient.keybindsY - 12 && mouseY <= CheatClient.keybindsY + 15) { isDraggingKeybinds = true; dragOffsetX = mouseX - CheatClient.keybindsX; dragOffsetY = mouseY - CheatClient.keybindsY; return true; }
            if (mouseX >= CheatClient.positionX && mouseX <= CheatClient.positionX + 70 && mouseY >= CheatClient.positionY - 2 && mouseY <= CheatClient.positionY + 22) { isDraggingPosition = true; dragOffsetX = mouseX - CheatClient.positionX; dragOffsetY = mouseY - CheatClient.positionY; return true; }
            if (mouseX >= CheatClient.armorX && mouseX <= CheatClient.armorX + 90 && mouseY >= CheatClient.armorY - 2 && mouseY <= CheatClient.armorY + 20) { isDraggingArmor = true; dragOffsetX = mouseX - CheatClient.armorX; dragOffsetY = mouseY - CheatClient.armorY; return true; }
            if (CheatClient.viewModelEnabled) {
                if (mouseX >= CheatClient.viewModelDragX && mouseX <= CheatClient.viewModelDragX + 60 && mouseY >= CheatClient.viewModelDragY && mouseY <= CheatClient.viewModelDragY + 20) {
                    isDraggingViewModel = true; dragOffsetX = mouseX - CheatClient.viewModelDragX; dragOffsetY = mouseY - CheatClient.viewModelDragY; return true;
                }
            }
        } else if (currentTab == 2) {
            int modX = x + 130; int modY = y + 40;
            if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 12 && mouseY <= modY + 24) { CheatClient.weatherEnabled = !CheatClient.weatherEnabled; ConfigManager.save(); return true; }
            if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 52 && mouseY <= modY + 64) { CheatClient.fogEnabled = !CheatClient.fogEnabled; ConfigManager.save(); return true; }
            if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 92 && mouseY <= modY + 104) { CheatClient.playerOutlineEnabled = !CheatClient.playerOutlineEnabled; ConfigManager.save(); return true; }
            if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 132 && mouseY <= modY + 144) { CheatClient.noFireEnabled = !CheatClient.noFireEnabled; ConfigManager.save(); return true; }
            int modX2 = modX + 270;
            if (mouseX >= modX2 + 225 && mouseX <= modX2 + 255 && mouseY >= modY + 12 && mouseY <= modY + 24) { CheatClient.worldParticlesEnabled = !CheatClient.worldParticlesEnabled; ConfigManager.save(); return true; }
            if (mouseX >= modX2 + 225 && mouseX <= modX2 + 255 && mouseY >= modY + 52 && mouseY <= modY + 64) { CheatClient.viewModelEnabled = !CheatClient.viewModelEnabled; ConfigManager.save(); return true; }
            if (mouseX >= modX2 + 225 && mouseX <= modX2 + 255 && mouseY >= modY + 92 && mouseY <= modY + 104) { CheatClient.worldSnowEnabled = !CheatClient.worldSnowEnabled; ConfigManager.save(); return true; }
            if (mouseX >= modX2 + 225 && mouseX <= modX2 + 255 && mouseY >= modY + 132 && mouseY <= modY + 144) { CheatClient.hitSoundEnabled = !CheatClient.hitSoundEnabled; ConfigManager.save(); return true; }
            if (mouseX >= modX2 + 120 && mouseX <= modX2 + 140 && mouseY >= modY + 160 && mouseY <= modY + 180) { CheatClient.snowRange = Math.max(5.0f, CheatClient.snowRange - 1.0f); ConfigManager.save(); return true; }
            if (mouseX >= modX2 + 150 && mouseX <= modX2 + 170 && mouseY >= modY + 160 && mouseY <= modY + 180) { CheatClient.snowRange = Math.min(50.0f, CheatClient.snowRange + 1.0f); ConfigManager.save(); return true; }
            if (mouseX >= modX2 + 120 && mouseX <= modX2 + 140 && mouseY >= modY + 185 && mouseY <= modY + 205) { CheatClient.snowCount = Math.max(20, CheatClient.snowCount - 10); ConfigManager.save(); return true; }
            if (mouseX >= modX2 + 150 && mouseX <= modX2 + 170 && mouseY >= modY + 185 && mouseY <= modY + 205) { CheatClient.snowCount = Math.min(500, CheatClient.snowCount + 10); ConfigManager.save(); return true; }
            if (mouseX >= modX2 + 120 && mouseX <= modX2 + 140 && mouseY >= modY + 210 && mouseY <= modY + 230) { CheatClient.snowSize = Math.max(0.5f, CheatClient.snowSize - 0.5f); ConfigManager.save(); return true; }
            if (mouseX >= modX2 + 150 && mouseX <= modX2 + 170 && mouseY >= modY + 210 && mouseY <= modY + 230) { CheatClient.snowSize = Math.min(5.0f, CheatClient.snowSize + 0.5f); ConfigManager.save(); return true; }
            if (mouseX >= modX2 && mouseX <= modX2 + 150 && mouseY >= modY + 240 && mouseY <= modY + 260) { CheatClient.hitSoundType = (CheatClient.hitSoundType + 1) % 4; ConfigManager.save(); return true; }
            if (mouseX >= modX && mouseX <= modX + 150 && mouseY >= modY + 160 && mouseY <= modY + 180) { CheatClient.worldParticleType = (CheatClient.worldParticleType + 1) % 4; ConfigManager.save(); return true; }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean clickOre(double mx, double my, int x, int y) {
        return mx >= x && mx <= x + 75 && my >= y && my <= y + 16;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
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
        if (button == 0) { 
            isDraggingWatermark = false; isDraggingTargetHud = false; 
            isDraggingArrayList = false; isDraggingKeybinds = false; 
            isDraggingPosition = false; isDraggingArmor = false;
            isDraggingViewModel = false;
            ConfigManager.save();
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForBind != -1) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
                if (waitingForBind == 0) CheatClient.bindKillAura = GLFW.GLFW_KEY_UNKNOWN;
                else if (waitingForBind == 1) CheatClient.bindScaffold = GLFW.GLFW_KEY_UNKNOWN;
                else if (waitingForBind == 2) CheatClient.bindAutoTotem = GLFW.GLFW_KEY_UNKNOWN;
                waitingForBind = -1; ConfigManager.save(); return true;
            }
            if (keyCode == GLFW.GLFW_KEY_W || keyCode == GLFW.GLFW_KEY_A || keyCode == GLFW.GLFW_KEY_S || keyCode == GLFW.GLFW_KEY_D || keyCode == GLFW.GLFW_KEY_SPACE) return true;
            if (waitingForBind == 0) CheatClient.bindKillAura = keyCode;
            else if (waitingForBind == 1) CheatClient.bindScaffold = keyCode;
            else if (waitingForBind == 2) CheatClient.bindAutoTotem = keyCode;
            waitingForBind = -1; ConfigManager.save(); return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
                      }
