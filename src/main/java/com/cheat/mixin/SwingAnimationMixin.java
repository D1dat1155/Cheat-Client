package com.cheat.mixin;

import com.cheat.CheatClient;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class SwingAnimationMixin {

    @Inject(method = "applySwingOffset", at = @At("HEAD"), cancellable = true, require = 0)
    private void onApplySwingOffset(MatrixStack matrices, int armX, float swingProgress, CallbackInfo ci) {
        if (!CheatClient.swingAnimEnabled || CheatClient.swingAnimMode <= 0) return;

        float sp = swingProgress;
        float inten = CheatClient.swingAnimIntensity;
        int mode = CheatClient.swingAnimMode;

        if (mode == 1) { // Smooth
            float f = MathHelper.sin(MathHelper.sqrt(sp) * (float) Math.PI);
            matrices.translate(0.0f, -0.10f * f * inten, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-25.0f * sp * inten));
        } else if (mode == 2) { // Slide
            matrices.translate(armX * 0.15f * sp * inten, 0.05f * sp * inten, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(armX * 18.0f * sp * inten));
        } else if (mode == 3) { // Rotate
            matrices.translate(0.0f, -0.05f * MathHelper.sin(sp * (float) Math.PI) * inten, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f * sp * inten));
        } else if (mode == 4) { // Custom
            matrices.translate(
                    armX * CheatClient.viewModelX * sp * inten,
                    CheatClient.viewModelY * sp * inten,
                    CheatClient.viewModelZ * sp * inten
            );
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(CheatClient.swingHandRotX * sp * inten));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(CheatClient.swingHandRotY * sp * inten));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(CheatClient.swingHandRotZ * sp * inten));
        }
        ci.cancel();
    }
}
