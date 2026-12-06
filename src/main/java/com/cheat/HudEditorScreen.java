package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {
    private boolean draggingTarget = false;
    private boolean draggingWatermark = false;
    private boolean draggingArrayList = false;

    public HudEditorScreen() {
        super(Text.literal("HUD Editor"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Затемнение фона
        context.fill(0, 0, this.width, this.height, 0x80000000);

        // Сетка (как на скрине)
        for (int i = 0; i < this.width; i += 50) context.fill(i, 0, i + 1, this.height, 0x20FFFFFF);
        for (int i = 0; i < this.height; i += 50) context.fill(0, i, this.width, i + 1, 0x20FFFFFF);

        // Рисуем элементы HUD (чтобы их можно было двигать)
        // 1. Watermark
        context.drawTextWithShadow(this.textRenderer, Text.literal("§bGravity §fClient"), AutoRunMod.watermarkX, AutoRunMod.watermarkY, 0xFFFFFFFF);
        if (isMouseOver(mouseX, mouseY, AutoRunMod.watermarkX, AutoRunMod.watermarkY, 80, 10)) {
            context.drawBorder(AutoRunMod.watermarkX - 2, AutoRunMod.watermarkY - 2, 84, 14, 0xFF00FFFF);
        }

        // 2. Target HUD (Заглушка)
        context.fill(AutoRunMod.hudX, AutoRunMod.hudY, AutoRunMod.hudX + 120, AutoRunMod.hudY + 40, 0xB0000000);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Target HUD"), AutoRunMod.hudX + 10, AutoRunMod.hudY + 10, 0xFFFF5555);
        context.fill(AutoRunMod.hudX + 10, AutoRunMod.hudY + 25, AutoRunMod.hudX + 110, AutoRunMod.hudY + 30, 0xFF550000);
        context.fill(AutoRunMod.hudX + 10, AutoRunMod.hudY + 25, AutoRunMod.hudX + 80, AutoRunMod.hudY + 30, 0xFF00FF00);
        if (isMouseOver(mouseX, mouseY, AutoRunMod.hudX, AutoRunMod.hudY, 120, 40)) {
            context.drawBorder(AutoRunMod.hudX - 2, AutoRunMod.hudY - 2, 124, 44, 0xFF00FFFF);
        }

        // 3. Array List (Список модулей)
        int listY = AutoRunMod.arrayListY;
        if (AutoRunMod.isSprintEnabled) { context.drawTextWithShadow(this.textRenderer, Text.literal("§bSprint"), AutoRunMod.arrayListX, listY, 0xFFFFFFFF); listY += 12; }
        if (AutoRunMod.isAimBotEnabled) { context.drawTextWithShadow(this.textRenderer, Text.literal("§bAimBot"), AutoRunMod.arrayListX, listY, 0xFFFFFFFF); listY += 12; }
        if (AutoRunMod.isEspEnabled) { context.drawTextWithShadow(this.textRenderer, Text.literal("§bESP"), AutoRunMod.arrayListX, listY, 0xFFFFFFFF); listY += 12; }
        
        if (isMouseOver(mouseX, mouseY, AutoRunMod.arrayListX, AutoRunMod.arrayListY, 60, 40)) {
            context.drawBorder(AutoRunMod.arrayListX - 2, AutoRunMod.arrayListY - 2, 64, 44, 0xFF00FFFF);
        }

        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Перетаскивай элементы мышкой. Нажми ESC чтобы выйти."), this.width / 2, this.height - 30, 0xFFAAAAAA);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (isMouseOver(mouseX, mouseY, AutoRunMod.watermarkX, AutoRunMod.watermarkY, 80, 10)) draggingWatermark = true;
            if (isMouseOver(mouseX, mouseY, AutoRunMod.hudX, AutoRunMod.hudY, 120, 40)) draggingTarget = true;
            if (isMouseOver(mouseX, mouseY, AutoRunMod.arrayListX, AutoRunMod.arrayListY, 60, 40)) draggingArrayList = true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingWatermark) { AutoRunMod.watermarkX = (int) mouseX - 40; AutoRunMod.watermarkY = (int) mouseY - 5; }
        if (draggingTarget) { AutoRunMod.hudX = (int) mouseX - 60; AutoRunMod.hudY = (int) mouseY - 20; }
        if (draggingArrayList) { AutoRunMod.arrayListX = (int) mouseX - 30; AutoRunMod.arrayListY = (int) mouseY - 20; }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingWatermark = false;
        draggingTarget = false;
        draggingArrayList = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private boolean isMouseOver(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean shouldPause() { return false; }
  }
