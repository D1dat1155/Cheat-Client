package com.cheat;

import net.minecraft.client.gui.DrawContext;

public class Snowfall {
    public static void render(DrawContext context, int width, int height) {
        long time = System.currentTimeMillis();
        int count = 60;
        for (int i = 0; i < count; i++) {
            int seed = i * 92821;
            float baseX = (seed % width);
            float fallSpeed = 20 + (seed % 40);
            float y = ((time * fallSpeed / 1000f + seed) % (height + 20)) - 10;
            float x = baseX + (float)Math.sin(time / 1000.0 * 1.2 + i) * 15;
            int size = 1 + (seed % 2);
            int alpha = 120 + (seed % 80);
            int color = (alpha << 24) | 0xFFFFFF;
            drawFlake(context, x, y, size, color);
        }
    }

    private static void drawFlake(DrawContext context, float x, float y, int size, int color) {
        context.fill((int)x - size, (int)y, (int)x + size, (int)y + 1, color);
        context.fill((int)x, (int)y - size, (int)x + 1, (int)y + size, color);
    }
}
