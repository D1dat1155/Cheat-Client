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
    private boolean isChestEspSettingsOpen = false; // НОВОЕ
    private boolean isXraySettingsOpen = false; // НОВОЕ
    
    // ... (переменные для перетаскивания остаются)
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
            
            // Обработка подменю
            if (isKillAuraSettingsOpen) { drawSubMenu(context, "Настройки KillAura", modX, modY, mouseX, mouseY); }
            else if (isScaffoldSettingsOpen) { drawSubMenu(context, "Настройки Scaffold", modX, modY, mouseX, mouseY); }
            else if (isTotemSettingsOpen) { drawSubMenu(context, "Настройки Авто-Тотема", modX, modY, mouseX, mouseY); }
            else if (isEspSettingsOpen) { drawSubMenu(context, "Настройки ESP", modX, modY, mouseX, mouseY); }
            else if (isTargetEspSettingsOpen) { drawSubMenu(context, "Настройки Target ESP", modX, modY, mouseX, mouseY); }
            
            // НОВЫЕ ПОДМЕНЮ
            else if (isChestEspSettingsOpen) {
                drawSubMenu(context, "Настройки Chest ESP", modX, modY, mouseX, mouseY);
                drawSetting(context, "Дистанция", CheatClient.chestEspRange + "", modX + 10, modY + 40, mouseX, mouseY);
                // Просто рисуем иконки текстом
                context.drawTextWithShadow(this.textRenderer, "Сундуки, Бочки, Шалкеры, Эндер-сундуки", modX + 10, modY + 70, 0xAAAAAA);
            } 
            else if (isXraySettingsOpen) {
                drawSubMenu(context, "Настройки X-Ray", modX, modY, mouseX, mouseY);
                drawSetting(context, "Дистанция", CheatClient.xrayRange + "", modX + 10, modY + 40, mouseX, mouseY);
                
                // Сетка руд (3х3)
                int startX = modX + 10; int startY = modY + 70;
                drawOreToggle(context, "Алмаз", CheatClient.showDiamond, startX, startY, mouseX, mouseY);
                drawOreToggle(context, "Золото", CheatClient.showGold, startX + 80, startY, mouseX, mouseY);
                drawOreToggle(context, "Железо", CheatClient.showIron, startX + 160, startY, mouseX, mouseY);
                
                drawOreToggle(context, "Уголь", CheatClient.showCoal, startX, startY + 20, mouseX, mouseY);
                drawOreToggle(context, "Редстоун", CheatClient.showRedstone, startX + 80, startY + 20, mouseX, mouseY);
                drawOreToggle(context, "Лазурит", CheatClient.showLapis, startX + 160, startY + 20, mouseX, mouseY);
                
                drawOreToggle(context, "Изумруд", CheatClient.showEmerald, startX, startY + 40, mouseX, mouseY);
                drawOreToggle(context, "Обломок", CheatClient.showDebris, startX + 80, startY + 40, mouseX, mouseY);
            }
            else {
                // Главное меню Визуала
                if (currentCategory == 2) { 
                    drawCardWithSettings(context, "ESP", "Подсветка сущностей", modX, modY, CheatClient.espEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                    drawCardWithSettings(context, "Target ESP", "Эффекты на цели", modX, modY + 45, CheatClient.targetEspEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                    drawCard(context, "Обводка игроков", "Белое свечение", modX, modY + 90, CheatClient.playerOutlineEnabled, mouseX, mouseY);
                    drawCard(context, "GigaHat", "Крутая шляпа", modX, modY + 135, CheatClient.gigaHatEnabled, mouseX, mouseY);
                    drawCard(context, "Jump Circle", "Круг при прыжке", modX, modY + 180, CheatClient.jumpCircleEnabled, mouseX, mouseY);
                    drawCard(context, "Block Overlay", "Обводка блока", modX, modY + 225, CheatClient.blockOverlayEnabled, mouseX, mouseY);
                    
                    // НОВЫЕ КАРТОЧКИ
                    drawCard(context, "Chest ESP", "Подсветка контейнеров", modX + 270, modY, CheatClient.chestEspEnabled, mouseX, mouseY);
                    drawCard(context, "X-Ray", "Подсветка руд", modX + 270, modY + 45, CheatClient.xrayEnabled, mouseX, mouseY);
                }
                // ... (другие категории)
            }
        } else if (currentTab == 1) {
            // HUD EDITOR (Оставляем как было)
        } else if (currentTab == 2) {
            // ГРАФИКА (Оставляем как было)
        }

        // ... (остальной код отрисовки кнопок и waitingForBind)
    }

    private void drawOreToggle(DrawContext context, String name, boolean state, int x, int y, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + 75 && mouseY >= y && mouseY <= y + 16;
        context.fill(x, y, x + 75, y + 16, hover ? 0xFF333333 : 0xFF1C1C1C);
        if (state) context.drawBorder(x, y, 75, 16, 0xFF00FF00);
        context.drawTextWithShadow(this.textRenderer, name, x + 5, y + 4, state ? 0xFFFFFF : 0xAAAAAA);
    }

    // (Обработка кликов в mouseClicked)
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (waitingForBind != -1) return true; 
        int x = (this.width - 600) / 2; int y = (this.height - 350) / 2;

        // Вкладки...

        if (currentTab == 0) {
            // Категории...

            int modX = x + 130; int modY = y + 40;

            if (isChestEspSettingsOpen) {
                if (mouseX >= modX + 200 && mouseX <= modX + 260 && mouseY >= modY + 10 && mouseY <= modY + 25) { isChestEspSettingsOpen = false; return true; }
                // Дистанция
                if (mouseX >= modX + 120 && mouseX <= modX + 140 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.chestEspRange = Math.max(8.0f, CheatClient.chestEspRange - 4.0f); ConfigManager.save(); return true; }
                if (mouseX >= modX + 150 && mouseX <= modX + 170 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.chestEspRange = Math.min(64.0f, CheatClient.chestEspRange + 4.0f); ConfigManager.save(); return true; }
            } 
            else if (isXraySettingsOpen) {
                if (mouseX >= modX + 200 && mouseX <= modX + 260 && mouseY >= modY + 10 && mouseY <= modY + 25) { isXraySettingsOpen = false; return true; }
                // Дистанция
                if (mouseX >= modX + 120 && mouseX <= modX + 140 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.xrayRange = Math.max(8.0f, CheatClient.xrayRange - 4.0f); ConfigManager.save(); return true; }
                if (mouseX >= modX + 150 && mouseX <= modX + 170 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.xrayRange = Math.min(64.0f, CheatClient.xrayRange + 4.0f); ConfigManager.save(); return true; }

                // Клики по рудам
                int startX = modX + 10; int startY = modY + 70;
                if (clickOre(mouseX, mouseY, startX, startY)) { CheatClient.showDiamond = !CheatClient.showDiamond; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, startX + 80, startY)) { CheatClient.showGold = !CheatClient.showGold; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, startX + 160, startY)) { CheatClient.showIron = !CheatClient.showIron; ConfigManager.save(); return true; }
                
                if (clickOre(mouseX, mouseY, startX, startY + 20)) { CheatClient.showCoal = !CheatClient.showCoal; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, startX + 80, startY + 20)) { CheatClient.showRedstone = !CheatClient.showRedstone; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, startX + 160, startY + 20)) { CheatClient.showLapis = !CheatClient.showLapis; ConfigManager.save(); return true; }
                
                if (clickOre(mouseX, mouseY, startX, startY + 40)) { CheatClient.showEmerald = !CheatClient.showEmerald; ConfigManager.save(); return true; }
                if (clickOre(mouseX, mouseY, startX + 80, startY + 40)) { CheatClient.showDebris = !CheatClient.showDebris; ConfigManager.save(); return true; }
            }
            else {
                // Главное меню
                if (currentCategory == 2) {
                    // ... (твои старые клики для ESP/TargetEsp)

                    // Клик по кнопке настроек Chest ESP
                    if (mouseX >= modX + 270 + 200 && mouseX <= modX + 270 + 215 && mouseY >= modY + 12 && mouseY <= modY + 27) { isChestEspSettingsOpen = true; return true; }
                    if (mouseX >= modX + 270 + 200 && mouseX <= modX + 270 + 215 && mouseY >= modY + 57 && mouseY <= modY + 72) { isXraySettingsOpen = true; return true; }
                    
                    // Тумблеры новых модулей
                    if (mouseX >= modX + 270 + 225 && mouseX <= modX + 270 + 255 && mouseY >= modY + 12 && mouseY <= modY + 24) { CheatClient.chestEspEnabled = !CheatClient.chestEspEnabled; ConfigManager.save(); return true; }
                    if (mouseX >= modX + 270 + 225 && mouseX <= modX + 270 + 255 && mouseY >= modY + 57 && mouseY <= modY + 69) { CheatClient.xrayEnabled = !CheatClient.xrayEnabled; ConfigManager.save(); return true; }
                }
            }
            // ...
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean clickOre(double mx, double my, int x, int y) {
        return mx >= x && mx <= x + 75 && my >= y && my <= y + 16;
    }
}
