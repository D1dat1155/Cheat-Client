package com.cheat;

import net.minecraft.client.gui.DrawContext;

public class Snowfall {

    public static void render(DrawContext context, int width, int height) {
        if (width <= 0 || height <= 0) return;

        float timeSec = (System.currentTimeMillis() % 3_600_000L) / 1000f;
        int count = 40;

        for (int i = 0; i < count; i++) {
            int seed = i * 92821;
            int baseX = Math.floorMod(seed * 31, width);

            float fallSpeed = 22f + (seed % 35);
            float y = ((timeSec * fallSpeed + (seed % (height + 20))) % (height + 20)) - 10f;

            float x = baseX + (float) Math.sin(timeSec * 1.2f + i) * 10f;
            if (x < -5) x += width + 10;
            if (x > width + 5) x -= width + 10;

            int alpha = 90 + (seed % 80);
            int color = (alpha << 24) | 0xEAF4FF;

            int ix = (int) x;
            int iy = (int) y;
            context.fill(ix - 1, iy, ix + 2, iy + 1, color);
            context.fill(ix, iy - 1, ix + 1, iy + 2, color);
        }
    }
}
