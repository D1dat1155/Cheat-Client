package com.cheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ConfigScreen extends Screen {

    private int currentTab = 0; // 0 - Модули, 1 - HUD Редактор
    private int currentCategory = 0; // 0 - Combat, 1 - Movement, 2 - Render, 3 - Misc
    
    // Перетаскивание в меню
    private boolean isDraggingWatermark = false;
    private boolean isDraggingTargetHud = false;
    private boolean isDraggingActive = false;
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;

    public ConfigScreen() {
        super(Text.literal("D1dat Client"));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Полупрозрачный темный фон
        context.fill(0, 0, this.width, this.height, 0xB0101010);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        
        int width = 600;
        int height = 350;
        int x = (this.width - width) / 2;
        int y = (this.height - height) / 2;

        // Главное окно (как на фото, темно-серое с обводкой)
        context.fill(x, y, x + width, y + height, 0xF0181818);
        context.drawBorder(x, y, width, height, 0xFF3A3A3A);

        // Верхняя панель с вкладками
        context.fill(x, y, x + width, y + 30, 0xFF202020);
        context.drawTextWithShadow(this.textRenderer, "D1dat Client", x + 10, y + 10, 0xFF9B30FF);
        
        // Кнопки вкладок
        drawTabButton(context, "Modules", x + 100, y + 5, 80, 20, currentTab == 0, mouseX, mouseY);
        drawTabButton(context, "HUD Editor", x + 190, y + 5, 80, 20, currentTab == 1, mouseX, mouseY);

        if (currentTab == 0) {
            // --- ВКЛАДКА МОДУЛЕЙ ---
            // Левая панель категорий
            context.fill(x, y + 30, x + 120, y + height, 0xFF151515);
            String[] cats = {"Combat", "Movement", "Render", "Misc"};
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

            // Правая панель с модулями
            int modX = x + 130;
            int modY = y + 40;
            
            if (currentCategory == 0) { // Combat
                drawCard(context, "KillAura", "Attacks nearby enemies", modX, modY, 260, 40, CheatClient.killAuraEnabled, mouseX, mouseY);
                drawCard(context, "AutoTotem", "Swaps offhand to totem", modX, modY + 45, 260, 40, CheatClient.autoTotemEnabled, mouseX, mouseY);
            } else if (currentCategory == 1) { // Movement
                drawCard(context, "Scaffold", "Places blocks under you", modX, modY, 260, 40, CheatClient.scaffoldEnabled, mouseX, mouseY);
                drawCard(context, "AutoSprint", "Automatically sprints", modX, modY + 45, 260, 40, CheatClient.autosprintEnabled, mouseX, mouseY);
            } else if (currentCategory == 2) { // Render
                drawCard(context, "ESP", "Highlights entities", modX, modY, 260, 40, CheatClient.espEnabled, mouseX, mouseY);
                drawCard(context, "GigaHat", "Shows a cool hat", modX, modY + 45, 260, 40, CheatClient.gigaHatEnabled, mouseX, mouseY);
                drawCard(context, "Jump Circle", "Circle on jump", modX, modY + 90, 260, 40, CheatClient.jumpCircleEnabled, mouseX, mouseY);
                drawCard(context, "Block Overlay", "Outlines block", modX, modY + 135, 260, 40, CheatClient.blockOverlayEnabled, mouseX, mouseY);
            }

        } else if (currentTab == 1) {
            // --- ВКЛАДКА HUD EDITOR ---
            // Здесь мы рисуем то же самое, что и на экране, но для перетаскивания
            context.drawTextWithShadow(this.textRenderer, "Drag elements to move them", x + 20, y + 40, 0xAAAAAA);

            // Рисуем вотермарку (для перетаскивания)
            if (CheatClient.watermarkEnabled) {
                int w = 100;
                int h = 14;
                context.fill(CheatClient.watermarkX, CheatClient.watermarkY, CheatClient.watermarkX + w, CheatClient.watermarkY + h, 0x80000000);
                context.drawTextWithShadow(this.textRenderer, "D1dat Client", CheatClient.watermarkX + 5, CheatClient.watermarkY + 3, 0xFF9B30FF);
            }
            
            // Рисуем Target HUD (для перетаскивания)
            if (CheatClient.targetHudEnabled) {
                int w = 120; int h = 40;
                context.fill(CheatClient.targetHudX, CheatClient.targetHudY, CheatClient.targetHudX + w, CheatClient.targetHudY + h, 0x90151515);
                context.drawBorder(CheatClient.targetHudX, CheatClient.targetHudY, w, h, 0xFF9B30FF);
                context.drawTextWithShadow(this.textRenderer, "Target HUD", CheatClient.targetHudX + 10, CheatClient.targetHudY + 10, 0xFFFFFF);
            }

            // Рисуем Active Modules (для перетаскивания)
            int ay = CheatClient.activeModulesY;
            context.drawTextWithShadow(this.textRenderer, "Active:", CheatClient.activeModulesX, ay - 12, 0xFF9B30FF);
            context.drawTextWithShadow(this.textRenderer, "> KillAura", CheatClient.activeModulesX, ay, 0xFFFFFF);
            context.drawTextWithShadow(this.textRenderer, "> Scaffold", CheatClient.activeModulesX, ay + 10, 0xFFFFFF);
            context.drawTextWithShadow(this.textRenderer, "> ESP", CheatClient.activeModulesX, ay + 20, 0xFFFFFF);
        }

        context.drawTextWithShadow(this.textRenderer, "Press R to close", x + width - 100, y + height - 15, 0x888888);
    }

    private void drawTabButton(DrawContext context, String text, int x, int y, int w, int h, boolean active, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        if (active) {
            context.fill(x, y, x + w, y + h, 0xFF9B30FF);
        } else if (hover) {
            context.fill(x, y, x + w, y + h, 0xFF333333);
        }
        context.drawCenteredTextWithShadow(this.textRenderer, text, x + w / 2, y + 6, active ? 0xFFFFFF : 0xAAAAAA);
    }

    private void drawCard(DrawContext context, String title, String desc, int x, int y, int w, int h, boolean enabled, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        context.fill(x, y, x + w, y + h, hover ? 0xFF252525 : 0xFF1C1C1C);
        if (enabled) context.drawBorder(x, y, w, h, 0xFF9B30FF);
        else context.drawBorder(x, y, w, h, 0xFF333333);

        context.drawTextWithShadow(this.textRenderer, title, x + 10, y + 8, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, desc, x + 10, y + 22, 0x888888);

        // Тумблер включения
        int toggleX = x + w - 35;
        int toggleY = y + 12;
        context.fill(toggleX, toggleY, toggleX + 25, toggleY + 12, enabled ? 0xFF9B30FF : 0xFF444444);
        int circleX = enabled ? toggleX + 14 : toggleX + 2;
        context.fill(circleX, toggleY + 2, circleX + 8, toggleY + 10, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = (this.width - 600) / 2;
        int y = (this.height - 350) / 2;

        // Вкладки
        if (mouseX >= x + 100 && mouseX <= x + 180 && mouseY >= y + 5 && mouseY <= y + 25) { currentTab = 0; return true; }
        if (mouseX >= x + 190 && mouseX <= x + 270 && mouseY >= y + 5 && mouseY <= y + 25) { currentTab = 1; return true; }

        if (currentTab == 0) {
            // Выбор категории
            String[] cats = {"Combat", "Movement", "Render", "Misc"};
            for (int i = 0; i < cats.length; i++) {
                int catY = y + 40 + (i * 20);
                if (mouseX >= x && mouseX <= x + 120 && mouseY >= catY && mouseY <= catY + 18) {
                    currentCategory = i;
                    return true;
                }
            }

            // Клики по карточкам (тумблеры)
            int modX = x + 130;
            int modY = y + 40;
            if (currentCategory == 0) {
                if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 12 && mouseY <= modY + 24) { CheatClient.killAuraEnabled = !CheatClient.killAuraEnabled; return true; }
                if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 57 && mouseY <= modY + 69) { CheatClient.autoTotemEnabled = !CheatClient.autoTotemEnabled; return true; }
            } else if (currentCategory == 1) {
                if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 12 && mouseY <= modY + 24) { CheatClient.scaffoldEnabled = !CheatClient.scaffoldEnabled; return true; }
                if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 57 && mouseY <= modY + 69) { CheatClient.autosprintEnabled = !CheatClient.autosprintEnabled; return true; }
            } else if (currentCategory == 2) {
                if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 12 && mouseY <= modY + 24) { CheatClient.espEnabled = !CheatClient.espEnabled; return true; }
                if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 57 && mouseY <= modY + 69) { CheatClient.gigaHatEnabled = !CheatClient.gigaHatEnabled; return true; }
                if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 102 && mouseY <= modY + 114) { CheatClient.jumpCircleEnabled = !CheatClient.jumpCircleEnabled; return true; }
                if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 147 && mouseY <= modY + 159) { CheatClient.blockOverlayEnabled = !CheatClient.blockOverlayEnabled; return true; }
            }
        } else if (currentTab == 1) {
            // Логика перетаскивания элементов
            if (mouseX >= CheatClient.watermarkX && mouseX <= CheatClient.watermarkX + 100 && mouseY >= CheatClient.watermarkY && mouseY <= CheatClient.watermarkY + 14) {
                isDraggingWatermark = true; dragOffsetX = mouseX - CheatClient.watermarkX; dragOffsetY = mouseY - CheatClient.watermarkY; return true;
            }
            if (mouseX >= CheatClient.targetHudX && mouseX <= CheatClient.targetHudX + 120 && mouseY >= CheatClient.targetHudY && mouseY <= CheatClient.targetHudY + 40) {
                isDraggingTargetHud = true; dragOffsetX = mouseX - CheatClient.targetHudX; dragOffsetY = mouseY - CheatClient.targetHudY; return true;
            }
            if (mouseX >= CheatClient.activeModulesX && mouseX <= CheatClient.activeModulesX + 80 && mouseY >= CheatClient.activeModulesY - 12 && mouseY <= CheatClient.activeModulesY + 30) {
                isDraggingActive = true; dragOffsetX = mouseX - CheatClient.activeModulesX; dragOffsetY = mouseY - CheatClient.activeModulesY; return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (isDraggingWatermark) {
            CheatClient.watermarkX = (int) (mouseX - dragOffsetX);
            CheatClient.watermarkY = (int) (mouseY - dragOffsetY);
            return true;
        }
        if (isDraggingTargetHud) {
            CheatClient.targetHudX = (int) (mouseX - dragOffsetX);
            CheatClient.targetHudY = (int) (mouseY - dragOffsetY);
            return true;
        }
        if (isDraggingActive) {
            CheatClient.activeModulesX = (int) (mouseX - dragOffsetX);
            CheatClient.activeModulesY = (int) (mouseY - dragOffsetY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            isDraggingWatermark = false;
            isDraggingTargetHud = false;
            isDraggingActive = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() { return false; }
}
