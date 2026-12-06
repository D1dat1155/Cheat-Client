package com.cheat.mixin;

import com.cheat.CheatClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true)
    private void onRenderFireOverlay(DrawContext context, float tickDelta, CallbackInfo ci) {
        // Если в клиенте включен NoFire, отменяем отрисовку огня
        if (CheatClient.noFireEnabled) {
            ci.cancel();
        }
    }
}
