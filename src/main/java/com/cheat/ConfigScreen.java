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
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;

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
                if (currentCategory == 0) { // Бой
                    drawCardWithSettings(context, "KillAura", "Атака ближних врагов", modX, modY, CheatClient.killAuraEnabled, mouseX, mouseY, CheatClient.bindKillAura);
                    drawCardWithSettings(context, "Авто-Тотем", "Меняет руку на тотем", modX, modY + 45, CheatClient.autoTotemEnabled, mouseX, mouseY, CheatClient.bindAutoTotem);
                } else if (currentCategory == 1) { // Движение
                    drawCardWithSettings(context, "Scaffold", "Ставит блоки под ноги", modX, modY, CheatClient.scaffoldEnabled, mouseX, mouseY, CheatClient.bindScaffold);
                    drawCard(context, "Авто-Спринт", "Всегда бежит", modX, modY + 45, CheatClient.autosprintEnabled, mouseX, mouseY);
                } else if (currentCategory == 2) { // Визуал (2 КОЛОНКИ)
                    drawCardWithSettings(context, "ESP", "Подсветка сущностей", modX, modY, CheatClient.espEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                    drawCardWithSettings(context, "Target ESP", "Эффекты на цели", modX + 270, modY, CheatClient.targetEspEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                    
                    drawCard(context, "Обводка игроков", "Белое свечение", modX, modY + 45, CheatClient.playerOutlineEnabled, mouseX, mouseY);
                    drawCard(context, "GigaHat", "Крутая шляпа", modX + 270, modY + 45, CheatClient.gigaHatEnabled, mouseX, mouseY);
                    
                    drawCard(context, "Jump Circle", "Круг при прыжке", modX, modY + 90, CheatClient.jumpCircleEnabled, mouseX, mouseY);
                    drawCard(context, "Block Overlay", "Обводка блока", modX + 270, modY + 90, CheatClient.blockOverlayEnabled, mouseX, mouseY);

                    drawCardWithSettings(context, "Chest ESP", "Подсветка контейнеров", modX, modY + 135, CheatClient.chestEspEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                    drawCardWithSettings(context, "X-Ray", "Подсветка руд", modX + 270, modY + 135, CheatClient.xrayEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                } else if (currentCategory == 3) { // Разное
                    boolean hover = mouseX >= modX && mouseX <= modX + 260 && mouseY >= modY && mouseY <= modY + 40;
                    context.fill(modX, modY, modX + 260, modY + 40, hover ? 0xFF252525 : 0xFF1C1C1C);
                    context.drawBorder(modX, modY, 260, 40, 0xFF9B30FF);
                    context.drawCenteredTextWithShadow(this.textRenderer, "СОХРАНИТЬ КОНФИГ", modX + 130, modY + 15, 0xFFFFFF);
                }
            }
        } else if (currentTab == 1) {
            // HUD EDITOR (Оставляем как было)
        } else if (currentTab == 2) {
            // ГРАФИКА (Оставляем как было)
        }

        // ... (отрисовка waitingForBind)
    }

    // ... (все вспомогательные методы: drawOreToggle, drawSubMenu, drawCardWithSettings и т.д.)
    // ВАЖНО: В mouseClicked добавь обработку новых кнопок.
}
