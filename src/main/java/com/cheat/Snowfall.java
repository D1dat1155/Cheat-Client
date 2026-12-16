package com.cheat;

import net.minecraft.client.gui.DrawContext;

public class Snowfall {

    public static void render(DrawContext context, int width, int height) {
        if (width <= 0 || height <= 0) return;

        // ВАЖНО: время по модулю, иначе float теряет точность и снег стоит
        float timeSec = (System.currentTimeMillis() % 3_600_000L) / 1000f;

        int baseCount = (CheatClient.snowCount > 0) ? CheatClient.snowCount : 90;
        baseCount = Math.max(30, Math.min(baseCount, 240));

        float sizeScale = (CheatClient.snowSize > 0f) ? CheatClient.snowSize : 1.4f;
        float range = (CheatClient.snowRange > 0f) ? CheatClient.snowRange : 20f;

        for (int layer = 0; layer < 3; layer++) {
            int layerCount = switch (layer) {
                case 0 -> baseCount / 2;
                case 1 -> baseCount / 3;
                default -> baseCount / 4;
            };

            float layerSize = sizeScale * switch (layer) { case 0 -> 0.6f; case 1 -> 1.0f; default -> 1.5f; };
            float speedMul = switch (layer) { case 0 -> 0.55f; case 1 -> 0.85f; default -> 1.25f; };
            int alphaBase = switch (layer) { case 0 -> 70; case 1 -> 115; default -> 165; };

            for (int i = 0; i < layerCount; i++) {
                int seed = i * 92821 + layer * 7919;
                int baseX = Math.floorMod(seed * 31, width);

                float fallSpeed = (18f + (seed % 35)) * speedMul * (0.8f + range / 50f);
                float y = ((timeSec * fallSpeed + (seed % (height + 40))) % (height + 40)) - 20f;

                float swayAmp = 8f + (seed % 12) + layer * 4f;
                float x = baseX + (float) Math.sin(timeSec * (1.0f + (seed % 5) * 0.1f) + i * 0.7f + layer) * swayAmp;

                if (x < -10) x += width + 20;
                if (x > width + 10) x -= width + 20;

                int size = Math.max(1, Math.round((1 + (seed % 2)) * layerSize));
                int baseAlpha = alphaBase + (seed % 40);

                float fade = 1f;
                if (y < 20f) fade = Math.max(0f, y / 20f);
                if (y > height - 20f) fade = Math.max(0f, (height - y) / 20f);

                int alpha = Math.max(0, Math.min(255, (int) (baseAlpha * fade)));
                if (alpha <= 4) continue;

                int color = (alpha << 24) | 0xEAF4FF;
                drawFlake(context, x, y, size, color);
            }
        }
    }

    private static void drawFlake(DrawContext context, float x, float y, int size, int color) {
        int ix = (int) x;
        int iy = (int) y;

        int glowColor = ((color >>> 24) / 3 << 24) | 0xFFFFFF;
        if (size >= 2) {
            context.fill(ix - size - 1, iy - size - 1, ix + size + 2, iy + size + 2, glowColor);
        }

        context.fill(ix - size, iy, ix + size + 1, iy + 1, color);
        context.fill(ix, iy - size, ix + 1, iy + size + 1, color);

        if (size >= 2) {
            int arm = size - 1;
            context.fill(ix - arm, iy - arm, ix - arm + 1, iy - arm + 1, color);
            context.fill(ix + arm, iy + arm, ix + arm + 1, iy + arm + 1, color);
            context.fill(ix + arm, iy - arm, ix + arm + 1, iy - arm + 1, color);
            context.fill(ix - arm, iy + arm, ix - arm + 1, iy + arm + 1, color);
        }
    }
}
