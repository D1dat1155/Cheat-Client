package com.cheat.mixin;

import com.cheat.CheatClient;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class SwingAnimationMixin {

    @Inject(method = "applySwingOffset", at = @At("HEAD"), cancellable = true, require = 0)
    private void onApplySwingOffset(MatrixStack matrices, Arm arm, float swingProgress, CallbackInfo ci) {
        if (!CheatClient.swingAnimEnabled || CheatClient.swingAnimMode <= 0) return;

        float sp = swingProgress;
        float inten = CheatClient.swingAnimIntensity;
        int mode = CheatClient.swingAnimMode;
        // В Yarn 1.21.1 Arm — это enum, а не int. 
        // Для левой руки (OFF_HAND) инвертируем движения.
        float side = (arm == Arm.LEFT) ? -1.0f : 1.0f;

        if (mode == 1) { // Smooth
            float f = (float) Math.sin(Math.sqrt(sp) * Math.PI);
            matrices.translate(0.0f, -0.10f * f * inten, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-25.0f * sp * inten));
        } else if (mode == 2) { // Slide
            matrices.translate(0.15f * side * sp * inten, 0.05f * sp * inten, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 18.0f * sp * inten));
        } else if (mode == 3) { // Rotate
            matrices.translate(0.0f, -0.05f * (float) Math.sin(sp * Math.PI) * inten, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f * sp * inten));
        } else if (mode == 4) { // Custom
            matrices.translate(
                    side * CheatClient.viewModelX * sp * inten,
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
