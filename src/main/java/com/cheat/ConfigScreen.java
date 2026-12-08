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
    
    private int waitingForBind = -1; 
    private double dragOffsetX = 0, dragOffsetY = 0;
    // (Флаги перетаскивания, как в прошлом коде)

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
            // Добавлена категория "Мир" (Поиск)
            String[] cats = {"Бой", "Движение", "Визуал", "Мир", "Разное"};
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
            
            if (isKillAuraSettingsOpen) { drawSubMenu(context, "Настройки KillAura", modX, modY, mouseX, mouseY); /* ... */ }
            else if (isScaffoldSettingsOpen) { drawSubMenu(context, "Настройки Scaffold", modX, modY, mouseX, mouseY); /* ... */ }
            else if (isTotemSettingsOpen) { drawSubMenu(context, "Настройки Авто-Тотема", modX, modY, mouseX, mouseY); /* ... */ }
            else if (isEspSettingsOpen) { drawSubMenu(context, "Настройки ESP", modX, modY, mouseX, mouseY); /* ... */ }
            else if (isTargetEspSettingsOpen) { drawSubMenu(context, "Настройки Target ESP", modX, modY, mouseX, mouseY); /* ... */ }
            
            // НОВЫЕ ПОДМЕНЮ С ИКОНКАМИ
            else if (isChestEspSettingsOpen) {
                drawSubMenu(context, "Настройки Chest ESP", modX, modY, mouseX, mouseY);
                drawSetting(context, "Дистанция", CheatClient.chestEspRange + "", modX + 10, modY + 40, mouseX, mouseY);
                
                // Рисуем иконки
                drawIcon(context, "Сундук", 0xFF8B4513, modX + 10, modY + 80, mouseX, mouseY); // Сундук
                drawIcon(context, "Бочка", 0xFFCD853F, modX + 80, modY + 80, mouseX, mouseY); // Бочка
                drawIcon(context, "Шалкер", 0xFF800080, modX + 150, modY + 80, mouseX, mouseY); // Шалкер
            } 
            else if (isXraySettingsOpen) {
                drawSubMenu(context, "Настройки X-Ray", modX, modY, mouseX, mouseY);
                drawSetting(context, "Дистанция", CheatClient.xrayRange + "", modX + 10, modY + 40, mouseX, mouseY);
                
                // Сетка руд с иконками
                int startX = modX + 10; int startY = modY + 80;
                drawIcon(context, "Алмаз", 0xFF00FFFF, startX, startY, mouseX, mouseY);
                drawIcon(context, "Золото", 0xFFFFD700, startX + 70, startY, mouseX, mouseY);
                drawIcon(context, "Железо", 0xFFD3D3D3, startX + 140, startY, mouseX, mouseY);
                
                drawIcon(context, "Уголь", 0xFF333333, startX, startY + 30, mouseX, mouseY);
                drawIcon(context, "Редстоун", 0xFFFF0000, startX + 70, startY + 30, mouseX, mouseY);
                drawIcon(context, "Лазурит", 0xFF0000FF, startX + 140, startY + 30, mouseX, mouseY);
                
                drawIcon(context, "Изумруд", 0xFF00FF00, startX, startY + 60, mouseX, mouseY);
                drawIcon(context, "Обломок", 0xFF8B4513, startX + 70, startY + 60, mouseX, mouseY);
            }
            else {
                if (currentCategory == 0) { // Бой
                    drawCardWithSettings(context, "KillAura", "Атака ближних врагов", modX, modY, CheatClient.killAuraEnabled, mouseX, mouseY, CheatClient.bindKillAura);
                    drawCardWithSettings(context, "Авто-Тотем", "Меняет руку на тотем", modX, modY + 45, CheatClient.autoTotemEnabled, mouseX, mouseY, CheatClient.bindAutoTotem);
                } else if (currentCategory == 1) { // Движение
                    drawCardWithSettings(context, "Scaffold", "Ставит блоки под ноги", modX, modY, CheatClient.scaffoldEnabled, mouseX, mouseY, CheatClient.bindScaffold);
                    drawCard(context, "Авто-Спринт", "Всегда бежит", modX, modY + 45, CheatClient.autosprintEnabled, mouseX, mouseY);
                } else if (currentCategory == 2) { // Визуал
                    drawCardWithSettings(context, "ESP", "Подсветка сущностей", modX, modY, CheatClient.espEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                    drawCardWithSettings(context, "Target ESP", "Эффекты на цели", modX, modY + 45, CheatClient.targetEspEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                    drawCard(context, "Обводка игроков", "Белое свечение", modX, modY + 90, CheatClient.playerOutlineEnabled, mouseX, mouseY);
                    drawCard(context, "GigaHat", "Крутая шляпа", modX, modY + 135, CheatClient.gigaHatEnabled, mouseX, mouseY);
                    drawCard(context, "Jump Circle", "Круг при прыжке", modX, modY + 180, CheatClient.jumpCircleEnabled, mouseX, mouseY);
                    drawCard(context, "Block Overlay", "Обводка блока", modX, modY + 225, CheatClient.blockOverlayEnabled, mouseX, mouseY);
                } else if (currentCategory == 3) { // МИР (Поиск)
                    drawCardWithSettings(context, "Chest ESP", "Подсветка контейнеров", modX, modY, CheatClient.chestEspEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                    drawCardWithSettings(context, "X-Ray", "Подсветка руд", modX, modY + 45, CheatClient.xrayEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                } else if (currentCategory == 4) { // Разное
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

        context.drawTextWithShadow(this.textRenderer, "Нажми R чтобы закрыть", x + width - 150, y + height - 15, 0x888888);

        if (waitingForBind != -1) {
            context.fill(0, 0, this.width, this.height, 0xAA000000);
            context.drawCenteredTextWithShadow(this.textRenderer, "Нажми клавишу...", this.width / 2, this.height / 2 - 10, 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer, "ESC - очистить", this.width / 2, this.height / 2 + 10, 0xAAAAAA);
        }
    }

    // Рисуем иконку (квадратик с обводкой)
    private void drawIcon(DrawContext context, String name, int color, int x, int y, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + 50 && mouseY >= y && mouseY <= y + 20;
        boolean active = false;
        
        // Определяем, включена ли иконка
        if (name.equals("Сундук") || name.equals("Бочка") || name.equals("Шалкер")) active = CheatClient.chestEspEnabled;
        else if (name.equals("Алмаз")) active = CheatClient.showDiamond;
        else if (name.equals("Золото")) active = CheatClient.showGold;
        else if (name.equals("Железо")) active = CheatClient.showIron;
        else if (name.equals("Уголь")) active = CheatClient.showCoal;
        else if (name.equals("Редстоун")) active = CheatClient.showRedstone;
        else if (name.equals("Лазурит")) active = CheatClient.showLapis;
        else if (name.equals("Изумруд")) active = CheatClient.showEmerald;
        else if (name.equals("Обломок")) active = CheatClient.showDebris;

        context.fill(x, y, x + 50, y + 20, hover ? 0xFF444444 : 0xFF222222);
        if (active) context.drawBorder(x, y, 50, 20, 0xFF00FF00);
        else context.drawBorder(x, y, 50, 20, 0xFF333333);
        
        // Рисуем цветной квадратик внутри
        context.fill(x + 5, y + 5, x + 15, y + 15, color);
        // Текст
        context.drawTextWithShadow(this.textRenderer, name, x + 18, y + 6, active ? 0xFFFFFF : 0x888888);
    }

    // (Остальные методы: drawSubMenu, drawCardWithSettings, drawCard, drawSetting, drawModeButton, drawTabButton, mouseClicked и т.д.)
    // ВАЖНО: Добавь обработку кликов по новым иконкам в mouseClicked!
    // Пример для иконок в X-Ray:
    // if (mouseX >= startX && mouseX <= startX + 50 && mouseY >= startY && mouseY <= startY + 20) { CheatClient.showDiamond = !CheatClient.showDiamond; ConfigManager.save(); return true; }
    // И так далее для каждой иконки.
}
