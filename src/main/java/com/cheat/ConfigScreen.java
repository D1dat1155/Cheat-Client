package com.cheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {

    private int currentCategory = 2; // Открываем на Combat
    private final String[] categories = {"Render", "Movement", "Combat", "Misc", "Player", "Keybinds", "Active", "ESP"};
    
    private boolean isDraggingTargetHud = false;
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;

    public ConfigScreen() {
        super(Text.literal("Cheat Client"));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x80000000);

        int width = 400;
        int height = 250;
        int x = (this.width - width) / 2;
        int y = (this.height - height) / 2;

        context.fill(x, y, x + width, y + height, 0xFF151515);
        context.drawBorder(x, y, width, height, 0xFF9B30FF);
        context.fill(x, y, x + 100, y + height, 0xFF1A1A1A);
        context.drawTextWithShadow(this.textRenderer, "Cheat Client", x + 10, y + 10, 0xFF9B30FF);

        // Категории
        for (int i = 0; i < categories.length; i++) {
            int catY = y + 25 + (i * 16);
            boolean isHovered = mouseX >= x && mouseX <= x + 100 && mouseY >= catY && mouseY <= catY + 16;
            boolean isSelected = (currentCategory == i);

            if (isSelected) {
                context.fill(x, catY, x + 100, catY + 16, 0x30FFFFFF);
                context.fill(x, catY, x + 2, catY + 16, 0xFF9B30FF);
            } else if (isHovered) {
                context.fill(x, catY, x + 100, catY + 16, 0x15FFFFFF);
            }

            int textColor = isSelected ? 0xFF9B30FF : (isHovered ? 0xFFFFFF : 0xAAAAAA);
            context.drawTextWithShadow(this.textRenderer, categories[i], x + 10, catY + 4, textColor);
        }

        context.drawTextWithShadow(this.textRenderer, categories[currentCategory] + " Settings", x + 110, y + 10, 0xFFFFFF);

        // Контент
        if (currentCategory == 0) { // Render
            drawToggle(context, "Watermark", x + 120, y + 40, x + 310, y + 38, CheatClient.watermarkEnabled, mouseX, mouseY);
            drawToggle(context, "Target HUD", x + 120, y + 60, x + 310, y + 58, CheatClient.targetHudEnabled, mouseX, mouseY);
        } else if (currentCategory == 1) { // Movement
            drawToggle(context, "Autosprint", x + 120, y + 40, x + 310, y + 38, CheatClient.autosprintEnabled, mouseX, mouseY);
        } else if (currentCategory == 2) { // Combat
            // Кнопка [1] KillAura
            int btnX = x + 120;
            int btnY = y + 40;
            boolean hover = mouseX >= btnX && mouseX <= btnX + 200 && mouseY >= btnY && mouseY <= btnY + 20;
            context.fill(btnX, btnY, btnX + 200, btnY + 20, hover ? 0xFF9B30FF : 0xFF333333);
            context.drawTextWithShadow(this.textRenderer, "1. Настройки KillAura", btnX + 5, btnY + 6, 0xFFFFFF);

            // Отображение текущих значений
            context.drawTextWithShadow(this.textRenderer, "Range: " + CheatClient.killAuraRange + " | CPS: " + CheatClient.killAuraCps, btnX, btnY + 30, 0xAAAAAA);

            // Переключатель KillAura
            drawToggle(context, "KillAura", x + 120, y + 80, x + 310, y + 78, CheatClient.killAuraEnabled, mouseX, mouseY);
        }

        context.drawTextWithShadow(this.textRenderer, "Нажми R чтобы закрыть", x + 110, y + height - 20, 0x888888);
        
        // ... (Dummy Target HUD остается)
    }

    // ... (методы drawToggle, mouseClicked, mouseReleased, mouseDragged остаются, но нужно добавить обработку кнопки [1])
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = (this.width - 400) / 2;
        int y = (this.height - 250) / 2;

        // Клики по категориям
        for (int i = 0; i < categories.length; i++) {
            int catY = y + 25 + (i * 16);
            if (mouseX >= x && mouseX <= x + 100 && mouseY >= catY && mouseY <= catY + 16) {
                currentCategory = i;
                return true;
            }
        }

        // Обработка кнопки [1] KillAura
        if (currentCategory == 2) {
            if (mouseX >= x + 120 && mouseX <= x + 320 && mouseY >= y + 40 && mouseY <= y + 60) {
                // Здесь можно открыть подменю, а пока просто переключаем
                CheatClient.killAuraEnabled = !CheatClient.killAuraEnabled;
                return true;
            }
            // Переключатель KillAura
            if (mouseX >= x + 310 && mouseX <= x + 350 && mouseY >= y + 78 && mouseY <= y + 92) {
                CheatClient.killAuraEnabled = !CheatClient.killAuraEnabled;
                return true;
            }
        }

        // ... (остальная логика кликов)
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
