package com.cheat.mixin;

import com.cheat.CheatClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin {
    @Shadow private Vec3d pos;
    @Shadow private float yaw;
    @Shadow private float pitch;

    @Inject(method = "update(Lnet/minecraft/world/BlockView;Lnet/minecraft/entity/Entity;ZZF)V", at = @At("TAIL"))
    private void onUpdate(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        if (CheatClient.freeCamEnabled) {
            this.pos = CheatClient.freeCamPos;
            this.yaw = CheatClient.freeCamYaw;
            this.pitch = CheatClient.freeCamPitch;
        } else if (CheatClient.freelookEnabled) {
            this.yaw = CheatClient.freelookYaw;
            this.pitch = CheatClient.freelookPitch;
        }
    }
}
