package com.cheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class ConfigScreen extends Screen {

    public ConfigScreen() {
        super(Text.literal("Cheat Client"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Затемняем задний фон игры
        this.renderBackground(context, mouseX, mouseY, delta);

        int width = 400;
        int height = 250;
        int x = (this.width - width) / 2;
        int y = (this.height - height) / 2;

        // Главный фон меню (темно-серый, полупрозрачный)
        context.fill(x, y, x + width, y + height, 0xE6151515);
        // Обводка меню (фиолетовая)
        context.drawBorder(x, y, width, height, 0xFF9B30FF);

        // Левая панель (Категории)
        context.fill(x, y, x + 100, y + height, 0xFF1A1A1A);
        
        // Заголовок
        context.drawTextWithShadow(this.textRenderer, "Cheat Client", x + 10, y + 10, 0xFF9B30FF);
        
        // Категории (имитация)
        context.drawTextWithShadow(this.textRenderer, "Render", x + 10, y + 40, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "Movement", x + 10, y + 60, 0xAAAAAA);
        context.drawTextWithShadow(this.textRenderer, "Combat", x + 10, y + 80, 0xAAAAAA);
        context.drawTextWithShadow(this.textRenderer, "Misc", x + 10, y + 100, 0xAAAAAA);

        // Правая панель (Настройки)
        context.drawTextWithShadow(this.textRenderer, "Render Settings", x + 110, y + 10, 0xFFFFFF);
        
        // Название модуля
        context.drawTextWithShadow(this.textRenderer, "Watermark", x + 120, y + 40, 0xFFFFFF);

        // Отрисовка кастомного переключателя (Toggle Button)
        int toggleX = x + 310;
        int toggleY = y + 38;
        int toggleWidth = 40;
        int toggleHeight = 14;

        // Фон переключателя (красный если выкл, фиолетовый если вкл)
        int toggleColor = CheatClient.watermarkEnabled ? 0xFF9B30FF : 0xFF444444;
        context.fill(toggleX, toggleY, toggleX + toggleWidth, toggleY + toggleHeight, toggleColor);
        
        // Кружочек внутри переключателя
        int circleX = CheatClient.watermarkEnabled ? toggleX + toggleWidth - 12 : toggleX + 2;
        context.fill(circleX, toggleY + 2, circleX + 10, toggleY + toggleHeight - 2, 0xFFFFFFFF);

        // Обработка клика по переключателю
        if (mouseX >= toggleX && mouseX <= toggleX + toggleWidth && mouseY >= toggleY && mouseY <= toggleY + toggleHeight) {
            // При наведении делаем текст ярче
            context.drawTextWithShadow(this.textRenderer, "Watermark", x + 120, y + 40, 0xFFFFAA);
        }

        // Подсказка внизу
        context.drawTextWithShadow(this.textRenderer, "Нажми R чтобы закрыть", x + 110, y + height - 20, 0x888888);

        super.render(context, mouseX, mouseY, delta);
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

        // Если кликнули по переключателю водяного знака
        if (mouseX >= toggleX && mouseX <= toggleX + toggleWidth && mouseY >= toggleY && mouseY <= toggleY + toggleHeight) {
            CheatClient.watermarkEnabled = !CheatClient.watermarkEnabled;
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false; // Игра не ставится на паузу при открытом меню
    }
}
