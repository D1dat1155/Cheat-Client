package com.cheat.mixin;

import com.cheat.CheatClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public class ItemUseDelayMixin {

    @Inject(method = "interactItem", at = @At("HEAD"), cancellable = true)
    private void onInteractItem(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if (!CheatClient.itemDelayEnabled || player == null) return;

        ItemStack stack = player.getStackInHand(hand);
        if (stack.isEmpty()) return;
        if (CheatClient.itemDelayThrowablesOnly && !CheatClient.isThrowableItem(stack)) return;

        long now = System.currentTimeMillis();
        if (now - CheatClient.lastItemUseTime < CheatClient.itemDelayMs) {
            cir.setReturnValue(ActionResult.FAIL);
            return;
        }
        CheatClient.lastItemUseTime = now;
        CheatClient.lastUsedItemStack = stack.copy();
    }
}
