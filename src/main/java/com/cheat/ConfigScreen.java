package com.cheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {

    private int currentCategory = 0; 
    private final String[] categories = {"Render", "Movement", "Combat", "Misc", "Player", "Keybinds", "Active", "ESP"};
    
    // Флаги подменю
    private boolean isKillAuraSettingsOpen = false;
    private boolean isScaffoldSettingsOpen = false;
    private boolean isOverlaySettingsOpen = false;
    private boolean isJumpCircleSettingsOpen = false;
    
    private boolean isDraggingTargetHud = false;
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;

    public ConfigScreen() {
        super(Text.literal("D1dat Client"));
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
        context.drawTextWithShadow(this.textRenderer, "D1dat Client", x + 10, y + 10, 0xFF9B30FF);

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

        String title = "Settings";
        if (isKillAuraSettingsOpen) title = "KillAura Settings";
        else if (isScaffoldSettingsOpen) title = "Scaffold Settings";
        else if (isOverlaySettingsOpen) title = "Block Overlay Settings";
        else if (isJumpCircleSettingsOpen) title = "Jump Circle Settings";
        else title = categories[currentCategory] + " Settings";
        
        context.drawTextWithShadow(this.textRenderer, title, x + 110, y + 10, 0xFFFFFF);

        if (isKillAuraSettingsOpen) {
            drawSetting(context, "Range", CheatClient.killAuraRange + "", x + 120, y + 40, mouseX, mouseY);
            drawSetting(context, "CPS", CheatClient.killAuraCps + "", x + 120, y + 70, mouseX, mouseY);
            drawBackButton(context, x + 120, y + 110, mouseX, mouseY);
        } else if (isScaffoldSettingsOpen) {
            drawModeButton(context, "Режим: ", CheatClient.scaffoldMode, x + 120, y + 40, mouseX, mouseY, 2);
            drawBackButton(context, x + 120, y + 110, mouseX, mouseY);
        } else if (isOverlaySettingsOpen) {
            // Настройка цвета и прозрачности для Block Overlay
            drawColorButton(context, "Red", ((CheatClient.overlayColor >> 16) & 0xFF), x + 120, y + 30, mouseX, mouseY, 0);
            drawColorButton(context, "Green", ((CheatClient.overlayColor >> 8) & 0xFF), x + 120, y + 55, mouseX, mouseY, 1);
            drawColorButton(context, "Blue", (CheatClient.overlayColor & 0xFF), x + 120, y + 80, mouseX, mouseY, 2);
            drawColorButton(context, "Alpha", CheatClient.overlayAlpha, x + 120, y + 105, mouseX, mouseY, 3);
            drawBackButton(context, x + 120, y + 140, mouseX, mouseY);
        } else if (isJumpCircleSettingsOpen) {
            // Настройка цвета для Jump Circle
            drawColorButton(context, "Red", ((CheatClient.jumpCircleColor >> 16) & 0xFF), x + 120, y + 30, mouseX, mouseY, 4);
            drawColorButton(context, "Green", ((CheatClient.jumpCircleColor >> 8) & 0xFF), x + 120, y + 55, mouseX, mouseY, 5);
            drawColorButton(context, "Blue", (CheatClient.jumpCircleColor & 0xFF), x + 120, y + 80, mouseX, mouseY, 6);
            drawBackButton(context, x + 120, y + 110, mouseX, mouseY);
        } else {
            if (currentCategory == 0) { // Render
                drawToggle(context, "Watermark", x + 120, y + 40, x + 310, y + 38, CheatClient.watermarkEnabled, mouseX, mouseY);
                drawToggle(context, "Target HUD", x + 120, y + 60, x + 310, y + 58, CheatClient.targetHudEnabled, mouseX, mouseY);
                drawToggle(context, "Block Overlay", x + 120, y + 80, x + 310, y + 78, CheatClient.blockOverlayEnabled, mouseX, mouseY);
                drawToggle(context, "Jump Circle", x + 120, y + 100, x + 310, y + 98, CheatClient.jumpCircleEnabled, mouseX, mouseY);

                // Кнопки настроек визуала
                drawSmallBtn(context, "1. Overlay", x + 120, y + 125, mouseX, mouseY);
                drawSmallBtn(context, "2. JumpCircle", x + 220, y + 125, mouseX, mouseY);
            } else if (currentCategory == 1) { // Movement
                drawToggle(context, "Autosprint", x + 120, y + 40, x + 310, y + 38, CheatClient.autosprintEnabled, mouseX, mouseY);
                drawToggle(context, "Scaffold", x + 120, y + 60, x + 310, y + 58, CheatClient.scaffoldEnabled, mouseX, mouseY);
                drawSmallBtn(context, "2. Scaffold Settings", x + 120, y + 90, mouseX, mouseY);
            } else if (currentCategory == 2) { // Combat
                drawSmallBtn(context, "1. KillAura Settings", x + 120, y + 40, mouseX, mouseY);
                drawToggle(context, "KillAura", x + 120, y + 80, x + 310, y + 78, CheatClient.killAuraEnabled, mouseX, mouseY);
            } else if (currentCategory == 7) { // ESP
                drawToggle(context, "Entity ESP", x + 120, y + 30, x + 310, y + 28, CheatClient.espEnabled, mouseX, mouseY);
                drawModeButton(context, "ESP Mode: ", CheatClient.espMode, x + 120, y + 50, mouseX, mouseY, 0);
                drawToggle(context, "Target ESP", x + 120, y + 100, x + 310, y + 98, CheatClient.targetEspEnabled, mouseX, mouseY);
                drawModeButton(context, "Target Mode: ", CheatClient.targetEspMode, x + 120, y + 120, mouseX, mouseY, 1);
            }
        }

        context.drawTextWithShadow(this.textRenderer, "Нажми R чтобы закрыть", x + 110, y + height - 20, 0x888888);

        if (CheatClient.targetHudEnabled) {
            int tw = 120; int th = 40;
            context.fill(CheatClient.targetHudX + 2, CheatClient.targetHudY, CheatClient.targetHudX + tw - 2, CheatClient.targetHudY + th, 0x90151515);
            context.fill(CheatClient.targetHudX, CheatClient.targetHudY + 2, CheatClient.targetHudX + tw, CheatClient.targetHudY + th - 2, 0x90151515);
            context.drawBorder(CheatClient.targetHudX, CheatClient.targetHudY, tw, th, 0xFF9B30FF);
            context.fill(CheatClient.targetHudX + 5, CheatClient.targetHudY + 5, CheatClient.targetHudX + 35, CheatClient.targetHudY + 35, 0xFFAAAAAA);
            context.drawTextWithShadow(this.textRenderer, "Target Dummy", CheatClient.targetHudX + 40, CheatClient.targetHudY + 6, 0xFFFFFF);
        }
    }

    // Вспомогательные методы отрисовки
    private void drawToggle(DrawContext context, String name, int textX, int textY, int toggleX, int toggleY, boolean state, int mouseX, int mouseY) {
        boolean isHovered = mouseX >= toggleX && mouseX <= toggleX + 40 && mouseY >= toggleY && mouseY <= toggleY + 14;
        context.drawTextWithShadow(this.textRenderer, name, textX, textY, isHovered ? 0xFFFFAA : 0xFFFFFF);
        int toggleColor = state ? 0xFF9B30FF : 0xFF444444;
        context.fill(toggleX, toggleY, toggleX + 40, toggleY + 14, toggleColor);
        int circleX = state ? toggleX + 28 : toggleX + 2;
        context.fill(circleX, toggleY + 2, circleX + 10, toggleY + 12, 0xFFFFFFFF);
    }

    private void drawSmallBtn(DrawContext context, String text, int x, int y, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + 90 && mouseY >= y && mouseY <= y + 20;
        context.fill(x, y, x + 90, y + 20, hover ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, text, x + 5, y + 6, 0xFFFFFF);
    }

    private void drawBackButton(DrawContext context, int x, int y, int mouseX, int mouseY) {
        boolean backHover = mouseX >= x && mouseX <= x + 100 && mouseY >= y && mouseY <= y + 20;
        context.fill(x, y, x + 100, y + 20, backHover ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, "Назад", x + 35, y + 6, 0xFFFFFF);
    }

    private void drawColorButton(DrawContext context, String name, int value, int x, int y, int mouseX, int mouseY, int type) {
        context.drawTextWithShadow(this.textRenderer, name + ": " + value, x, y + 5, 0xFFFFFF);
        boolean minusHover = mouseX >= x + 80 && mouseX <= x + 100 && mouseY >= y && mouseY <= y + 20;
        context.fill(x + 80, y, x + 100, y + 20, minusHover ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, "-", x + 87, y + 6, 0xFFFFFF);
        boolean plusHover = mouseX >= x + 110 && mouseX <= x + 130 && mouseY >= y && mouseY <= y + 20;
        context.fill(x + 110, y, x + 130, y + 20, plusHover ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, "+", x + 117, y + 6, 0xFFFFFF);
    }

    private void drawModeButton(DrawContext context, String prefix, int currentMode, int btnX, int btnY, int mouseX, int mouseY, int type) {
        boolean hover = mouseX >= btnX && mouseX <= btnX + 150 && mouseY >= btnY && mouseY <= btnY + 20;
        context.fill(btnX, btnY, btnX + 150, btnY + 20, hover ? 0xFF9B30FF : 0xFF333333);
        String modeName = "";
        if (type == 0) {
            modeName = switch (currentMode) { case 0 -> "3D Box"; case 1 -> "Marker"; case 2 -> "HP Bar"; case 3 -> "Scanner"; default -> "Unknown"; };
        } else if (type == 1) {
            modeName = switch (currentMode) { case 0 -> "Spirits"; case 1 -> "Pulse"; case 2 -> "Ring"; default -> "Unknown"; };
        } else if (type == 2) {
            modeName = switch (currentMode) { case 0 -> "Normal"; case 1 -> "Tower"; case 2 -> "Forward"; default -> "Unknown"; };
        }
        context.drawTextWithShadow(this.textRenderer, prefix + modeName, btnX + 5, btnY + 6, 0xFFFFFF);
    }

    private void drawSetting(DrawContext context, String name, String value, int x, int y, int mouseX, int mouseY) {
        context.drawTextWithShadow(this.textRenderer, name + ": " + value, x, y + 5, 0xFFFFFF);
        boolean minusHover = mouseX >= x + 80 && mouseX <= x + 100 && mouseY >= y && mouseY <= y + 20;
        context.fill(x + 80, y, x + 100, y + 20, minusHover ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, "-", x + 87, y + 6, 0xFFFFFF);
        boolean plusHover = mouseX >= x + 110 && mouseX <= x + 130 && mouseY >= y && mouseY <= y + 20;
        context.fill(x + 110, y, x + 130, y + 20, plusHover ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, "+", x + 117, y + 6, 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = (this.width - 400) / 2;
        int y = (this.height - 250) / 2;

        for (int i = 0; i < categories.length; i++) {
            int catY = y + 25 + (i * 16);
            if (mouseX >= x && mouseX <= x + 100 && mouseY >= catY && mouseY <= catY + 16) {
                currentCategory = i; 
                isKillAuraSettingsOpen = false; isScaffoldSettingsOpen = false; isOverlaySettingsOpen = false; isJumpCircleSettingsOpen = false;
                return true;
            }
        }

        if (isKillAuraSettingsOpen) {
            if (mouseX >= x + 120 && mouseX <= x + 220 && mouseY >= y + 110 && mouseY <= y + 130) { isKillAuraSettingsOpen = false; return true; }
            if (mouseX >= x + 80 && mouseX <= x + 100 && mouseY >= y + 40 && mouseY <= y + 60) { CheatClient.killAuraRange = Math.max(1.0f, CheatClient.killAuraRange - 0.5f); return true; }
            if (mouseX >= x + 110 && mouseX <= x + 130 && mouseY >= y + 40 && mouseY <= y + 60) { CheatClient.killAuraRange = Math.min(6.0f, CheatClient.killAuraRange + 0.5f); return true; }
            if (mouseX >= x + 80 && mouseX <= x + 100 && mouseY >= y + 70 && mouseY <= y + 90) { CheatClient.killAuraCps = Math.max(1, CheatClient.killAuraCps - 1); return true; }
            if (mouseX >= x + 110 && mouseX <= x + 130 && mouseY >= y + 70 && mouseY <= y + 90) { CheatClient.killAuraCps = Math.min(20, CheatClient.killAuraCps + 1); return true; }
        } else if (isScaffoldSettingsOpen) {
            if (mouseX >= x + 120 && mouseX <= x + 220 && mouseY >= y + 110 && mouseY <= y + 130) { isScaffoldSettingsOpen = false; return true; }
            if (mouseX >= x + 120 && mouseX <= x + 270 && mouseY >= y + 40 && mouseY <= y + 60) { CheatClient.scaffoldMode = (CheatClient.scaffoldMode + 1) % 3; return true; }
        } else if (isOverlaySettingsOpen) {
            if (mouseX >= x + 120 && mouseX <= x + 220 && mouseY >= y + 140 && mouseY <= y + 160) { isOverlaySettingsOpen = false; return true; }
            // Клики по цветам Overlay
            if (mouseX >= x + 80 && mouseX <= x + 100) {
                if (mouseY >= y + 30 && mouseY <= y + 50) { CheatClient.overlayColor = (CheatClient.overlayColor & 0xFF00FFFF) | (Math.max(0, ((CheatClient.overlayColor >> 16) & 0xFF) - 10) << 16); return true; }
                if (mouseY >= y + 55 && mouseY <= y + 75) { CheatClient.overlayColor = (CheatClient.overlayColor & 0xFFFF00FF) | (Math.max(0, ((CheatClient.overlayColor >> 8) & 0xFF) - 10) << 8); return true; }
                if (mouseY >= y + 80 && mouseY <= y + 100) { CheatClient.overlayColor = (CheatClient.overlayColor & 0xFFFFFF00) | Math.max(0, (CheatClient.overlayColor & 0xFF) - 10); return true; }
                if (mouseY >= y + 105 && mouseY <= y + 125) { CheatClient.overlayAlpha = Math.max(0, CheatClient.overlayAlpha - 10); return true; }
            }
            if (mouseX >= x + 110 && mouseX <= x + 130) {
                if (mouseY >= y + 30 && mouseY <= y + 50) { CheatClient.overlayColor = (CheatClient.overlayColor & 0xFF00FFFF) | (Math.min(255, ((CheatClient.overlayColor >> 16) & 0xFF) + 10) << 16); return true; }
                if (mouseY >= y + 55 && mouseY <= y + 75) { CheatClient.overlayColor = (CheatClient.overlayColor & 0xFFFF00FF) | (Math.min(255, ((CheatClient.overlayColor >> 8) & 0xFF) + 10) << 8); return true; }
                if (mouseY >= y + 80 && mouseY <= y + 100) { CheatClient.overlayColor = (CheatClient.overlayColor & 0xFFFFFF00) | Math.min(255, (CheatClient.overlayColor & 0xFF) + 10); return true; }
                if (mouseY >= y + 105 && mouseY <= y + 125) { CheatClient.overlayAlpha = Math.min(255, CheatClient.overlayAlpha + 10); return true; }
            }
        } else if (isJumpCircleSettingsOpen) {
            if (mouseX >= x + 120 && mouseX <= x + 220 && mouseY >= y + 110 && mouseY <= y + 130) { isJumpCircleSettingsOpen = false; return true; }
            // Клики по цветам JumpCircle
            if (mouseX >= x + 80 && mouseX <= x + 100) {
                if (mouseY >= y + 30 && mouseY <= y + 50) { CheatClient.jumpCircleColor = (CheatClient.jumpCircleColor & 0xFF00FFFF) | (Math.max(0, ((CheatClient.jumpCircleColor >> 16) & 0xFF) - 10) << 16); return true; }
                if (mouseY >= y + 55 && mouseY <= y + 75) { CheatClient.jumpCircleColor = (CheatClient.jumpCircleColor & 0xFFFF00FF) | (Math.max(0, ((CheatClient.jumpCircleColor >> 8) & 0xFF) - 10) << 8); return true; }
                if (mouseY >= y + 80 && mouseY <= y + 100) { CheatClient.jumpCircleColor = (CheatClient.jumpCircleColor & 0xFFFFFF00) | Math.max(0, (CheatClient.jumpCircleColor & 0xFF) - 10); return true; }
            }
            if (mouseX >= x + 110 && mouseX <= x + 130) {
                if (mouseY >= y + 30 && mouseY <= y + 50) { CheatClient.jumpCircleColor = (CheatClient.jumpCircleColor & 0xFF00FFFF) | (Math.min(255, ((CheatClient.jumpCircleColor >> 16) & 0xFF) + 10) << 16); return true; }
                if (mouseY >= y + 55 && mouseY <= y + 75) { CheatClient.jumpCircleColor = (CheatClient.jumpCircleColor & 0xFFFF00FF) | (Math.min(255, ((CheatClient.jumpCircleColor >> 8) & 0xFF) + 10) << 8); return true; }
                if (mouseY >= y + 80 && mouseY <= y + 100) { CheatClient.jumpCircleColor = (CheatClient.jumpCircleColor & 0xFFFFFF00) | Math.min(255, (CheatClient.jumpCircleColor & 0xFF) + 10); return true; }
            }
        } else {
            int toggleX = x + 310;
            if (mouseX >= toggleX && mouseX <= toggleX + 40) {
                if (currentCategory == 0 && mouseY >= y + 38 && mouseY <= y + 52) { CheatClient.watermarkEnabled = !CheatClient.watermarkEnabled; return true; }
                if (currentCategory == 0 && mouseY >= y + 58 && mouseY <= y + 72) { CheatClient.targetHudEnabled = !CheatClient.targetHudEnabled; return true; }
                if (currentCategory == 0 && mouseY >= y + 78 && mouseY <= y + 92) { CheatClient.blockOverlayEnabled = !CheatClient.blockOverlayEnabled; return true; }
                if (currentCategory == 0 && mouseY >= y + 98 && mouseY <= y + 112) { CheatClient.jumpCircleEnabled = !CheatClient.jumpCircleEnabled; return true; }
                if (currentCategory == 1 && mouseY >= y + 38 && mouseY <= y + 52) { CheatClient.autosprintEnabled = !CheatClient.autosprintEnabled; return true; }
                if (currentCategory == 1 && mouseY >= y + 58 && mouseY <= y + 72) { CheatClient.scaffoldEnabled = !CheatClient.scaffoldEnabled; return true; }
                if (currentCategory == 7 && mouseY >= y + 28 && mouseY <= y + 42) { CheatClient.espEnabled = !CheatClient.espEnabled; return true; }
                if (currentCategory == 7 && mouseY >= y + 98 && mouseY <= y + 112) { CheatClient.targetEspEnabled = !CheatClient.targetEspEnabled; return true; }
            }
            if (currentCategory == 0) {
                if (mouseX >= x + 120 && mouseX <= x + 210 && mouseY >= y + 125 && mouseY <= y + 145) { isOverlaySettingsOpen = true; return true; }
                if (mouseX >= x + 220 && mouseX <= x + 310 && mouseY >= y + 125 && mouseY <= y + 145) { isJumpCircleSettingsOpen = true; return true; }
            }
            if (currentCategory == 1 && mouseX >= x + 120 && mouseX <= x + 210 && mouseY >= y + 90 && mouseY <= y + 110) { isScaffoldSettingsOpen = true; return true; }
            if (currentCategory == 2 && mouseX >= x + 120 && mouseX <= x + 210 && mouseY >= y + 40 && mouseY <= y + 60) { isKillAuraSettingsOpen = true; return true; }
            if (currentCategory == 2 && mouseX >= x + 310 && mouseX <= x + 350 && mouseY >= y + 78 && mouseY <= y + 92) { CheatClient.killAuraEnabled = !CheatClient.killAuraEnabled; return true; }
            if (currentCategory == 7 && mouseX >= x + 120 && mouseX <= x + 270) {
                if (mouseY >= y + 50 && mouseY <= y + 70) { CheatClient.espMode = (CheatClient.espMode + 1) % 4; return true; }
                if (mouseY >= y + 120 && mouseY <= y + 140) { CheatClient.targetEspMode = (CheatClient.targetEspMode + 1) % 3; return true; }
            }
        }

        if (CheatClient.targetHudEnabled && button == 0) {
            if (mouseX >= CheatClient.targetHudX && mouseX <= CheatClient.targetHudX + 120 && mouseY >= CheatClient.targetHudY && mouseY <= CheatClient.targetHudY + 40) {
                isDraggingTargetHud = true; dragOffsetX = mouseX - CheatClient.targetHudX; dragOffsetY = mouseY - CheatClient.targetHudY; return true;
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
    public boolean shouldPause() { return false; }
                }
