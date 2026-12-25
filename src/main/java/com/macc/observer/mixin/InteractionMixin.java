package com.macc.observer.mixin;

import com.macc.observer.rotation.RotationController;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public class InteractionMixin {
    /** Runs before the interact packet is sent, so the server receives the direction first. */
    @Inject(method = "interactBlock", at = @At("HEAD"))
    private void macc$sync(ClientPlayerEntity player, Hand hand, BlockHitResult hit,
                           CallbackInfoReturnable<ActionResult> cir) {
        RotationController.prepare(player, player.getStackInHand(hand), hit);
        RotationController.sync();
    }
}
