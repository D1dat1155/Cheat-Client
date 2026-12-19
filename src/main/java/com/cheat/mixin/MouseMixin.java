package com.cheat.mixin;

import com.cheat.CheatClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Shadow private double x;
    @Shadow private double y;

    @Inject(method = "onCursorPos(JDD)V", at = @At("HEAD"), cancellable = true)
    private void onCursorPos(long window, double x, double y, CallbackInfo ci) {
        if (CheatClient.freelookEnabled || CheatClient.freeCamEnabled) {
            double dx = x - this.x;
            double dy = y - this.y;
            this.x = x;
            this.y = y;

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null) {
                double sensitivity = client.options.getMouseSensitivity().getValue();
                float dYaw = (float)(dx * sensitivity * 0.15);
                float dPitch = (float)(dy * sensitivity * 0.15);

                if (CheatClient.freeCamEnabled) {
                    CheatClient.freeCamYaw += dYaw;
                    CheatClient.freeCamPitch += dPitch;
                    if (CheatClient.freeCamPitch > 90f) CheatClient.freeCamPitch = 90f;
                    if (CheatClient.freeCamPitch < -90f) CheatClient.freeCamPitch = -90f;
                } else {
                    CheatClient.freelookYaw += dYaw;
                    CheatClient.freelookPitch += dPitch;
                    if (CheatClient.freelookPitch > 90f) CheatClient.freelookPitch = 90f;
                    if (CheatClient.freelookPitch < -90f) CheatClient.freelookPitch = -90f;
                }
            }
            ci.cancel();
        }
    }
}
