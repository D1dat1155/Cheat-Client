package com.cheat.mixin;

import com.cheat.CheatClient;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class SwingAnimationMixin {

    @Inject(
            method = "applyEquipOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V",
            at = @At("TAIL")
    )
    private void onApplyEquipOffset(MatrixStack matrices, Arm arm, float equipProgress, CallbackInfo ci) {
        float side = (arm == Arm.RIGHT) ? 1.0f : -1.0f;

        if (CheatClient.swingPosEnabled) {
            matrices.translate(side * CheatClient.swingPosX, CheatClient.swingPosY, CheatClient.swingPosZ);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(CheatClient.swingRotX));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * CheatClient.swingRotY));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * CheatClient.swingRotZ));
        } else if (CheatClient.swingAnimMode == 6) {
            matrices.translate(side * 0.08f, -0.10f, -0.05f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-10.0f));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 75.0f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -25.0f));
        }
    }

    @Inject(
            method = "applySwingOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onApplySwingOffset(MatrixStack matrices, Arm arm, float swingProgress, CallbackInfo ci) {
        if (!CheatClient.swingAnimEnabled || CheatClient.swingAnimMode <= 0) return;

        float t = swingProgress;
        float inten = CheatClient.swingAnimIntensity;
        int mode = CheatClient.swingAnimMode;
        float side = (arm == Arm.RIGHT) ? 1.0f : -1.0f;

        float sinT = MathHelper.sin(t * (float) Math.PI);
        float sinSqrt = MathHelper.sin(MathHelper.sqrt(t) * (float) Math.PI);
        float easeOut = 1.0f - (1.0f - t) * (1.0f - t);

        if (mode == 1) {
            float s = MathHelper.sin(t * t * (float) Math.PI);
            matrices.translate(side * 0.10f * sinT * inten, -0.14f * s * inten, 0.06f * sinT * inten);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-42.0f * s * inten));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 22.0f * sinT * inten));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 12.0f * sinT * inten));
        } else if (mode == 2) {
            matrices.translate(side * 0.24f * sinT * inten, -0.06f * sinT * inten, -0.14f * easeOut * inten);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 58.0f * sinT * inten));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -32.0f * sinT * inten));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-18.0f * sinT * inten));
        } else if (mode == 3) {
            matrices.translate(0.0f, -0.04f * sinSqrt * inten, -0.10f * sinSqrt * inten);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 110.0f * t * inten));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-24.0f * sinSqrt * inten));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 15.0f * sinSqrt * inten));
        } else if (mode == 4) {
            matrices.translate(side * 0.08f * sinT * inten, -0.11f * sinT * inten, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) Math.sin(t * 2.0 * Math.PI) * 32.0f * inten));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-28.0f * sinT * inten));
        } else if (mode == 5) {
            matrices.translate(
                    side * CheatClient.viewModelX * sinT * inten,
                    CheatClient.viewModelY * sinT * inten,
                    CheatClient.viewModelZ * sinT * inten
            );
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(CheatClient.swingHandRotX * sinT * inten));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(CheatClient.swingHandRotY * sinT * inten));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(CheatClient.swingHandRotZ * sinT * inten));
        } else if (mode == 6) {
            // Side / Боком
            float sideSin = MathHelper.sin(t * (float) Math.PI);
            float sideCos = MathHelper.cos(t * (float) Math.PI);
            matrices.translate(
                    side * 0.14f * sideSin * inten,
                    -0.06f * sideSin * inten,
                    -0.12f * sideSin * inten
            );
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * (22.0f * sideSin - 12.0f * sideCos) * inten));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -30.0f * sideSin * inten));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-18.0f * sideSin * inten));
        }

        ci.cancel();
    }
}
