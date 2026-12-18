package com.cheat.mixin;

import com.cheat.CheatClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    private double cheatLastX, cheatLastY;
    private boolean cheatHasLast = false;

    @Inject(method = "onMouseCursorPos(JDD)V", at = @At("HEAD"), cancellable = true)
    private void onMouseCursorPos(long window, double x, double y, CallbackInfo ci) {
        if (CheatClient.freelookEnabled && !CheatClient.freeCamEnabled) {
            if (!cheatHasLast) {
                cheatLastX = x;
                cheatLastY = y;
                cheatHasLast = true;
                ci.cancel();
                return;
            }
            double dx = x - cheatLastX;
            double dy = y - cheatLastY;
            cheatLastX = x;
            cheatLastY = y;

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null) {
                double sensitivity = client.options.getMouseSensitivity().getValue();
                CheatClient.freelookYaw += (float)(dx * sensitivity * 0.15);
                CheatClient.freelookPitch += (float)(dy * sensitivity * 0.15);
                if (CheatClient.freelookPitch > 90f) CheatClient.freelookPitch = 90f;
                if (CheatClient.freelookPitch < -90f) CheatClient.freelookPitch = -90f;
            }
            ci.cancel();
        } else {
            cheatHasLast = false;
        }
    }
}
