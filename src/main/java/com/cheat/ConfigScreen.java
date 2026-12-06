package com.cheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ConfigScreen extends Screen {

    private int currentCategory = 0; 
    private final String[] categories = {"Render", "Movement", "Combat", "Misc", "Player", "Keybinds", "Active", "ESP"};
    
    private boolean isKillAuraSettingsOpen = false;
    private boolean isScaffoldSettingsOpen = false;
    private boolean isTotemSettingsOpen = false;
    private boolean isOverlaySettingsOpen = false;
    private boolean isJumpCircleSettingsOpen = false;
    private boolean isHatSettingsOpen = false; 
    private boolean isSwingAnimSettingsOpen = false; // НОВОЕ МЕНЮ
    
    private int waitingForBind = -1; 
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
        else if (isTotemSettingsOpen) title = "AutoTotem Settings";
        else if (isOverlaySettingsOpen) title = "Block Overlay Settings";
        else if (isJumpCircleSettingsOpen) title = "Jump Circle Settings";
        else if (isHatSettingsOpen) title = "GigaHat Settings";
        else if (isSwingAnimSettingsOpen) title = "Swing Anim Settings"; // Заголовок
        else title = categories[currentCategory] + " Settings";
        
        context.drawTextWithShadow(this.textRenderer, title, x + 110, y + 10, 0xFFFFFF);

        if (isKillAuraSettingsOpen) {
            drawSetting(context, "Range", CheatClient.killAuraRange + "", x + 120, y + 40, mouseX, mouseY);
            drawSetting(context, "CPS", CheatClient.killAuraCps + "", x + 120, y + 70, mouseX, mouseY);
            drawBackButton(context, x + 120, y + 110, mouseX, mouseY);
        } else if (isScaffoldSettingsOpen) {
            drawModeButton(context, "Режим: ", CheatClient.scaffoldMode, x + 120, y + 40, mouseX, mouseY, 2);
            drawBackButton(context, x + 120, y + 110, mouseX, mouseY);
        } else if (isTotemSettingsOpen) {
            drawSetting(context, "Health", CheatClient.autoTotemHealth + "", x + 120, y + 40, mouseX, mouseY);
            drawBackButton(context, x + 120, y + 80, mouseX, mouseY);
        } else if (isOverlaySettingsOpen) {
            drawColorButton(context, "Red", ((CheatClient.overlayColor >> 16) & 0xFF), x + 120, y + 30, mouseX, mouseY);
            drawColorButton(context, "Green", ((CheatClient.overlayColor >> 8) & 0xFF), x + 120, y + 55, mouseX, mouseY);
            drawColorButton(context, "Blue", (CheatClient.overlayColor & 0xFF), x + 120, y + 80, mouseX, mouseY);
            drawColorButton(context, "Alpha", CheatClient.overlayAlpha, x + 120, y + 105, mouseX, mouseY);
            drawBackButton(context, x + 120, y + 140, mouseX, mouseY);
        } else if (isJumpCircleSettingsOpen) {
            drawColorButton(context, "Red", ((CheatClient.jumpCircleColor >> 16) & 0xFF), x + 120, y + 30, mouseX, mouseY);
            drawColorButton(context, "Green", ((CheatClient.jumpCircleColor >> 8) & 0xFF), x + 120, y + 55, mouseX, mouseY);
            drawColorButton(context, "Blue", (CheatClient.jumpCircleColor & 0xFF), x + 120, y + 80, mouseX, mouseY);
            drawBackButton(context, x + 120, y + 110, mouseX, mouseY);
        } else if (isHatSettingsOpen) {
            drawModeButton(context, "Форма: ", CheatClient.gigaHatMode, x + 120, y + 30, mouseX, mouseY, 3);
            drawColorButton(context, "Red", ((CheatClient.gigaHatColor >> 16) & 0xFF), x + 120, y + 60, mouseX, mouseY);
            drawColorButton(context, "Green", ((CheatClient.gigaHatColor >> 8) & 0xFF), x + 120, y + 85, mouseX, mouseY);
            drawColorButton(context, "Blue", (CheatClient.gigaHatColor & 0xFF), x + 120, y + 110, mouseX, mouseY);
            drawBackButton(context, x + 120, y + 140, mouseX, mouseY);
        } else if (isSwingAnimSettingsOpen) {
            drawModeButton(context, "Тип: ", CheatClient.swingAnimMode, x + 120, y + 30, mouseX, mouseY, 4); // Новый тип 4
            drawColorButton(context, "Red", ((CheatClient.swingAnimColor >> 16) & 0xFF), x + 120, y + 60, mouseX, mouseY);
            drawColorButton(context, "Green", ((CheatClient.swingAnimColor >> 8) & 0xFF), x + 120, y + 85, mouseX, mouseY);
            drawColorButton(context, "Blue", (CheatClient.swingAnimColor & 0xFF), x + 120, y + 110, mouseX, mouseY);
            drawBackButton(context, x + 120, y + 140, mouseX, mouseY);
        } else {
            if (currentCategory == 0) { // Render
                drawToggle(context, "Watermark", x + 120, y + 25, x + 310, y + 23, CheatClient.watermarkEnabled, mouseX, mouseY);
                drawToggle(context, "Target HUD", x + 120, y + 45, x + 310, y + 43, CheatClient.targetHudEnabled, mouseX, mouseY);
                drawToggle(context, "GigaHat", x + 120, y + 65, x + 310, y + 63, CheatClient.gigaHatEnabled, mouseX, mouseY);
                drawToggle(context, "Swing Anim", x + 120, y + 85, x + 310, y + 83, CheatClient.swingAnimEnabled, mouseX, mouseY); // НОВЫЙ ТОГЛ
                drawToggle(context, "Block Overlay", x + 120, y + 105, x + 310, y + 103, CheatClient.blockOverlayEnabled, mouseX, mouseY);
                drawToggle(context, "Jump Circle", x + 120, y + 125, x + 310, y + 123, CheatClient.jumpCircleEnabled, mouseX, mouseY);

                // Кнопки настроек визуала (в 2 ряда)
                drawSmallBtn(context, "1. Overlay", x + 120, y + 150, mouseX, mouseY);
                drawSmallBtn(context, "2. JumpCircle", x + 220, y + 150, mouseX, mouseY);
                
                drawSmallBtn(context, "3. Hat", x + 120, y + 175, mouseX, mouseY);
                drawSmallBtn(context, "4. SwingAnim", x + 220, y + 175, mouseX, mouseY); // Новая кнопка
            } else if (currentCategory == 1) { // Movement
                drawToggle(context, "Autosprint", x + 120, y + 30, x + 310, y + 28, CheatClient.autosprintEnabled, mouseX, mouseY);
                drawToggle(context, "Scaffold", x + 120, y + 50, x + 310, y + 48, CheatClient.scaffoldEnabled, mouseX, mouseY);
                drawSmallBtn(context, "Настройки", x + 120, y + 75, mouseX, mouseY);
                drawBindBtn(context, "Бинд", CheatClient.bindScaffold, x + 220, y + 75, mouseX, mouseY);
            } else if (currentCategory == 2) { // Combat
                drawToggle(context, "KillAura", x + 120, y + 30, x + 310, y + 28, CheatClient.killAuraEnabled, mouseX, mouseY);
                drawSmallBtn(context, "Настройки", x + 120, y + 55, mouseX, mouseY);
                drawBindBtn(context, "Бинд", CheatClient.bindKillAura, x + 220, y + 55, mouseX, mouseY);

                drawToggle(context, "AutoTotem", x + 120, y + 90, x + 310, y + 88, CheatClient.autoTotemEnabled, mouseX, mouseY);
                drawSmallBtn(context, "Настройки", x + 120, y + 115, mouseX, mouseY);
                drawBindBtn(context, "Бинд", CheatClient.bindAutoTotem, x + 220, y + 115, mouseX, mouseY);
            } else if (currentCategory == 7) { // ESP
                drawToggle(context, "Entity ESP", x + 120, y + 30, x + 310, y + 28, CheatClient.espEnabled, mouseX, mouseY);
                drawModeButton(context, "ESP Mode: ", CheatClient.espMode, x + 120, y + 50, mouseX, mouseY, 0);
                drawToggle(context, "Target ESP", x + 120, y + 100, x + 310, y + 98, CheatClient.targetEspEnabled, mouseX, mouseY);
                drawModeButton(context, "Target Mode: ", CheatClient.targetEspMode, x + 120, y + 120, mouseX, mouseY, 1);
            }
        }

        context.drawTextWithShadow(this.textRenderer, "Нажми R чтобы закрыть", x + 110, y + height - 20, 0x888888);

        if (waitingForBind != -1) {
            context.fill(0, 0, this.width, this.height, 0xAA000000);
            context.drawCenteredTextWithShadow(this.textRenderer, "Нажми клавишу...", this.width / 2, this.height / 2 - 10, 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer, "ESC / Backspace - очистить", this.width / 2, this.height / 2 + 10, 0xAAAAAA);
        }
    }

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
    
    private void drawBindBtn(DrawContext context, String text, int bindKey, int x, int y, int mouseX, int mouseY) {
        String keyName = bindKey == GLFW.GLFW_KEY_UNKNOWN ? "None" : InputUtil.fromKeyCode(bindKey, 0).getLocalizedText().getString();
        boolean hover = mouseX >= x && mouseX <= x + 90 && mouseY >= y && mouseY <= y + 20;
        context.fill(x, y, x + 90, y + 20, hover ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, text + ": " + keyName, x + 5, y + 6, 0xFFFFFF);
    }

    private void drawBackButton(DrawContext context, int x, int y, int mouseX, int mouseY) {
        boolean backHover = mouseX >= x && mouseX <= x + 100 && mouseY >= y && mouseY <= y + 20;
        context.fill(x, y, x + 100, y + 20, backHover ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, "Назад", x + 35, y + 6, 0xFFFFFF);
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
        } else if (type == 3) {
            modeName = switch (currentMode) { case 0 -> "Конус"; case 1 -> "Цилиндр"; default -> "Unknown"; };
        } else if (type == 4) {
            modeName = switch (currentMode) { case 0 -> "Slash"; case 1 -> "Cross"; default -> "Unknown"; };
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

    private void drawColorButton(DrawContext context, String name, int value, int x, int y, int mouseX, int mouseY) {
        drawSetting(context, name, String.valueOf(value), x, y, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (waitingForBind != -1) return true; 

        int x = (this.width - 400) / 2;
        int y = (this.height - 250) / 2;

        for (int i = 0; i < categories.length; i++) {
            int catY = y + 25 + (i * 16);
            if (mouseX >= x && mouseX <= x + 100 && mouseY >= catY && mouseY <= catY + 16) {
                currentCategory = i; 
                isKillAuraSettingsOpen = false; isScaffoldSettingsOpen = false; isTotemSettingsOpen = false; 
                isOverlaySettingsOpen = false; isJumpCircleSettingsOpen = false; isHatSettingsOpen = false; isSwingAnimSettingsOpen = false;
                return true;
            }
        }

        if (isKillAuraSettingsOpen) {
            if (mouseX >= x + 120 && mouseX <= x + 220 && mouseY >= y + 110 && mouseY <= y + 130) { isKillAuraSettingsOpen = false; return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 40 && mouseY <= y + 60) { CheatClient.killAuraRange = Math.max(1.0f, CheatClient.killAuraRange - 0.5f); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 40 && mouseY <= y + 60) { CheatClient.killAuraRange = Math.min(6.0f, CheatClient.killAuraRange + 0.5f); return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 70 && mouseY <= y + 90) { CheatClient.killAuraCps = Math.max(1, CheatClient.killAuraCps - 1); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 70 && mouseY <= y + 90) { CheatClient.killAuraCps = Math.min(20, CheatClient.killAuraCps + 1); return true; }
        } else if (isScaffoldSettingsOpen) {
            if (mouseX >= x + 120 && mouseX <= x + 220 && mouseY >= y + 110 && mouseY <= y + 130) { isScaffoldSettingsOpen = false; return true; }
            if (mouseX >= x + 120 && mouseX <= x + 270 && mouseY >= y + 40 && mouseY <= y + 60) { CheatClient.scaffoldMode = (CheatClient.scaffoldMode + 1) % 3; return true; }
        } else if (isTotemSettingsOpen) {
            if (mouseX >= x + 120 && mouseX <= x + 220 && mouseY >= y + 80 && mouseY <= y + 100) { isTotemSettingsOpen = false; return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 40 && mouseY <= y + 60) { CheatClient.autoTotemHealth = Math.max(1.0f, CheatClient.autoTotemHealth - 1.0f); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 40 && mouseY <= y + 60) { CheatClient.autoTotemHealth = Math.min(20.0f, CheatClient.autoTotemHealth + 1.0f); return true; }
        } else if (isOverlaySettingsOpen) {
            if (mouseX >= x + 120 && mouseX <= x + 220 && mouseY >= y + 140 && mouseY <= y + 160) { isOverlaySettingsOpen = false; return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 30 && mouseY <= y + 50) { CheatClient.overlayColor = (CheatClient.overlayColor & 0xFF00FFFF) | (Math.max(0, ((CheatClient.overlayColor >> 16) & 0xFF) - 10) << 16); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 30 && mouseY <= y + 50) { CheatClient.overlayColor = (CheatClient.overlayColor & 0xFF00FFFF) | (Math.min(255, ((CheatClient.overlayColor >> 16) & 0xFF) + 10) << 16); return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 55 && mouseY <= y + 75) { CheatClient.overlayColor = (CheatClient.overlayColor & 0xFFFF00FF) | (Math.max(0, ((CheatClient.overlayColor >> 8) & 0xFF) - 10) << 8); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 55 && mouseY <= y + 75) { CheatClient.overlayColor = (CheatClient.overlayColor & 0xFFFF00FF) | (Math.min(255, ((CheatClient.overlayColor >> 8) & 0xFF) + 10) << 8); return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 80 && mouseY <= y + 100) { CheatClient.overlayColor = (CheatClient.overlayColor & 0xFFFFFF00) | Math.max(0, (CheatClient.overlayColor & 0xFF) - 10); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 80 && mouseY <= y + 100) { CheatClient.overlayColor = (CheatClient.overlayColor & 0xFFFFFF00) | Math.min(255, (CheatClient.overlayColor & 0xFF) + 10); return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 105 && mouseY <= y + 125) { CheatClient.overlayAlpha = Math.max(0, CheatClient.overlayAlpha - 10); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 105 && mouseY <= y + 125) { CheatClient.overlayAlpha = Math.min(255, CheatClient.overlayAlpha + 10); return true; }
        } else if (isJumpCircleSettingsOpen) {
            if (mouseX >= x + 120 && mouseX <= x + 220 && mouseY >= y + 110 && mouseY <= y + 130) { isJumpCircleSettingsOpen = false; return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 30 && mouseY <= y + 50) { CheatClient.jumpCircleColor = (CheatClient.jumpCircleColor & 0xFF00FFFF) | (Math.max(0, ((CheatClient.jumpCircleColor >> 16) & 0xFF) - 10) << 16); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 30 && mouseY <= y + 50) { CheatClient.jumpCircleColor = (CheatClient.jumpCircleColor & 0xFF00FFFF) | (Math.min(255, ((CheatClient.jumpCircleColor >> 16) & 0xFF) + 10) << 16); return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 55 && mouseY <= y + 75) { CheatClient.jumpCircleColor = (CheatClient.jumpCircleColor & 0xFFFF00FF) | (Math.max(0, ((CheatClient.jumpCircleColor >> 8) & 0xFF) - 10) << 8); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 55 && mouseY <= y + 75) { CheatClient.jumpCircleColor = (CheatClient.jumpCircleColor & 0xFFFF00FF) | (Math.min(255, ((CheatClient.jumpCircleColor >> 8) & 0xFF) + 10) << 8); return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 80 && mouseY <= y + 100) { CheatClient.jumpCircleColor = (CheatClient.jumpCircleColor & 0xFFFFFF00) | Math.max(0, (CheatClient.jumpCircleColor & 0xFF) - 10); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 80 && mouseY <= y + 100) { CheatClient.jumpCircleColor = (CheatClient.jumpCircleColor & 0xFFFFFF00) | Math.min(255, (CheatClient.jumpCircleColor & 0xFF) + 10); return true; }
        } else if (isHatSettingsOpen) {
            if (mouseX >= x + 120 && mouseX <= x + 220 && mouseY >= y + 140 && mouseY <= y + 160) { isHatSettingsOpen = false; return true; }
            if (mouseX >= x + 120 && mouseX <= x + 270 && mouseY >= y + 30 && mouseY <= y + 50) { CheatClient.gigaHatMode = (CheatClient.gigaHatMode + 1) % 2; return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 60 && mouseY <= y + 80) { CheatClient.gigaHatColor = (CheatClient.gigaHatColor & 0xFF00FFFF) | (Math.max(0, ((CheatClient.gigaHatColor >> 16) & 0xFF) - 10) << 16); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 60 && mouseY <= y + 80) { CheatClient.gigaHatColor = (CheatClient.gigaHatColor & 0xFF00FFFF) | (Math.min(255, ((CheatClient.gigaHatColor >> 16) & 0xFF) + 10) << 16); return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 85 && mouseY <= y + 105) { CheatClient.gigaHatColor = (CheatClient.gigaHatColor & 0xFFFF00FF) | (Math.max(0, ((CheatClient.gigaHatColor >> 8) & 0xFF) - 10) << 8); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 85 && mouseY <= y + 105) { CheatClient.gigaHatColor = (CheatClient.gigaHatColor & 0xFFFF00FF) | (Math.min(255, ((CheatClient.gigaHatColor >> 8) & 0xFF) + 10) << 8); return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 110 && mouseY <= y + 130) { CheatClient.gigaHatColor = (CheatClient.gigaHatColor & 0xFFFFFF00) | Math.max(0, (CheatClient.gigaHatColor & 0xFF) - 10); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 110 && mouseY <= y + 130) { CheatClient.gigaHatColor = (CheatClient.gigaHatColor & 0xFFFFFF00) | Math.min(255, (CheatClient.gigaHatColor & 0xFF) + 10); return true; }
        } else if (isSwingAnimSettingsOpen) {
            if (mouseX >= x + 120 && mouseX <= x + 220 && mouseY >= y + 140 && mouseY <= y + 160) { isSwingAnimSettingsOpen = false; return true; }
            if (mouseX >= x + 120 && mouseX <= x + 270 && mouseY >= y + 30 && mouseY <= y + 50) { CheatClient.swingAnimMode = (CheatClient.swingAnimMode + 1) % 2; return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 60 && mouseY <= y + 80) { CheatClient.swingAnimColor = (CheatClient.swingAnimColor & 0xFF00FFFF) | (Math.max(0, ((CheatClient.swingAnimColor >> 16) & 0xFF) - 10) << 16); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 60 && mouseY <= y + 80) { CheatClient.swingAnimColor = (CheatClient.swingAnimColor & 0xFF00FFFF) | (Math.min(255, ((CheatClient.swingAnimColor >> 16) & 0xFF) + 10) << 16); return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 85 && mouseY <= y + 105) { CheatClient.swingAnimColor = (CheatClient.swingAnimColor & 0xFFFF00FF) | (Math.max(0, ((CheatClient.swingAnimColor >> 8) & 0xFF) - 10) << 8); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 85 && mouseY <= y + 105) { CheatClient.swingAnimColor = (CheatClient.swingAnimColor & 0xFFFF00FF) | (Math.min(255, ((CheatClient.swingAnimColor >> 8) & 0xFF) + 10) << 8); return true; }
            if (mouseX >= x + 200 && mouseX <= x + 220 && mouseY >= y + 110 && mouseY <= y + 130) { CheatClient.swingAnimColor = (CheatClient.swingAnimColor & 0xFFFFFF00) | Math.max(0, (CheatClient.swingAnimColor & 0xFF) - 10); return true; }
            if (mouseX >= x + 230 && mouseX <= x + 250 && mouseY >= y + 110 && mouseY <= y + 130) { CheatClient.swingAnimColor = (CheatClient.swingAnimColor & 0xFFFFFF00) | Math.min(255, (CheatClient.swingAnimColor & 0xFF) + 10); return true; }
        } else {
            int toggleX = x + 310;
            if (mouseX >= toggleX && mouseX <= toggleX + 40) {
                if (currentCategory == 0 && mouseY >= y + 23 && mouseY <= y + 37) { CheatClient.watermarkEnabled = !CheatClient.watermarkEnabled; CheatClient.sendNotification("Watermark: " + (CheatClient.watermarkEnabled ? "ВКЛ" : "ВЫКЛ")); return true; }
                if (currentCategory == 0 && mouseY >= y + 43 && mouseY <= y + 57) { CheatClient.targetHudEnabled = !CheatClient.targetHudEnabled; CheatClient.sendNotification("TargetHUD: " + (CheatClient.targetHudEnabled ? "ВКЛ" : "ВЫКЛ")); return true; }
                if (currentCategory == 0 && mouseY >= y + 63 && mouseY <= y + 77) { CheatClient.gigaHatEnabled = !CheatClient.gigaHatEnabled; CheatClient.sendNotification("GigaHat: " + (CheatClient.gigaHatEnabled ? "ВКЛ" : "ВЫКЛ")); return true; }
                if (currentCategory == 0 && mouseY >= y + 83 && mouseY <= y + 97) { CheatClient.swingAnimEnabled = !CheatClient.swingAnimEnabled; CheatClient.sendNotification("SwingAnim: " + (CheatClient.swingAnimEnabled ? "ВКЛ" : "ВЫКЛ")); return true; }
                if (currentCategory == 0 && mouseY >= y + 103 && mouseY <= y + 117) { CheatClient.blockOverlayEnabled = !CheatClient.blockOverlayEnabled; CheatClient.sendNotification("BlockOverlay: " + (CheatClient.blockOverlayEnabled ? "ВКЛ" : "ВЫКЛ")); return true; }
                if (currentCategory == 0 && mouseY >= y + 123 && mouseY <= y + 137) { CheatClient.jumpCircleEnabled = !CheatClient.jumpCircleEnabled; CheatClient.sendNotification("JumpCircle: " + (CheatClient.jumpCircleEnabled ? "ВКЛ" : "ВЫКЛ")); return true; }
                
                if (currentCategory == 1 && mouseY >= y + 28 && mouseY <= y + 42) { CheatClient.autosprintEnabled = !CheatClient.autosprintEnabled; CheatClient.sendNotification("Autosprint: " + (CheatClient.autosprintEnabled ? "ВКЛ" : "ВЫКЛ")); return true; }
                if (currentCategory == 1 && mouseY >= y + 48 && mouseY <= y + 62) { CheatClient.scaffoldEnabled = !CheatClient.scaffoldEnabled; CheatClient.sendNotification("Scaffold: " + (CheatClient.scaffoldEnabled ? "ВКЛ" : "ВЫКЛ")); return true; }
                
                if (currentCategory == 2 && mouseY >= y + 28 && mouseY <= y + 42) { CheatClient.killAuraEnabled = !CheatClient.killAuraEnabled; CheatClient.sendNotification("KillAura: " + (CheatClient.killAuraEnabled ? "ВКЛ" : "ВЫКЛ")); return true; }
                if (currentCategory == 2 && mouseY >= y + 88 && mouseY <= y + 102) { CheatClient.autoTotemEnabled = !CheatClient.autoTotemEnabled; CheatClient.sendNotification("AutoTotem: " + (CheatClient.autoTotemEnabled ? "ВКЛ" : "ВЫКЛ")); return true; }
                
                if (currentCategory == 7 && mouseY >= y + 28 && mouseY <= y + 42) { CheatClient.espEnabled = !CheatClient.espEnabled; CheatClient.sendNotification("ESP: " + (CheatClient.espEnabled ? "ВКЛ" : "ВЫКЛ")); return true; }
                if (currentCategory == 7 && mouseY >= y + 98 && mouseY <= y + 112) { CheatClient.targetEspEnabled = !CheatClient.targetEspEnabled; CheatClient.sendNotification("TargetESP: " + (CheatClient.targetEspEnabled ? "ВКЛ" : "ВЫКЛ")); return true; }
            }
            
            if (currentCategory == 0) {
                if (mouseX >= x + 120 && mouseX <= x + 210 && mouseY >= y + 150 && mouseY <= y + 170) { isOverlaySettingsOpen = true; return true; }
                if (mouseX >= x + 220 && mouseX <= x + 310 && mouseY >= y + 150 && mouseY <= y + 170) { isJumpCircleSettingsOpen = true; return true; }
                if (mouseX >= x + 120 && mouseX <= x + 210 && mouseY >= y + 175 && mouseY <= y + 195) { isHatSettingsOpen = true; return true; }
                if (mouseX >= x + 220 && mouseX <= x + 310 && mouseY >= y + 175 && mouseY <= y + 195) { isSwingAnimSettingsOpen = true; return true; }
            }
            if (currentCategory == 1) {
                if (mouseX >= x + 120 && mouseX <= x + 210 && mouseY >= y + 75 && mouseY <= y + 95) { isScaffoldSettingsOpen = true; return true; }
                if (mouseX >= x + 220 && mouseX <= x + 310 && mouseY >= y + 75 && mouseY <= y + 95) { waitingForBind = 1; return true; }
            }
            if (currentCategory == 2) {
                if (mouseX >= x + 120 && mouseX <= x + 210 && mouseY >= y + 55 && mouseY <= y + 75) { isKillAuraSettingsOpen = true; return true; }
                if (mouseX >= x + 220 && mouseX <= x + 310 && mouseY >= y + 55 && mouseY <= y + 75) { waitingForBind = 0; return true; }
                
                if (mouseX >= x + 120 && mouseX <= x + 210 && mouseY >= y + 115 && mouseY <= y + 135) { isTotemSettingsOpen = true; return true; }
                if (mouseX >= x + 220 && mouseX <= x + 310 && mouseY >= y + 115 && mouseY <= y + 135) { waitingForBind = 2; return true; }
            }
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
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForBind != -1) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
                if (waitingForBind == 0) CheatClient.bindKillAura = GLFW.GLFW_KEY_UNKNOWN;
                else if (waitingForBind == 1) CheatClient.bindScaffold = GLFW.GLFW_KEY_UNKNOWN;
                else if (waitingForBind == 2) CheatClient.bindAutoTotem = GLFW.GLFW_KEY_UNKNOWN;
                waitingForBind = -1;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_W || keyCode == GLFW.GLFW_KEY_A || keyCode == GLFW.GLFW_KEY_S || keyCode == GLFW.GLFW_KEY_D || keyCode == GLFW.GLFW_KEY_SPACE) return true;

            if (waitingForBind == 0) CheatClient.bindKillAura = keyCode;
            else if (waitingForBind == 1) CheatClient.bindScaffold = keyCode;
            else if (waitingForBind == 2) CheatClient.bindAutoTotem = keyCode;
            
            waitingForBind = -1;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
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
