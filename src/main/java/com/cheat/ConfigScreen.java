package com.cheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {

    // 0: Render, 1: Movement, 2: Combat, 3: Misc, 4: Player
    private int currentCategory = 0; 
    private final String[] categories = {"Render", "Movement", "Combat", "Misc", "Player"};

    public ConfigScreen() {
        super(Text.literal("Cheat Client"));
    }

    // Отключаем блюр
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Затемнение фона
        context.fill(0, 0, this.width, this.height, 0x80000000);

        int width = 400;
        int height = 250;
        int x = (this.width - width) / 2;
        int y = (this.height - height) / 2;

        // Главный фон и обводка
        context.fill(x, y, x + width, y + height, 0xFF151515);
        context.drawBorder(x, y, width, height, 0xFF9B30FF);

        // Левая панель
        context.fill(x, y, x + 100, y + height, 0xFF1A1A1A);
        context.drawTextWithShadow(this.textRenderer, "Cheat Client", x + 10, y + 10, 0xFF9B30FF);

        // Рисуем кастомные кнопки категорий
        for (int i = 0; i < categories.length; i++) {
            int catY = y + 40 + (i * 20);
            boolean isHovered = mouseX >= x && mouseX <= x + 100 && mouseY >= catY && mouseY <= catY + 18;
            boolean isSelected = (currentCategory == i);

            // Фон кнопки при наведении или выборе
            if (isSelected) {
                context.fill(x, catY, x + 100, catY + 18, 0x30FFFFFF); // Легкая подсветка
                context.fill(x, catY, x + 2, catY + 18, 0xFF9B30FF); // Фиолетовая полоска слева
            } else if (isHovered) {
                context.fill(x, catY, x + 100, catY + 18, 0x15FFFFFF);
            }

            // Текст категории
            int textColor = isSelected ? 0xFF9B30FF : (isHovered ? 0xFFFFFF : 0xAAAAAA);
            context.drawTextWithShadow(this.textRenderer, categories[i], x + 10, catY + 5, textColor);
        }

        // Правая панель (Контент)
        context.drawTextWithShadow(this.textRenderer, categories[currentCategory] + " Settings", x + 110, y + 10, 0xFFFFFF);

        // Отрисовка модулей в зависимости от вкладки
        if (currentCategory == 0) { // Render
            drawToggle(context, "Watermark", x + 120, y + 40, x + 310, y + 38, CheatClient.watermarkEnabled, mouseX, mouseY);
        } else if (currentCategory == 1) { // Movement
            drawToggle(context, "Autosprint", x + 120, y + 40, x + 310, y + 38, CheatClient.autosprintEnabled, mouseX, mouseY);
        } else {
            context.drawTextWithShadow(this.textRenderer, "В разработке...", x + 120, y + 40, 0x888888);
        }

        context.drawTextWithShadow(this.textRenderer, "Нажми R чтобы закрыть", x + 110, y + height - 20, 0x888888);

        // НЕ ВЫЗЫВАЕМ super.render() чтобы не было блюра!
    }

    // Вспомогательный метод для отрисовки кастомного переключателя
    private void drawToggle(DrawContext context, String name, int textX, int textY, int toggleX, int toggleY, boolean state, int mouseX, int mouseY) {
        int toggleWidth = 40;
        int toggleHeight = 14;

        // Название модуля (подсвечивается при наведении на переключатель)
        boolean isHovered = mouseX >= toggleX && mouseX <= toggleX + toggleWidth && mouseY >= toggleY && mouseY <= toggleY + toggleHeight;
        context.drawTextWithShadow(this.textRenderer, name, textX, textY, isHovered ? 0xFFFFAA : 0xFFFFFF);

        // Фон переключателя
        int toggleColor = state ? 0xFF9B30FF : 0xFF444444;
        context.fill(toggleX, toggleY, toggleX + toggleWidth, toggleY + toggleHeight, toggleColor);
        
        // Кружочек
        int circleX = state ? toggleX + toggleWidth - 12 : toggleX + 2;
        context.fill(circleX, toggleY + 2, circleX + 10, toggleY + toggleHeight - 2, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int width = 400;
        int height = 250;
        int x = (this.width - width) / 2;
        int y = (this.height - height) / 2;

        // Обработка кликов по левой панели (категории)
        for (int i = 0; i < categories.length; i++) {
            int catY = y + 40 + (i * 20);
            if (mouseX >= x && mouseX <= x + 100 && mouseY >= catY && mouseY <= catY + 18) {
                currentCategory = i;
                return true;
            }
        }

        // Обработка кликов по правой панели (модули)
        int toggleX = x + 310;
        int toggleY = y + 38;
        int toggleWidth = 40;
        int toggleHeight = 14;

        if (mouseX >= toggleX && mouseX <= toggleX + toggleWidth && mouseY >= toggleY && mouseY <= toggleY + toggleHeight) {
            if (currentCategory == 0) { // Render
                CheatClient.watermarkEnabled = !CheatClient.watermarkEnabled;
            } else if (currentCategory == 1) { // Movement
                CheatClient.autosprintEnabled = !CheatClient.autosprintEnabled;
            }
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
