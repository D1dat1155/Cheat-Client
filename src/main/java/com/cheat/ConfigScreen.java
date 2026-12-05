package com.cheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {

    public ConfigScreen() {
        super(Text.literal("Cheat Client"));
    }

    // ПОЛНОСТЬЮ ОТКЛЮЧАЕМ СТАНДАРТНЫЙ ФОН С БЛЮРОМ
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Ничего не делаем. Это ключевой момент для обхода блюра.
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // 1. Рисуем СВОЁ затемнение (полупрозрачный чёрный цвет, 0x80000000)
        context.fill(0, 0, this.width, this.height, 0x80000000);

        // 2. Рисуем своё меню
        int width = 400;
        int height = 250;
        int x = (this.width - width) / 2;
        int y = (this.height - height) / 2;

        // Фон меню
        context.fill(x, y, x + width, y + height, 0xFF151515);
        context.drawBorder(x, y, width, height, 0xFF9B30FF);

        // Левая панель
        context.fill(x, y, x + 100, y + height, 0xFF1A1A1A);
        
        // Заголовок и категории
        context.drawTextWithShadow(this.textRenderer, "Cheat Client", x + 10, y + 10, 0xFF9B30FF);
        context.drawTextWithShadow(this.textRenderer, "Render", x + 10, y + 40, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "Movement", x + 10, y + 60, 0xAAAAAA);
        context.drawTextWithShadow(this.textRenderer, "Combat", x + 10, y + 80, 0xAAAAAA);
        context.drawTextWithShadow(this.textRenderer, "Misc", x + 10, y + 100, 0xAAAAAA);

        // Правая панель
        context.drawTextWithShadow(this.textRenderer, "Render Settings", x + 110, y + 10, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "Watermark", x + 120, y + 40, 0xFFFFFF);

        // Переключатель
        int toggleX = x + 310;
        int toggleY = y + 38;
        int toggleWidth = 40;
        int toggleHeight = 14;

        int toggleColor = CheatClient.watermarkEnabled ? 0xFF9B30FF : 0xFF444444;
        context.fill(toggleX, toggleY, toggleX + toggleWidth, toggleY + toggleHeight, toggleColor);
        
        int circleX = CheatClient.watermarkEnabled ? toggleX + toggleWidth - 12 : toggleX + 2;
        context.fill(circleX, toggleY + 2, circleX + 10, toggleY + toggleHeight - 2, 0xFFFFFFFF);

        if (mouseX >= toggleX && mouseX <= toggleX + toggleWidth && mouseY >= toggleY && mouseY <= toggleY + toggleHeight) {
            context.drawTextWithShadow(this.textRenderer, "Watermark", x + 120, y + 40, 0xFFFFAA);
        }

        context.drawTextWithShadow(this.textRenderer, "Нажми R чтобы закрыть", x + 110, y + height - 20, 0x888888);

        // ВАЖНО: мы НЕ вызываем super.render(context, mouseX, mouseY, delta);
        // Это предотвращает вызов стандартного размытия.
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int width = 400;
        int height = 250;
        int x = (this.width - width) / 2;
        int y = (this.height - height) / 2;
        int toggleX = x + 310;
        int toggleY = y + 38;
        int toggleWidth = 40;
        int toggleHeight = 14;

        if (mouseX >= toggleX && mouseX <= toggleX + toggleWidth && mouseY >= toggleY && mouseY <= toggleY + toggleHeight) {
            CheatClient.watermarkEnabled = !CheatClient.watermarkEnabled;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
