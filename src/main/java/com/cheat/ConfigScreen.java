package com.cheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ConfigScreen extends Screen {

    private int currentTab = 0; 
    private int currentCategory = 0; 
    
    private boolean isKillAuraSettingsOpen = false;
    private boolean isScaffoldSettingsOpen = false;
    private boolean isTotemSettingsOpen = false;
    private boolean isEspSettingsOpen = false;
    private boolean isTargetEspSettingsOpen = false;
    
    private boolean isDraggingWatermark = false;
    private boolean isDraggingTargetHud = false;
    private boolean isDraggingActive = false;
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;

    private int waitingForBind = -1; 

    public ConfigScreen() {
        super(Text.literal("D1dat Client"));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xB0101010);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        
        int width = 600; int height = 350;
        int x = (this.width - width) / 2; int y = (this.height - height) / 2;

        context.fill(x, y, x + width, y + height, 0xF0181818);
        context.drawBorder(x, y, width, height, 0xFF3A3A3A);

        context.fill(x, y, x + width, y + 30, 0xFF202020);
        context.drawTextWithShadow(this.textRenderer, "D1dat Client", x + 10, y + 10, 0xFF9B30FF);
        
        drawTabButton(context, "Modules", x + 100, y + 5, 80, 20, currentTab == 0, mouseX, mouseY);
        drawTabButton(context, "HUD Editor", x + 190, y + 5, 80, 20, currentTab == 1, mouseX, mouseY);

        if (currentTab == 0) {
            context.fill(x, y + 30, x + 120, y + height, 0xFF151515);
            String[] cats = {"Combat", "Movement", "Render", "Misc"};
            for (int i = 0; i < cats.length; i++) {
                int catY = y + 40 + (i * 20);
                boolean hover = mouseX >= x && mouseX <= x + 120 && mouseY >= catY && mouseY <= catY + 18;
                boolean selected = currentCategory == i;
                if (selected) {
                    context.fill(x, catY, x + 120, catY + 18, 0xFF2A2A2A);
                    context.fill(x, catY, x + 3, catY + 18, 0xFF9B30FF);
                } else if (hover) context.fill(x, catY, x + 120, catY + 18, 0xFF222222);
                context.drawTextWithShadow(this.textRenderer, cats[i], x + 10, catY + 5, selected ? 0xFFFFFF : 0xAAAAAA);
            }

            int modX = x + 130; int modY = y + 40;
            
            // --- МЕНЮ НАСТРОЕК ---
            if (isKillAuraSettingsOpen) {
                drawSubMenu(context, "KillAura Settings", modX, modY, mouseX, mouseY);
                drawSetting(context, "Range", CheatClient.killAuraRange + "", modX + 10, modY + 40, mouseX, mouseY);
                drawSetting(context, "CPS", CheatClient.killAuraCps + "", modX + 10, modY + 70, mouseX, mouseY);
            } else if (isScaffoldSettingsOpen) {
                drawSubMenu(context, "Scaffold Settings", modX, modY, mouseX, mouseY);
                drawModeButton(context, "Mode: ", CheatClient.scaffoldMode, modX + 10, modY + 40, mouseX, mouseY, 2);
            } else if (isTotemSettingsOpen) {
                drawSubMenu(context, "AutoTotem Settings", modX, modY, mouseX, mouseY);
                drawSetting(context, "Health", CheatClient.autoTotemHealth + "", modX + 10, modY + 40, mouseX, mouseY);
            } else if (isEspSettingsOpen) {
                drawSubMenu(context, "ESP Settings", modX, modY, mouseX, mouseY);
                drawModeButton(context, "Mode: ", CheatClient.espMode, modX + 10, modY + 40, mouseX, mouseY, 0);
            } else if (isTargetEspSettingsOpen) {
                drawSubMenu(context, "Target ESP Settings", modX, modY, mouseX, mouseY);
                drawModeButton(context, "Mode: ", CheatClient.targetEspMode, modX + 10, modY + 40, mouseX, mouseY, 1);
            } else {
                // --- КАРТОЧКИ МОДУЛЕЙ ---
                if (currentCategory == 0) { // Combat
                    drawCardWithSettings(context, "KillAura", "Attacks nearby enemies", modX, modY, CheatClient.killAuraEnabled, mouseX, mouseY, CheatClient.bindKillAura);
                    drawCardWithSettings(context, "AutoTotem", "Swaps to totem", modX, modY + 45, CheatClient.autoTotemEnabled, mouseX, mouseY, CheatClient.bindAutoTotem);
                } else if (currentCategory == 1) { // Movement
                    drawCardWithSettings(context, "Scaffold", "Places blocks", modX, modY, CheatClient.scaffoldEnabled, mouseX, mouseY, CheatClient.bindScaffold);
                    drawCard(context, "AutoSprint", "Always sprints", modX, modY + 45, CheatClient.autosprintEnabled, mouseX, mouseY);
                } else if (currentCategory == 2) { // Render
                    drawCardWithSettings(context, "ESP", "Highlights entities", modX, modY, CheatClient.espEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                    drawCardWithSettings(context, "Target ESP", "Effects on target", modX, modY + 45, CheatClient.targetEspEnabled, mouseX, mouseY, GLFW.GLFW_KEY_UNKNOWN);
                    drawCard(context, "Player Outline", "White glow", modX, modY + 90, CheatClient.playerOutlineEnabled, mouseX, mouseY);
                    drawCard(context, "GigaHat", "Cool hat", modX, modY + 135, CheatClient.gigaHatEnabled, mouseX, mouseY);
                    drawCard(context, "Jump Circle", "Circle on jump", modX, modY + 180, CheatClient.jumpCircleEnabled, mouseX, mouseY);
                    drawCard(context, "Block Overlay", "Outlines block", modX, modY + 225, CheatClient.blockOverlayEnabled, mouseX, mouseY);
                }
            }
        } else {
            // HUD EDITOR
            context.drawTextWithShadow(this.textRenderer, "Drag elements to move them", x + 20, y + 40, 0xAAAAAA);
            if (CheatClient.watermarkEnabled) {
                context.fill(CheatClient.watermarkX, CheatClient.watermarkY, CheatClient.watermarkX + 100, CheatClient.watermarkY + 14, 0x80000000);
                context.drawTextWithShadow(this.textRenderer, "D1dat Client", CheatClient.watermarkX + 5, CheatClient.watermarkY + 3, 0xFF9B30FF);
            }
            if (CheatClient.targetHudEnabled) {
                context.fill(CheatClient.targetHudX, CheatClient.targetHudY, CheatClient.targetHudX + 120, CheatClient.targetHudY + 40, 0x90151515);
                context.drawBorder(CheatClient.targetHudX, CheatClient.targetHudY, 120, 40, 0xFF9B30FF);
                context.drawTextWithShadow(this.textRenderer, "Target HUD", CheatClient.targetHudX + 10, CheatClient.targetHudY + 10, 0xFFFFFF);
            }
            int ay = CheatClient.activeModulesY;
            context.drawTextWithShadow(this.textRenderer, "Active:", CheatClient.activeModulesX, ay - 12, 0xFF9B30FF);
            context.drawTextWithShadow(this.textRenderer, "> KillAura", CheatClient.activeModulesX, ay, 0xFFFFFF);
            context.drawTextWithShadow(this.textRenderer, "> Scaffold", CheatClient.activeModulesX, ay + 10, 0xFFFFFF);
        }

        context.drawTextWithShadow(this.textRenderer, "Press R to close", x + width - 100, y + height - 15, 0x888888);

        if (waitingForBind != -1) {
            context.fill(0, 0, this.width, this.height, 0xAA000000);
            context.drawCenteredTextWithShadow(this.textRenderer, "Press a key...", this.width / 2, this.height / 2 - 10, 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer, "ESC - clear", this.width / 2, this.height / 2 + 10, 0xAAAAAA);
        }
    }

    private void drawSubMenu(DrawContext context, String title, int x, int y, int mouseX, int mouseY) {
        context.drawTextWithShadow(this.textRenderer, title, x + 10, y + 10, 0xFFFFFF);
        // Кнопка назад
        boolean hover = mouseX >= x + 200 && mouseX <= x + 260 && mouseY >= y + 10 && mouseY <= y + 25;
        context.fill(x + 200, y + 10, x + 260, y + 25, hover ? 0xFF9B30FF : 0xFF333333);
        context.drawCenteredTextWithShadow(this.textRenderer, "Back", x + 230, y + 14, 0xFFFFFF);
    }

    private void drawCardWithSettings(DrawContext context, String title, String desc, int x, int y, boolean enabled, int mouseX, int mouseY, int bind) {
        context.fill(x, y, x + 260, y + 40, mouseX >= x && mouseX <= x + 260 && mouseY >= y && mouseY <= y + 40 ? 0xFF252525 : 0xFF1C1C1C);
        context.drawBorder(x, y, 260, 40, enabled ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, title, x + 10, y + 6, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, desc, x + 10, y + 20, 0x888888);

        // Тумблер
        int toggleX = x + 260 - 35;
        context.fill(toggleX, y + 12, toggleX + 25, y + 24, enabled ? 0xFF9B30FF : 0xFF444444);
        int circleX = enabled ? toggleX + 14 : toggleX + 2;
        context.fill(circleX, y + 14, circleX + 8, y + 22, 0xFFFFFFFF);

        // Шестеренка (Настройки)
        boolean gearHover = mouseX >= x + 200 && mouseX <= x + 215 && mouseY >= y + 12 && mouseY <= y + 27;
        context.drawCenteredTextWithShadow(this.textRenderer, "S", x + 207, y + 16, gearHover ? 0xFFFFFF : 0x9B30FF);

        // Бинд (если есть)
        if (bind != 0) {
            String bindName = bind == GLFW.GLFW_KEY_UNKNOWN ? "None" : InputUtil.fromKeyCode(bind, 0).getLocalizedText().getString();
            context.drawTextWithShadow(this.textRenderer, "[" + bindName + "]", x + 220, y + 16, 0xAAAAAA);
        }
    }

    private void drawCard(DrawContext context, String title, String desc, int x, int y, boolean enabled, int mouseX, int mouseY) {
        context.fill(x, y, x + 260, y + 40, mouseX >= x && mouseX <= x + 260 && mouseY >= y && mouseY <= y + 40 ? 0xFF252525 : 0xFF1C1C1C);
        context.drawBorder(x, y, 260, 40, enabled ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, title, x + 10, y + 6, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, desc, x + 10, y + 20, 0x888888);
        int toggleX = x + 260 - 35;
        context.fill(toggleX, y + 12, toggleX + 25, y + 24, enabled ? 0xFF9B30FF : 0xFF444444);
        int circleX = enabled ? toggleX + 14 : toggleX + 2;
        context.fill(circleX, y + 14, circleX + 8, y + 22, 0xFFFFFFFF);
    }

    private void drawSetting(DrawContext context, String name, String value, int x, int y, int mouseX, int mouseY) {
        context.drawTextWithShadow(this.textRenderer, name + ": " + value, x, y + 5, 0xFFFFFF);
        context.fill(x + 80, y, x + 100, y + 20, mouseX >= x + 80 && mouseX <= x + 100 && mouseY >= y && mouseY <= y + 20 ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, "-", x + 87, y + 6, 0xFFFFFF);
        context.fill(x + 110, y, x + 130, y + 20, mouseX >= x + 110 && mouseX <= x + 130 && mouseY >= y && mouseY <= y + 20 ? 0xFF9B30FF : 0xFF333333);
        context.drawTextWithShadow(this.textRenderer, "+", x + 117, y + 6, 0xFFFFFF);
    }

    private void drawModeButton(DrawContext context, String prefix, int mode, int x, int y, int mouseX, int mouseY, int type) {
        context.fill(x, y, x + 150, y + 20, mouseX >= x && mouseX <= x + 150 && mouseY >= y && mouseY <= y + 20 ? 0xFF9B30FF : 0xFF333333);
        String modeName = "";
        if (type == 0) modeName = switch (mode) { case 0 -> "3D Box"; case 1 -> "Marker"; case 2 -> "HP Bar"; case 3 -> "Scanner"; default -> "Unknown"; };
        else if (type == 1) modeName = switch (mode) { case 0 -> "Spirits"; case 1 -> "Pulse"; case 2 -> "Ring"; default -> "Unknown"; };
        else if (type == 2) modeName = switch (mode) { case 0 -> "Normal"; case 1 -> "Tower"; case 2 -> "Forward"; default -> "Unknown"; };
        context.drawTextWithShadow(this.textRenderer, prefix + modeName, x + 5, y + 6, 0xFFFFFF);
    }

    private void drawTabButton(DrawContext context, String text, int x, int y, int w, int h, boolean active, int mouseX, int mouseY) {
        context.fill(x, y, x + w, y + h, active ? 0xFF9B30FF : (mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h ? 0xFF333333 : 0xFF202020));
        context.drawCenteredTextWithShadow(this.textRenderer, text, x + w / 2, y + 6, active ? 0xFFFFFF : 0xAAAAAA);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (waitingForBind != -1) return true; 
        int x = (this.width - 600) / 2; int y = (this.height - 350) / 2;

        // Вкладки
        if (mouseX >= x + 100 && mouseX <= x + 180 && mouseY >= y + 5 && mouseY <= y + 25) { currentTab = 0; return true; }
        if (mouseX >= x + 190 && mouseX <= x + 270 && mouseY >= y + 5 && mouseY <= y + 25) { currentTab = 1; return true; }

        if (currentTab == 0) {
            // Категории
            String[] cats = {"Combat", "Movement", "Render", "Misc"};
            for (int i = 0; i < cats.length; i++) {
                if (mouseX >= x && mouseX <= x + 120 && mouseY >= y + 40 + (i * 20) && mouseY <= y + 58 + (i * 20)) {
                    currentCategory = i; isKillAuraSettingsOpen = false; isScaffoldSettingsOpen = false; isTotemSettingsOpen = false; isEspSettingsOpen = false; isTargetEspSettingsOpen = false; return true;
                }
            }

            int modX = x + 130; int modY = y + 40;
            if (isKillAuraSettingsOpen) {
                if (mouseX >= modX + 200 && mouseX <= modX + 260 && mouseY >= modY + 10 && mouseY <= modY + 25) { isKillAuraSettingsOpen = false; return true; }
                if (mouseX >= modX + 90 && mouseX <= modX + 110 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.killAuraRange = Math.max(1.0f, CheatClient.killAuraRange - 0.5f); return true; }
                if (mouseX >= modX + 120 && mouseX <= modX + 140 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.killAuraRange = Math.min(6.0f, CheatClient.killAuraRange + 0.5f); return true; }
            } else if (isScaffoldSettingsOpen) {
                if (mouseX >= modX + 200 && mouseX <= modX + 260 && mouseY >= modY + 10 && mouseY <= modY + 25) { isScaffoldSettingsOpen = false; return true; }
                if (mouseX >= modX + 10 && mouseX <= modX + 160 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.scaffoldMode = (CheatClient.scaffoldMode + 1) % 3; return true; }
            } else if (isTotemSettingsOpen) {
                if (mouseX >= modX + 200 && mouseX <= modX + 260 && mouseY >= modY + 10 && mouseY <= modY + 25) { isTotemSettingsOpen = false; return true; }
                if (mouseX >= modX + 90 && mouseX <= modX + 110 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.autoTotemHealth = Math.max(1.0f, CheatClient.autoTotemHealth - 1.0f); return true; }
                if (mouseX >= modX + 120 && mouseX <= modX + 140 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.autoTotemHealth = Math.min(20.0f, CheatClient.autoTotemHealth + 1.0f); return true; }
            } else if (isEspSettingsOpen) {
                if (mouseX >= modX + 200 && mouseX <= modX + 260 && mouseY >= modY + 10 && mouseY <= modY + 25) { isEspSettingsOpen = false; return true; }
                if (mouseX >= modX + 10 && mouseX <= modX + 160 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.espMode = (CheatClient.espMode + 1) % 4; return true; }
            } else if (isTargetEspSettingsOpen) {
                if (mouseX >= modX + 200 && mouseX <= modX + 260 && mouseY >= modY + 10 && mouseY <= modY + 25) { isTargetEspSettingsOpen = false; return true; }
                if (mouseX >= modX + 10 && mouseX <= modX + 160 && mouseY >= modY + 40 && mouseY <= modY + 60) { CheatClient.targetEspMode = (CheatClient.targetEspMode + 1) % 3; return true; }
            } else {
                // Клики по карточкам
                if (currentCategory == 0) {
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 12 && mouseY <= modY + 24) { CheatClient.killAuraEnabled = !CheatClient.killAuraEnabled; return true; }
                    if (mouseX >= modX + 200 && mouseX <= modX + 215 && mouseY >= modY + 12 && mouseY <= modY + 27) { isKillAuraSettingsOpen = true; return true; }
                    if (mouseX >= modX + 220 && mouseX <= modX + 260 && mouseY >= modY + 12 && mouseY <= modY + 27) { waitingForBind = 0; return true; }

                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 57 && mouseY <= modY + 69) { CheatClient.autoTotemEnabled = !CheatClient.autoTotemEnabled; return true; }
                    if (mouseX >= modX + 200 && mouseX <= modX + 215 && mouseY >= modY + 57 && mouseY <= modY + 72) { isTotemSettingsOpen = true; return true; }
                    if (mouseX >= modX + 220 && mouseX <= modX + 260 && mouseY >= modY + 57 && mouseY <= modY + 72) { waitingForBind = 2; return true; }
                } else if (currentCategory == 1) {
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 12 && mouseY <= modY + 24) { CheatClient.scaffoldEnabled = !CheatClient.scaffoldEnabled; return true; }
                    if (mouseX >= modX + 200 && mouseX <= modX + 215 && mouseY >= modY + 12 && mouseY <= modY + 27) { isScaffoldSettingsOpen = true; return true; }
                    if (mouseX >= modX + 220 && mouseX <= modX + 260 && mouseY >= modY + 12 && mouseY <= modY + 27) { waitingForBind = 1; return true; }
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 57 && mouseY <= modY + 69) { CheatClient.autosprintEnabled = !CheatClient.autosprintEnabled; return true; }
                } else if (currentCategory == 2) {
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 12 && mouseY <= modY + 24) { CheatClient.espEnabled = !CheatClient.espEnabled; return true; }
                    if (mouseX >= modX + 200 && mouseX <= modX + 215 && mouseY >= modY + 12 && mouseY <= modY + 27) { isEspSettingsOpen = true; return true; }
                    
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 57 && mouseY <= modY + 69) { CheatClient.targetEspEnabled = !CheatClient.targetEspEnabled; return true; }
                    if (mouseX >= modX + 200 && mouseX <= modX + 215 && mouseY >= modY + 57 && mouseY <= modY + 72) { isTargetEspSettingsOpen = true; return true; }

                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 102 && mouseY <= modY + 114) { CheatClient.playerOutlineEnabled = !CheatClient.playerOutlineEnabled; return true; }
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 147 && mouseY <= modY + 159) { CheatClient.gigaHatEnabled = !CheatClient.gigaHatEnabled; return true; }
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 192 && mouseY <= modY + 204) { CheatClient.jumpCircleEnabled = !CheatClient.jumpCircleEnabled; return true; }
                    if (mouseX >= modX + 225 && mouseX <= modX + 255 && mouseY >= modY + 237 && mouseY <= modY + 249) { CheatClient.blockOverlayEnabled = !CheatClient.blockOverlayEnabled; return true; }
                }
            }
        } else if (currentTab == 1) {
            if (mouseX >= CheatClient.watermarkX && mouseX <= CheatClient.watermarkX + 100 && mouseY >= CheatClient.watermarkY && mouseY <= CheatClient.watermarkY + 14) { isDraggingWatermark = true; dragOffsetX = mouseX - CheatClient.watermarkX; dragOffsetY = mouseY - CheatClient.watermarkY; return true; }
            if (mouseX >= CheatClient.targetHudX && mouseX <= CheatClient.targetHudX + 120 && mouseY >= CheatClient.targetHudY && mouseY <= CheatClient.targetHudY + 40) { isDraggingTargetHud = true; dragOffsetX = mouseX - CheatClient.targetHudX; dragOffsetY = mouseY - CheatClient.targetHudY; return true; }
            if (mouseX >= CheatClient.activeModulesX && mouseX <= CheatClient.activeModulesX + 80 && mouseY >= CheatClient.activeModulesY - 12 && mouseY <= CheatClient.activeModulesY + 30) { isDraggingActive = true; dragOffsetX = mouseX - CheatClient.activeModulesX; dragOffsetY = mouseY - CheatClient.activeModulesY; return true; }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (isDraggingWatermark) { CheatClient.watermarkX = (int) (mouseX - dragOffsetX); CheatClient.watermarkY = (int) (mouseY - dragOffsetY); return true; }
        if (isDraggingTargetHud) { CheatClient.targetHudX = (int) (mouseX - dragOffsetX); CheatClient.targetHudY = (int) (mouseY - dragOffsetY); return true; }
        if (isDraggingActive) { CheatClient.activeModulesX = (int) (mouseX - dragOffsetX); CheatClient.activeModulesY = (int) (mouseY - dragOffsetY); return true; }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) { isDraggingWatermark = false; isDraggingTargetHud = false; isDraggingActive = false; }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForBind != -1) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
                if (waitingForBind == 0) CheatClient.bindKillAura = GLFW.GLFW_KEY_UNKNOWN;
                else if (waitingForBind == 1) CheatClient.bindScaffold = GLFW.GLFW_KEY_UNKNOWN;
                else if (waitingForBind == 2) CheatClient.bindAutoTotem = GLFW.GLFW_KEY_UNKNOWN;
                waitingForBind = -1; return true;
            }
            if (keyCode == GLFW.GLFW_KEY_W || keyCode == GLFW.GLFW_KEY_A || keyCode == GLFW.GLFW_KEY_S || keyCode == GLFW.GLFW_KEY_D || keyCode == GLFW.GLFW_KEY_SPACE) return true;

            if (waitingForBind == 0) CheatClient.bindKillAura = keyCode;
            else if (waitingForBind == 1) CheatClient.bindScaffold = keyCode;
            else if (waitingForBind == 2) CheatClient.bindAutoTotem = keyCode;
            waitingForBind = -1; return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
                        }
