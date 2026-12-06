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
        super(false); // Отключаем уведомления Realms, чтобы не мешали
    }

    @Override
    protected void init() {
        // Не вызываем super.init(), чтобы не создавать стандартные кнопки Minecraft
        this.clearChildren(); 
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Отрисовываем стандартный фон (панораму и логотип)
        super.render(context, mouseX, mouseY, delta); 

        // Координаты для левой панели кнопок
        int startX = 30;
        int startY = this.height / 2 - 60;
        int buttonWidth = 200;
        int buttonHeight = 25;
        int spacing = 35;

        for (int i = 0; i < buttonNames.length; i++) {
            int btnY = startY + (i * spacing);
            boolean hovered = mouseX >= startX && mouseX <= startX + buttonWidth && mouseY >= btnY && mouseY <= btnY + buttonHeight;
            
            // Цвета при наведении и в обычном состоянии
            int bgColor = hovered ? 0xE09B30FF : 0xA0000000;
            int borderColor = hovered ? 0xFFFFFFFF : 0xFF9B30FF;

            // Рисуем закругленный прямоугольник
            drawRoundedRect(context, startX, btnY, buttonWidth, buttonHeight, 6, bgColor);
            
            // Обводка (рисуем её как рамку)
            context.drawBorder(startX, btnY, buttonWidth, buttonHeight, borderColor);

            // Текст по центру
            context.drawCenteredTextWithShadow(this.textRenderer, buttonNames[i], startX + buttonWidth / 2, btnY + (buttonHeight - 8) / 2, 0xFFFFFF);
        }
        
        // Твой водяной знак на экране меню (опционально)
        context.drawTextWithShadow(this.textRenderer, "Cheat Client", 5, 5, 0xFF9B30FF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int startX = 30;
            int startY = this.height / 2 - 60;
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
