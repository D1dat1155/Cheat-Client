package com.cheat.mixin;

import com.cheat.CheatClient;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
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

        if (CheatClient.handGlowEnabled) {
            int c = CheatClient.getHandGlowColor();
            float r = ((c >> 16) & 0xFF) / 255f;
            float g = ((c >> 8) & 0xFF) / 255f;
            float b = (c & 0xFF) / 255f;

            float pulse = 0.75f + 0.25f * (float) Math.sin(System.currentTimeMillis() / 180.0);
            float alpha = Math.max(0.05f, Math.min(1.0f, CheatClient.handGlowIntensity * pulse));

            RenderSystem.enableBlend();
            RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA,
                    com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE);
            RenderSystem.depthMask(false);
            RenderSystem.setShaderColor(r, g, b, alpha);
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("TAIL"))
    private void afterRenderFirstPersonItem(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                            float swingProgress, ItemStack item, float equipProgress,
                                            MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                                            CallbackInfo ci) {
        if (CheatClient.handGlowEnabled) {
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }
}
