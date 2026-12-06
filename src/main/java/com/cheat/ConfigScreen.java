package com.cheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {

    // 0: Render, 1: Movement, 2: Combat, 3: Misc, 4: Player, 5: Keybinds, 6: Active, 7: ESP
    private int currentCategory = 7; // Открываем сразу на ESP для удобства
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
        } else if (currentCategory == 5) { // Keybinds
            context.drawTextWithShadow(this.textRenderer, "R - Open GUI", x + 120, y + 40, 0xAAAAAA);
        } else if (currentCategory == 7) { // ESP
            drawToggle(context, "Target ESP", x + 120, y + 40, x + 310, y + 38, CheatClient.targetEspEnabled, mouseX, mouseY);
            
            // Кнопка выбора режима
            int modeX = x + 120;
            int modeY = y + 70;
            boolean modeHover = mouseX >= modeX && mouseX <= modeX + 150 && mouseY >= modeY && mouseY <= modeY + 20;
            context.fill(modeX, modeY, modeX + 150, modeY + 20, modeHover ? 0xFF9B30FF : 0xFF333333);
            String modeName = switch (CheatClient.espMode) {
                case 0 -> "Духи";
                case 1 -> "Маркер";
                case 2 -> "Духи 2";
                case 3 -> "Сканер";
                default -> "Unknown";
            };
            context.drawTextWithShadow(this.textRenderer, "Режим: " + modeName, modeX + 5, modeY + 6, 0xFFFFFF);
        }

        context.drawTextWithShadow(this.textRenderer, "Нажми R чтобы закрыть", x + 110, y + height - 20, 0x888888);

        // Dummy Target HUD для перетаскивания
        if (CheatClient.targetHudEnabled) {
            int tw = 120;
            int th = 40;
            context.fill(CheatClient.targetHudX + 2, CheatClient.targetHudY, CheatClient.targetHudX + tw - 2, CheatClient.targetHudY + th, 0x90151515);
            context.fill(CheatClient.targetHudX, CheatClient.targetHudY + 2, CheatClient.targetHudX + tw, CheatClient.targetHudY + th - 2, 0x90151515);
            context.drawBorder(CheatClient.targetHudX, CheatClient.targetHudY, tw, th, 0xFF9B30FF);
            context.fill(CheatClient.targetHudX + 5, CheatClient.targetHudY + 5, CheatClient.targetHudX + 35, CheatClient.targetHudY + 35, 0xFFAAAAAA);
            context.drawTextWithShadow(this.textRenderer, "Target Dummy", CheatClient.targetHudX + 40, CheatClient.targetHudY + 6, 0xFFFFFF);
            context.fill(CheatClient.targetHudX + 40, CheatClient.targetHudY + 18, CheatClient.targetHudX + 110, CheatClient.targetHudY + 24, 0xFF333333);
            context.fill(CheatClient.targetHudX + 40, CheatClient.targetHudY + 18, CheatClient.targetHudX + 90, CheatClient.targetHudY + 24, 0xFF00FF00);
            context.drawTextWithShadow(this.textRenderer, "20.0 HP", CheatClient.targetHudX + 40, CheatClient.targetHudY + 27, 0xFFFFFF);
            context.drawTextWithShadow(this.textRenderer, "5m", CheatClient.targetHudX + 95, CheatClient.targetHudY + 27, 0xFFAAAAAA);
        }
    }

    private void drawToggle(DrawContext context, String name, int textX, int textY, int toggleX, int toggleY, boolean state, int mouseX, int mouseY) {
        int toggleWidth = 40;
        int toggleHeight = 14;
        boolean isHovered = mouseX >= toggleX && mouseX <= toggleX + toggleWidth && mouseY >= toggleY && mouseY <= toggleY + toggleHeight;
        context.drawTextWithShadow(this.textRenderer, name, textX, textY, isHovered ? 0xFFFFAA : 0xFFFFFF);
        int toggleColor = state ? 0xFF9B30FF : 0xFF444444;
        context.fill(toggleX, toggleY, toggleX + toggleWidth, toggleY + toggleHeight, toggleColor);
        int circleX = state ? toggleX + toggleWidth - 12 : toggleX + 2;
        context.fill(circleX, toggleY + 2, circleX + 10, toggleY + toggleHeight - 2, 0xFFFFFFFF);
    }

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

        // Тоглы
        int toggleX = x + 310;
        int toggleY = y + 38;
        if (mouseX >= toggleX && mouseX <= toggleX + 40 && mouseY >= toggleY && mouseY <= toggleY + 14) {
            if (currentCategory == 0) CheatClient.watermarkEnabled = !CheatClient.watermarkEnabled;
            if (currentCategory == 1) CheatClient.autosprintEnabled = !CheatClient.autosprintEnabled;
            if (currentCategory == 7) CheatClient.targetEspEnabled = !CheatClient.targetEspEnabled;
            return true;
        }
        if (currentCategory == 0 && mouseX >= toggleX && mouseX <= toggleX + 40 && mouseY >= toggleY + 20 && mouseY <= toggleY + 34) {
            CheatClient.targetHudEnabled = !CheatClient.targetHudEnabled;
            return true;
        }

        // Кнопка смены режима ESP
        if (currentCategory == 7) {
            int modeX = x + 120;
            int modeY = y + 70;
            if (mouseX >= modeX && mouseX <= modeX + 150 && mouseY >= modeY && mouseY <= modeY + 20) {
                CheatClient.espMode = (CheatClient.espMode + 1) % 4;
                return true;
            }
        }

        // Перетаскивание Target HUD
        if (CheatClient.targetHudEnabled && button == 0) {
            if (mouseX >= CheatClient.targetHudX && mouseX <= CheatClient.targetHudX + 120 &&
                mouseY >= CheatClient.targetHudY && mouseY <= CheatClient.targetHudY + 40) {
                isDraggingTargetHud = true;
                dragOffsetX = mouseX - CheatClient.targetHudX;
                dragOffsetY = mouseY - CheatClient.targetHudY;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) isDraggingTargetHud = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (isDraggingTargetHud && button == 0) {
            CheatClient.targetHudX = (int) (mouseX - dragOffsetX);
            CheatClient.targetHudY = (int) (mouseY - dragOffsetY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
            }
