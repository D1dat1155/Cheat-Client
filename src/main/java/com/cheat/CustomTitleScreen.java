package com.cheat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.realms.gui.screen.RealmsMainScreen;

public class CustomTitleScreen extends TitleScreen {
    private final String[] buttonNames = {"Одиночная игра", "Сетевая игра", "Minecraft Realms", "Настройки...", "Выйти из игры"};
    
    public CustomTitleScreen() {
        super(false); 
    }

    @Override
    protected void init() {
        this.clearChildren(); 
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // 1. Рисуем стандартный фон (панораму)
        super.render(context, mouseX, mouseY, delta); 

        // 2. ЭФФЕКТ ФИОЛЕТОВОГО СТЕКЛА (накладываем полупрозрачный фильтр на весь экран)
        // 0x60 (или 0x80) - это прозрачность, 9B30FF - наш фирменный фиолетовый
        context.fill(0, 0, this.width, this.height, 0x709B30FF); 

        // 3. ПЕРЕИМЕНОВАНИЕ ЛОГОТИПА
        // Закрашиваем стандартный логотип Майнкрафта темной плашкой
        int logoY = 30;
        int logoWidth = 350;
        int logoHeight = 60;
        context.fill(this.width / 2 - logoWidth / 2, logoY, this.width / 2 + logoWidth / 2, logoY + logoHeight, 0xC0000000);

        // Рисуем наш кастомный логотип "D1dat Client" (увеличенный в 3 раза)
        context.getMatrices().push();
        context.getMatrices().translate(this.width / 2f, logoY + 15f, 0);
        context.getMatrices().scale(3.0f, 3.0f, 1.0f);
        context.drawCenteredTextWithShadow(this.textRenderer, "D1dat Client", 0, 0, 0xFF9B30FF);
        context.getMatrices().pop();

        // 4. РИСУЕМ КНОПКИ СЛЕВА
        int startX = 30;
        int startY = this.height / 2 - 50;
        int buttonWidth = 200;
        int buttonHeight = 25;
        int spacing = 35;

        for (int i = 0; i < buttonNames.length; i++) {
            int btnY = startY + (i * spacing);
            boolean hovered = mouseX >= startX && mouseX <= startX + buttonWidth && mouseY >= btnY && mouseY <= btnY + buttonHeight;
            
            // При наведении кнопка становится ярче и более непрозрачной
            int bgColor = hovered ? 0xE09B30FF : 0xB0000000;
            int borderColor = hovered ? 0xFFFFFFFF : 0xFF9B30FF;

            drawRoundedRect(context, startX, btnY, buttonWidth, buttonHeight, 6, bgColor);
            context.drawBorder(startX, btnY, buttonWidth, buttonHeight, borderColor);

            context.drawCenteredTextWithShadow(this.textRenderer, buttonNames[i], startX + buttonWidth / 2, btnY + (buttonHeight - 8) / 2, 0xFFFFFF);
        }
        
        // Водяной знак в углу
        context.drawTextWithShadow(this.textRenderer, "D1dat Client", 5, 5, 0xFF9B30FF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int startX = 30;
            int startY = this.height / 2 - 50;
            int buttonWidth = 200;
            int buttonHeight = 25;
            int spacing = 35;

            for (int i = 0; i < buttonNames.length; i++) {
                int btnY = startY + (i * spacing);
                if (mouseX >= startX && mouseX <= startX + buttonWidth && mouseY >= btnY && mouseY <= btnY + buttonHeight) {
                    handleButtonClick(i);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void handleButtonClick(int index) {
        MinecraftClient client = MinecraftClient.getInstance();
        switch (index) {
            case 0 -> client.setScreen(new SelectWorldScreen(this));
            case 1 -> client.setScreen(new MultiplayerScreen(this));
            case 2 -> client.setScreen(new RealmsMainScreen(this));
            case 3 -> client.setScreen(new OptionsScreen(this, client.options));
            case 4 -> client.scheduleStop();
        }
    }

    // Математическая функция для отрисовки идеальных закругленных углов
    private void drawRoundedRect(DrawContext context, int x, int y, int width, int height, int radius, int color) {
        for (int i = 0; i < height; i++) {
            int currentRadius = radius;
            if (i < radius) {
                currentRadius = radius - (int) Math.sqrt(radius * radius - (radius - i) * (radius - i));
            } else if (i >= height - radius) {
                int yFromBottom = height - 1 - i;
                currentRadius = radius - (int) Math.sqrt(radius * radius - (radius - yFromBottom) * (radius - yFromBottom));
            } else {
                currentRadius = 0;
            }
            context.fill(x + currentRadius, y + i, x + width - currentRadius, y + i + 1, color);
        }
    }
}
