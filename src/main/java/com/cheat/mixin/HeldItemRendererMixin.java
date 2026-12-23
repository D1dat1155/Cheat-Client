package com.cheat.mixin;

import com.cheat.CheatClient;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void onRenderFirstPersonItem(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                         float swingProgress, ItemStack item, float equipProgress,
                                         MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                                         CallbackInfo ci) {
        if (CheatClient.viewModelEnabled) {
            matrices.translate(CheatClient.viewModelX, CheatClient.viewModelY, CheatClient.viewModelZ);
        }
    }

    @Inject(
            method = "renderFirstPersonItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;pop()V", ordinal = 0, shift = At.Shift.BEFORE)
    )
    private void onRenderFirstPersonItemBeforePop(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                                  float swingProgress, ItemStack item, float equipProgress,
                                                  MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                                                  CallbackInfo ci) {
        if (!CheatClient.handGlowEnabled || hand != Hand.MAIN_HAND) return;
        if (!(vertexConsumers instanceof VertexConsumerProvider.Immediate immediate)) return;

        int color = CheatClient.getHandGlowColor();
        float pulse = 0.65f + 0.35f * (float) Math.sin(System.currentTimeMillis() / 180.0);
        float alpha = Math.min(1f, CheatClient.handGlowIntensity * pulse);
        if (alpha <= 0.02f) return;

        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        Matrix4f mat = matrices.peek().getPositionMatrix();
        VertexConsumer vc = immediate.getBuffer(RenderLayer.getLines());

        float x1 = -0.36f, y1 = -0.36f, z1 = -0.46f;
        float x2 = 0.36f, y2 = 0.36f, z2 = 0.36f;

        drawBox(vc, mat, x1 - 0.06f, y1 - 0.06f, z1 - 0.06f, x2 + 0.06f, y2 + 0.06f, z2 + 0.06f, r, g, b, alpha * 0.25f);
        drawBox(vc, mat, x1 - 0.03f, y1 - 0.03f, z1 - 0.03f, x2 + 0.03f, y2 + 0.03f, z2 + 0.03f, r, g, b, alpha * 0.5f);
        drawBox(vc, mat, x1, y1, z1, x2, y2, z2, r, g, b, alpha);

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        immediate.draw(RenderLayer.getLines());
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static void drawBox(VertexConsumer vc, Matrix4f mat,
                                float x1, float y1, float z1, float x2, float y2, float z2,
                                float r, float g, float b, float a) {
        float[] cx = {x1, x2, x2, x1, x1, x2, x2, x1};
        float[] cy = {y1, y1, y2, y2, y1, y1, y2, y2};
        float[] cz = {z1, z1, z1, z1, z2, z2, z2, z2};

        int[][] edges = {
                {0, 1}, {1, 2}, {2, 3}, {3, 0},
                {4, 5}, {5, 6}, {6, 7}, {7, 4},
                {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };

        for (int[] e : edges) {
            int i1 = e[0], i2 = e[1];
            vc.vertex(mat, cx[i1], cy[i1], cz[i1]).color(r, g, b, a).normal(mat, 0f, 1f, 0f).next();
            vc.vertex(mat, cx[i2], cy[i2], cz[i2]).color(r, g, b, a).normal(mat, 0f, 1f, 0f).next();
        }
    }
}
