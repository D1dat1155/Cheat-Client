package com.cheat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {

    public ConfigScreen() {
        super(Text.literal("Cheat Client GUI"));
    }

    @Override
    protected void init() {
        // Кнопка включения/выключения водяного знака
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Watermark: " + (CheatClient.watermarkEnabled ? "ON" : "OFF")),
                button -> {
                    CheatClient.watermarkEnabled = !CheatClient.watermarkEnabled;
                    button.setMessage(Text.literal("Watermark: " + (CheatClient.watermarkEnabled ? "ON" : "OFF")));
                }
        ).dimensions(this.width / 2 - 100, this.height / 2 - 20, 200, 20).build());

        // Кнопка закрытия
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Close"),
                button -> this.close()
        ).dimensions(this.width / 2 - 100, this.height / 2 + 10, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }
}
