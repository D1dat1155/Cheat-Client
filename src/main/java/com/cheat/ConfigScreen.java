package com.cheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ConfigScreen extends Screen {

    private static final int WIN_W = 600;
    private static final int WIN_H = 350;
    private static final int CARD_W = 220;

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

    private boolean inRect(double mx, double my, int rx, int ry, int rw, int rh) {
        return mx >= rx && mx <= rx + rw && my >= ry && my <= ry + rh;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xB0101010);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        int x = (this.width - WIN_W) / 2;
        int y = (this.height - WIN_H) / 2;

        context.fill(x, y, x + WIN_W, y + WIN_H, 0xF0181818);
        context.drawBorder(x, y, WIN_W, WIN_H, 0xFF3A3A3A);
        context.fill(x, y, x + WIN_W, y + 30, 0xFF202020);
        context.drawTextWithShadow(this.textRenderer, "D1dat Client", x + 10, y + 10, 0xFF9B30FF);

        drawTabButton(context, "Модули", x + 100, y + 5, 80, 20, currentTab == 0, mouseX, mouseY);
        drawTabButton(context, "HUD", x + 190, y + 5, 80, 20, currentTab == 1, mouseX, mouseY);
        drawTabButton(context, "Графика", x + 280, y + 5, 80, 20, currentTab == 2, mouseX, mouseY);

        if (currentTab == 0) {
            context.fill(x, y + 30, x + 120, y + WIN_H, 0xFF151515);
            String[] cats = {"Бой", "Движение", "Визуал", "Разное"};
            for (int i = 0; i < cats.length; i++) {
                int catY = y + 40 + (i * 20);
                boolean hover = mouseX >= x && mouseX <= x + 120 && mouseY >= catY && mouseY <= catY + 18;
                boolean selected = currentCategory == i;
                if (selected) {
                    context.fill(x, catY, x + 120, catY + 18, 0xFF2A2A2A);
                    context.fill(x, catY, x + 3, catY + 18, 0xFF9B30FF);
                } else if (hover) {
                    context.fill(x, catY, x + 120, catY + 18, 0xFF222222);
                }
                context.drawTextWithShadow(this.textRenderer, cats[i], x + 10, catY + 5, selected ? 0xFFFFFF : 0xAAAAAA);
            }

            int modX = x + 130;
            int modX2 = x + 360;
            int modY = y + 40;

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
                int startX = modX + 10;
                int startY = modY + 70;
                drawOreToggle(context, "Алмаз", CheatClient.showDiamond, startX, startY, mouseX, mouseY);
                drawOreToggle(context, "Золото", CheatClient.showGold, startX + 75, startY, mouseX, mouseY);
                drawOreToggle(context, "Железо", CheatClient.showIron, startX + 150, startY, mouseX, mouseY);
                drawOreToggle(context, "Уголь", CheatClient.showCoal, startX, startY + 20, mouseX, mouseY);
                drawOreToggle(context, "Редстоун", CheatClient.showRedstone, startX + 75, startY + 20, mouseX, mouseY);
                drawOreToggle(context, "Лазурит", CheatClient.showLapis, startX + 150, startY + 20, mouseX, mouseY);
                drawOreToggle(context, "Изумруд", CheatClient.showEmerald, startX, startY + 40, mouseX, mouseY);
                drawOreToggle(context, "Обломок", CheatClient.showDebris, startX + 75, startY + 40, mouseX, mouseY);
            } else {
                if (currentCategory == 0) {
                    drawCardWithSettings(context, "KillAura", "Атака ближних врагов", modX, modY, CheatClient.killAuraEnabled, mouseX, mouseY, CheatClient.bindKillAura);
                    drawCardWithSettings(context, "Авто-Тотем", "Меняет руку на тотем", modX, modY + 45, CheatClient.autoTotemEnabled, mouseX, mouseY, CheatClient.bindAutoTotem);
                } else if (currentCategory == 1) {
                    drawCardWithSettings(context, "Scaffold", "Ставит блоки под ноги", modX, modY, CheatClient.scaffoldEnabled, mouseX, mouseY, CheatClient.bindScaffold);
                    drawCard(context, "Авто-Спринт", "Всегда бежит", modX, modY + 45, CheatClient.autosprintEnabled, mouseX, mouseY);
                } else if (currentCategory == 2) {
                    // Левая колонка
                    drawCardWithSettings(context, "ESP", "Подсветка сущностей", modX, modY, CheatClient.espEnabled, mouseX, mouseY, 0);
                    drawCard(context, "Обводка игроков", "Белое свечение", modX, modY + 45, CheatClient.playerOutlineEnabled, mouseX, mouseY);
                    drawCard(context, "Jump Circle", "Круг при прыжке", modX, modY + 90, CheatClient.jumpCircleEnabled, mouseX, mouseY);
                    drawCardWithSettings(context, "Chest ESP", "Подсветка контейнеров", modX, modY + 135, CheatClient.chestEspEnabled, mouseX, mouseY, 0);

                    // Правая колонка
                    drawCardWithSettings(context, "Target ESP", "Эффекты на цели", modX2, modY, CheatClient.targetEspEnabled, mouseX, mouseY, 0);
                    drawCard(context, "GigaHat", "Крутая шляпа", modX2, modY + 45, CheatClient.gigaHatEnabled, mouseX, mouseY);
                    drawCard(context, "Block Overlay", "Обводка блока", modX2, modY + 90, CheatClient.blockOverlayEnabled, mouseX, mouseY);
                    drawCardWithSettings(context, "X-Ray", "Подсветка руд", modX2, modY + 135, CheatClient.xrayEnabled, mouseX, mouseY, 0);
                } else if (currentCategory == 3) {
                    boolean hover = inRect(mouseX, mouseY, modX, modY, CARD_W, 40);
                    context.fill(modX, modY, modX + CARD_W, modY + 40, hover ? 0xFF252525 : 0xFF1C1C1C);
                    context.drawBorder(modX, modY, CARD_W, 40, 0xFF9B30FF);
                    context.drawCenteredTextWithShadow(this.textRenderer, "СОХРАНИТЬ КОНФИГ", modX + CARD_W / 2, modY + 15, 0xFFFFFF);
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
                context.drawBorder(CheatClient.viewModelDragX, CheatClient.viewModelDragY, 60, 20, 0xFFFF00FF);
                context.drawTextWithShadow(this.textRenderer, "View Model", CheatClient.viewModelDragX + 5, CheatClient.viewModelDragY + 6, 0xFFFFFF);
            }
        } else if (currentTab == 2) {
            int modX = x + 130;
            int modX2 = x + 360;
            int modY = y + 40;

            // Левая колонка
            drawCard(context, "Погода (Дождь)", "Включает осадки", modX, modY, CheatClient.weatherEnabled, mouseX, mouseY);
            drawCard(context, "Туман (Виньетка)", "Красивое затемнение", modX, modY + 45, CheatClient.fogEnabled, mouseX, mouseY);
            drawCard(context, "Свечение игроков", "Видно от 3-го лица", modX, modY + 90, CheatClient.playerOutlineEnabled, mouseX, mouseY);
            drawCard(context, "Убрать огонь", "No Fire Overlay", modX, modY + 135, CheatClient.noFireEnabled, mouseX, mouseY);
            drawModeButton(context, "Тип частиц: ", CheatClient.worldParticleType, modX, modY + 185, mouseX, mouseY, 3);

            // Правая колонка
            drawCard(context, "Частицы в мире", "Летающие эффекты", modX2, modY, CheatClient.worldParticlesEnabled, mouseX, mouseY);
            drawCard(context, "View Model", "Движение рук", modX2, modY + 45, CheatClient.viewModelEnabled, mouseX, mouseY);
            drawCard(context, "Снег в мире", "Новогодние снежинки", modX2, modY + 90, CheatClient.worldSnowEnabled, mouseX, mouseY);
            drawCard(context, "Звук удара", "Звуки при ударе", modX2, modY + 135, CheatClient.hitSoundEnabled, mouseX, mouseY);

            drawSetting(context, "Дальность снега", (int) CheatClient.snowRange + "", modX2, modY + 180, mouseX, mouseY);
            drawSetting(context, "Кол-во снега", CheatClient.snowCount + "", modX2, modY + 205, mouseX, mouseY);
            drawSetting(context, "Размер снега", CheatClient.snowSize + "", modX2, modY + 230, mouseX, mouseY);
            drawModeButton(context, "Звук: ", CheatClient.hitSoundType, modX2, modY + 255, mouseX, mouseY, 4);
        }

        context.drawTextWithShadow(this.textRenderer, "Нажми R чтобы закрыть", x + WIN_W - 150, y + WIN_H - 15, 0x888888);

        if (waitingForBind != -1) {
            context.fill(0, 0, this.width, this.height, 0xAA000000);
            context.drawCenteredTextWithShadow(this.textRenderer, "Нажми клавишу...", this.width / 2, this.height / 2 - 10, 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer, "ESC - очистить", this.width / 2, this.height / 2 + 10, 0xAAAAAA);
        }

        Snowfall.render(context, this.width, this.height);
    }

    private void drawOreToggle(DrawContext context, String name, boolean state, int x, int y, int mouseX, int mouseY) {
        boolean hover = inRect(mouseX, mouseY, x, y, 70, 16);
        context.fill(x, y, x + 70, y + 16, hover ? 0xFF333333 : 0xFF1C1C1C);
        if (state) context.drawBorder(x, y, 70, 16, 0xFF00FF00);
        context.drawTextWithShadow(this.textRenderer, name, x + 4, y + 4, state ? 0xFFFFFF : 0xAAAAAA);
    }

    private void drawSubMenu(DrawContext context, String title, int x, int y, int mouseX, int mouseY) {
        context.drawTextWithShadow(this.textRenderer, title, x + 10, y + 10, 0xFFFFFF);
        boolean hover = inRect(mouseX, mouseY, x + 160, y + 10, 60, 15);
        context.fill(x + 160, y + 10, x + 220, y + 25, hover ? 0xFF9B30FF : 0xFF333333);
        context.drawCenteredTextWithShadow(this.textRenderer, "Назад", x + 190, y + 14, 0xFFFFFF);
    }

    private void drawCardWithSettings(DrawContext context, String title, String desc, int x, int y, boolean enabled, int mouseX, int mouseY, int bind) {
        boolean hoverCard = inRect(mouseX, mouseY, x, y, CARD_W, 40);
        context.fill(x, y, x + CARD_W, y + 40, hoverCard ? 0xFF252525 : 0xFF1C1C1C);
        context.drawBorder(x, y, CARD_W, 40, enabled ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, title, x + 8, y + 6, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, desc, x + 8, y + 20, 0x888888);

        // Переключатель (x + 185 .. 210)
        int toggleX = x + 185;
        context.fill(toggleX, y + 12, toggleX + 25, y + 24, enabled ? 0xFF9B30FF : 0xFF444444);
        int circleX = enabled ? toggleX + 14 : toggleX + 2;
        context.fill(circleX, y + 14, circleX + 8, y + 22, 0xFFFFFFFF);

        // Шестерёнка (x + 158 .. 173)
        boolean gearHover = inRect(mouseX, mouseY, x + 158, y + 12, 15, 15);
        context.drawCenteredTextWithShadow(this.textRenderer, "Н", x + 165, y + 16, gearHover ? 0xFFFFFF : 0x9B30FF);

        // Бинд (только если bind != 0)
        if (bind != 0) {
            String bindName = (bind == GLFW.GLFW_KEY_UNKNOWN) ? "..." : InputUtil.fromKeyCode(bind, 0).getLocalizedText().getString();
            boolean bindHover = inRect(mouseX, mouseY, x + 115, y + 12, 38, 15);
            context.fill(x + 115, y + 12, x + 153, y + 27, bindHover ? 0xFF3A3A3A : 0xFF262626);
            context.drawCenteredTextWithShadow(this.textRenderer, bindName, x + 134, y + 16, 0xAAAAAA);
        }
    }

    private void drawCard(DrawContext context, String title, String desc, int x, int y, boolean enabled, int mouseX, int mouseY) {
        boolean hoverCard = inRect(mouseX, mouseY, x, y, CARD_W, 40);
        context.fill(x, y, x + CARD_W, y + 40, hoverCard ? 0xFF252525 : 0xFF1C1C1C);
        context.drawBorder(x, y, CARD_W, 40, enabled ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, title, x + 8, y + 6, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, desc, x + 8, y + 20, 0x888888);

        int toggleX = x + 185;
        context.fill(toggleX, y + 12, toggleX + 25, y + 24, enabled ? 0xFF9B30FF : 0xFF444444);
        int circleX = enabled ? toggleX + 14 : toggleX + 2;
        context.fill(circleX, y + 14, circleX + 8, y + 22, 0xFFFFFFFF);
    }

    private void drawSetting(DrawContext context, String name, String value, int x, int y, int mouseX, int mouseY) {
        context.drawTextWithShadow(this.textRenderer, name + ": " + value, x, y + 5, 0xFFFFFF);
        boolean hoverMinus = inRect(mouseX, mouseY, x + 105, y, 20, 20);
        boolean hoverPlus = inRect(mouseX, mouseY, x + 135, y, 20, 20);
        context.fill(x + 105, y, x + 125, y + 20, hoverMinus ? 0xFF9B30FF : 0xFF333333);
        context.drawCenteredTextWithShadow(this.textRenderer, "-", x + 115, y + 6, 0xFFFFFF);
        context.fill(x + 135, y, x + 155, y + 20, hoverPlus ? 0xFF9B30FF : 0xFF333333);
        context.drawCenteredTextWithShadow(this.textRenderer, "+", x + 145, y + 6, 0xFFFFFF);
    }

    private void drawModeButton(DrawContext context, String prefix, int mode, int x, int y, int mouseX, int mouseY, int type) {
        boolean hover = inRect(mouseX, mouseY, x, y, CARD_W, 20);
        context.fill(x, y, x + CARD_W, y + 20, hover ? 0xFF9B30FF : 0xFF333333);
        String modeName = switch (type) {
            case 0 -> switch (mode) { case 0 -> "3D Бокс"; case 1 -> "Скелет"; default -> "Неизвестно"; };
            case 1 -> switch (mode) { case 0 -> "Духи"; case 1 -> "Спираль"; case 2 -> "Маркер"; default -> "Неизвестно"; };
            case 2 -> switch (mode) { case 0 -> "Обычный"; case 1 -> "Башня"; case 2 -> "Вперед"; default -> "Неизвестно"; };
            case 3 -> switch (mode) { case 0 -> "Светлячок"; case 1 -> "Снег"; case 2 -> "Сердечко"; case 3 -> "Звезда"; default -> "Неизвестно"; };
            default -> switch (mode) { case 0 -> "Кошка"; case 1 -> "Взрыв"; case 2 -> "Колокольчик"; case 3 -> "Мурчание"; default -> "Неизвестно"; };
        };
        context.drawTextWithShadow(this.textRenderer, prefix + modeName, x + 6, y + 6, 0xFFFFFF);
    }

    private void drawTabButton(DrawContext context, String text, int x, int y, int w, int h, boolean active, int mouseX, int mouseY) {
        boolean hover = inRect(mouseX, mouseY, x, y, w, h);
        context.fill(x, y, x + w, y + h, active ? 0xFF9B30FF : (hover ? 0xFF333333 : 0xFF202020));
        context.drawCenteredTextWithShadow(this.textRenderer, text, x + w / 2, y + 6, active ? 0xFFFFFF : 0xAAAAAA);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (waitingForBind != -1) return true;

        int x = (this.width - WIN_W) / 2;
        int y = (this.height - WIN_H) / 2;

        // Вкладки
        if (inRect(mouseX, mouseY, x + 100, y + 5, 80, 20)) { currentTab = 0; return true; }
        if (inRect(mouseX, mouseY, x + 190, y + 5, 80, 20)) { currentTab = 1; return true; }
        if (inRect(mouseX, mouseY, x + 280, y + 5, 80, 20)) { currentTab = 2; return true; }

        // Если это не HUD-вкладка и клик вне окна — игнорируем
        if (currentTab != 1 && !inRect(mouseX, mouseY, x, y, WIN_W, WIN_H)) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        if (currentTab == 0) {
            String[] cats = {"Бой", "Движение", "Визуал", "Разное"};
            for (int i = 0; i < cats.length; i++) {
                if (inRect(mouseX, mouseY, x, y + 40 + i * 20, 120, 18)) {
                    currentCategory = i;
                    isKillAuraSettingsOpen = false;
                    isScaffoldSettingsOpen = false;
                    isTotemSettingsOpen = false;
                    isEspSettingsOpen = false;
                    isTargetEspSettingsOpen = false;
                    isChestEspSettingsOpen = false;
                    isXraySettingsOpen = false;
                    return true;
                }
            }

            int modX = x + 130;
            int modX2 = x + 360;
            int modY = y + 40;

            // Закрытие подменю кнопкой "Назад"
            if ((isKillAuraSettingsOpen || isScaffoldSettingsOpen || isTotemSettingsOpen || isEspSettingsOpen || isTargetEspSettingsOpen || isChestEspSettingsOpen || isXraySettingsOpen)
                    && inRect(mouseX, mouseY, modX + 160, modY + 10, 60, 15)) {
                isKillAuraSettingsOpen = false;
                isScaffoldSettingsOpen = false;
                isTotemSettingsOpen = false;
                isEspSettingsOpen = false;
                isTargetEspSettingsOpen = false;
                isChestEspSettingsOpen = false;
                isXraySettingsOpen = false;
                return true;
            }

            if (isKillAuraSettingsOpen) {
                if (clickMinus(mouseX, mouseY, modX + 10, modY + 40)) { CheatClient.killAuraRange = Math.max(1.0f, CheatClient.killAuraRange - 0.5f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, modX + 10, modY + 40)) { CheatClient.killAuraRange = Math.min(6.0f, CheatClient.killAuraRange + 0.5f); ConfigManager.save(); return true; }
            } else if (isScaffoldSettingsOpen) {
                if (inRect(mouseX, mouseY, modX + 10, modY + 40, CARD_W, 20)) { CheatClient.scaffoldMode = (CheatClient.scaffoldMode + 1) % 3; ConfigManager.save(); return true; }
            } else if (isTotemSettingsOpen) {
                if (clickMinus(mouseX, mouseY, modX + 10, modY + 40)) { CheatClient.autoTotemHealth = Math.max(1.0f, CheatClient.autoTotemHealth - 1.0f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, modX + 10, modY + 40)) { CheatClient.autoTotemHealth = Math.min(20.0f, CheatClient.autoTotemHealth + 1.0f); ConfigManager.save(); return true; }
            } else if (isEspSettingsOpen) {
                if (inRect(mouseX, mouseY, modX + 10, modY + 40, CARD_W, 20)) { CheatClient.espMode = (CheatClient.espMode + 1) % 2; ConfigManager.save(); return true; }
            } else if (isTargetEspSettingsOpen) {
                if (inRect(mouseX, mouseY, modX + 10, modY + 40, CARD_W, 20)) { CheatClient.targetEspMode = (CheatClient.targetEspMode + 1) % 3; ConfigManager.save(); return true; }
            } else if (isChestEspSettingsOpen) {
                if (clickMinus(mouseX, mouseY, modX + 10, modY + 40)) { CheatClient.chestEspRange = Math.max(8.0f, CheatClient.chestEspRange - 4.0f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, modX + 10, modY + 40)) { CheatClient.chestEspRange = Math.min(64.0f, CheatClient.chestEspRange + 4.0f); ConfigManager.save(); return true; }
            } else if (isXraySettingsOpen) {
                if (clickMinus(mouseX, mouseY, modX + 10, modY + 40)) { CheatClient.xrayRange = Math.max(8.0f, CheatClient.xrayRange - 4.0f); ConfigManager.save(); return true; }
                if (clickPlus(mouseX, mouseY, modX + 10, modY + 40)) { CheatClient.xrayRange = Math.min(64.0f, CheatClient.xrayRange + 4.0f); ConfigManager.save(); return true; }
                int sx = modX + 10;
                int sy = modY + 70;
                if (clickOre(mouseX, mouseY, sx, sy)) { CheatClient.showDiamond = !CheatClient.showDiamond; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, sx + 75, sy)) { CheatClient.showGold = !CheatClient.showGold; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, sx + 150, sy)) { CheatClient.showIron = !CheatClient.showIron; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, sx, sy + 20)) { CheatClient.showCoal = !CheatClient.showCoal; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, sx + 75, sy + 20)) { CheatClient.showRedstone = !CheatClient.showRedstone; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, sx + 150, sy + 20)) { CheatClient.showLapis = !CheatClient.showLapis; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, sx, sy + 40)) { CheatClient.showEmerald = !CheatClient.showEmerald; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, sx + 75, sy + 40)) { CheatClient.showDebris = !CheatClient.showDebris; ConfigManager.save(); return true; }
            } else {
                if (currentCategory == 0) {
                    if (clickCardToggle(mouseX, mouseY, modX, modY)) { CheatClient.killAuraEnabled = !CheatClient.killAuraEnabled; ConfigManager.save(); return true; }
                    if (clickCardGear(mouseX, mouseY, modX, modY)) { isKillAuraSettingsOpen = true; return true; }
                    if (clickCardBind(mouseX, mouseY, modX, modY)) { waitingForBind = 0; return true; }

                    if (clickCardToggle(mouseX, mouseY, modX, modY + 45)) { CheatClient.autoTotemEnabled = !CheatClient.autoTotemEnabled; ConfigManager.save(); return true; }
                    if (clickCardGear(mouseX, mouseY, modX, modY + 45)) { isTotemSettingsOpen = true; return true; }
                    if (clickCardBind(mouseX, mouseY, modX, modY + 45)) { waitingForBind = 2; return true; }
                } else if (currentCategory == 1) {
                    if (clickCardToggle(mouseX, mouseY, modX, modY)) { CheatClient.scaffoldEnabled = !CheatClient.scaffoldEnabled; ConfigManager.save(); return true; }
                    if (clickCardGear(mouseX, mouseY, modX, modY)) { isScaffoldSettingsOpen = true; return true; }
                    if (clickCardBind(mouseX, mouseY, modX, modY)) { waitingForBind = 1; return true; }
                    if (clickCardToggle(mouseX, mouseY, modX, modY + 45)) { CheatClient.autosprintEnabled = !CheatClient.autosprintEnabled; ConfigManager.save(); return true; }
                } else if (currentCategory == 2) {
                    // Левая колонка
                    if (clickCardToggle(mouseX, mouseY, modX, modY)) { CheatClient.espEnabled = !CheatClient.espEnabled; ConfigManager.save(); return true; }
                    if (clickCardGear(mouseX, mouseY, modX, modY)) { isEspSettingsOpen = true; return true; }
                    if (clickCardToggle(mouseX, mouseY, modX, modY + 45)) { CheatClient.playerOutlineEnabled = !CheatClient.playerOutlineEnabled; ConfigManager.save(); return true; }
                    if (clickCardToggle(mouseX, mouseY, modX, modY + 90)) { CheatClient.jumpCircleEnabled = !CheatClient.jumpCircleEnabled; ConfigManager.save(); return true; }
                    if (clickCardToggle(mouseX, mouseY, modX, modY + 135)) { CheatClient.chestEspEnabled = !CheatClient.chestEspEnabled; ConfigManager.save(); return true; }
                    if (clickCardGear(mouseX, mouseY, modX, modY + 135)) { isChestEspSettingsOpen = true; return true; }

                    // Правая колонка
                    if (clickCardToggle(mouseX, mouseY, modX2, modY)) { CheatClient.targetEspEnabled = !CheatClient.targetEspEnabled; ConfigManager.save(); return true; }
                    if (clickCardGear(mouseX, mouseY, modX2, modY)) { isTargetEspSettingsOpen = true; return true; }
                    if (clickCardToggle(mouseX, mouseY, modX2, modY + 45)) { CheatClient.gigaHatEnabled = !CheatClient.gigaHatEnabled; ConfigManager.save(); return true; }
                    if (clickCardToggle(mouseX, mouseY, modX2, modY + 90)) { CheatClient.blockOverlayEnabled = !CheatClient.blockOverlayEnabled; ConfigManager.save(); return true; }
                    if (clickCardToggle(mouseX, mouseY, modX2, modY + 135)) { CheatClient.xrayEnabled = !CheatClient.xrayEnabled; ConfigManager.save(); return true; }
                    if (clickCardGear(mouseX, mouseY, modX2, modY + 135)) { isXraySettingsOpen = true; return true; }
                } else if (currentCategory == 3) {
                    if (inRect(mouseX, mouseY, modX, modY, CARD_W, 40)) {
                        ConfigManager.save();
                        CheatClient.sendNotification("Конфиг успешно сохранен!");
                        return true;
                    }
                }
            }
        } else if (currentTab == 1) {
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
        } else if (currentTab == 2) {
            int modX = x + 130;
            int modX2 = x + 360;
            int modY = y + 40;

            // Левая колонка
            if (clickCardToggle(mouseX, mouseY, modX, modY)) { CheatClient.weatherEnabled = !CheatClient.weatherEnabled; ConfigManager.save(); return true; }
            if (clickCardToggle(mouseX, mouseY, modX, modY + 45)) { CheatClient.fogEnabled = !CheatClient.fogEnabled; ConfigManager.save(); return true; }
            if (clickCardToggle(mouseX, mouseY, modX, modY + 90)) { CheatClient.playerOutlineEnabled = !CheatClient.playerOutlineEnabled; ConfigManager.save(); return true; }
            if (clickCardToggle(mouseX, mouseY, modX, modY + 135)) { CheatClient.noFireEnabled = !CheatClient.noFireEnabled; ConfigManager.save(); return true; }
            if (inRect(mouseX, mouseY, modX, modY + 185, CARD_W, 20)) { CheatClient.worldParticleType = (CheatClient.worldParticleType + 1) % 4; ConfigManager.save(); return true; }

            // Правая колонка
            if (clickCardToggle(mouseX, mouseY, modX2, modY)) { CheatClient.worldParticlesEnabled = !CheatClient.worldParticlesEnabled; ConfigManager.save(); return true; }
            if (clickCardToggle(mouseX, mouseY, modX2, modY + 45)) { CheatClient.viewModelEnabled = !CheatClient.viewModelEnabled; ConfigManager.save(); return true; }
            if (clickCardToggle(mouseX, mouseY, modX2, modY + 90)) { CheatClient.worldSnowEnabled = !CheatClient.worldSnowEnabled; ConfigManager.save(); return true; }
            if (clickCardToggle(mouseX, mouseY, modX2, modY + 135)) { CheatClient.hitSoundEnabled = !CheatClient.hitSoundEnabled; ConfigManager.save(); return true; }

            if (clickMinus(mouseX, mouseY, modX2, modY + 180)) { CheatClient.snowRange = Math.max(5.0f, CheatClient.snowRange - 1.0f); ConfigManager.save(); return true; }
            if (clickPlus(mouseX, mouseY, modX2, modY + 180)) { CheatClient.snowRange = Math.min(50.0f, CheatClient.snowRange + 1.0f); ConfigManager.save(); return true; }

            if (clickMinus(mouseX, mouseY, modX2, modY + 205)) { CheatClient.snowCount = Math.max(20, CheatClient.snowCount - 10); ConfigManager.save(); return true; }
            if (clickPlus(mouseX, mouseY, modX2, modY + 205)) { CheatClient.snowCount = Math.min(500, CheatClient.snowCount + 10); ConfigManager.save(); return true; }

            if (clickMinus(mouseX, mouseY, modX2, modY + 230)) { CheatClient.snowSize = Math.max(0.5f, CheatClient.snowSize - 0.5f); ConfigManager.save(); return true; }
            if (clickPlus(mouseX, mouseY, modX2, modY + 230)) { CheatClient.snowSize = Math.min(5.0f, CheatClient.snowSize + 0.5f); ConfigManager.save(); return true; }

            if (inRect(mouseX, mouseY, modX2, modY + 255, CARD_W, 20)) { CheatClient.hitSoundType = (CheatClient.hitSoundType + 1) % 4; ConfigManager.save(); return true; }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean clickCardToggle(double mx, double my, int x, int y) {
        return inRect(mx, my, x + 185, y + 12, 25, 12);
    }
    private boolean clickCardGear(double mx, double my, int x, int y) {
        return inRect(mx, my, x + 158, y + 12, 15, 15);
    }
    private boolean clickCardBind(double mx, double my, int x, int y) {
        return inRect(mx, my, x + 115, y + 12, 38, 15);
    }
    private boolean clickMinus(double mx, double my, int x, int y) {
        return inRect(mx, my, x + 105, y, 20, 20);
    }
    private boolean clickPlus(double mx, double my, int x, int y) {
        return inRect(mx, my, x + 135, y, 20, 20);
    }
    private boolean clickOre(double mx, double my, int x, int y) {
        return inRect(mx, my, x, y, 70, 16);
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
            if (keyCode == GLFW.GLFW_KEY_W || keyCode == GLFW.GLFW_KEY_A || keyCode == GLFW.GLFW_KEY_S || keyCode == GLFW.GLFW_KEY_D || keyCode == GLFW.GLFW_KEY_SPACE) return true;
            if (waitingForBind == 0) CheatClient.bindKillAura = keyCode;
            else if (waitingForBind == 1) CheatClient.bindScaffold = keyCode;
            else if (waitingForBind == 2) CheatClient.bindAutoTotem = keyCode;
            waitingForBind = -1;
            ConfigManager.save();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
                             }
