package com.macc.observer.preview;

import com.macc.observer.config.ModConfig;
import com.macc.observer.mixin.BlockItemInvoker;
import com.macc.observer.placement.SupportedBlock;
import com.macc.observer.rotation.RotationController;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

/** Recomputed once per client tick, not once per frame. */
public final class PreviewManager {
    /** state is null when placement at pos would fail. */
    public record Preview(BlockPos pos, BlockState state) {}

    private static Preview current;

    private PreviewManager() {}

    public static Preview current() { return current; }

    public static void tick(MinecraftClient client) {
        current = compute(client);
    }

    private static Preview compute(MinecraftClient client) {
        ModConfig c = ModConfig.get();
        if (!c.enabled || client.player == null || client.world == null || client.currentScreen != null) return null;
        Hand hand = client.player.getMainHandStack().isEmpty() ? Hand.OFF_HAND : Hand.MAIN_HAND;
        ItemStack stack = client.player.getStackInHand(hand);
        SupportedBlock type = SupportedBlock.of(stack);
        if (type == null || !c.allows(type) || !(client.crosshairTarget instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK
                || hit.getPos().distanceTo(client.player.getEyePos()) > c.previewDistance) return null;

        RotationController.prepare(client.player, stack, hit);
        if (!c.ghostPreview) return null;
        BlockItem item = (BlockItem) stack.getItem();
        ItemPlacementContext context = item.getPlacementContext(
                new ItemPlacementContext(client.player, hand, stack, hit));
        if (context == null || !context.canPlace()) return null;
        BlockState state = ((BlockItemInvoker) item).macc$placementState(context);
        return new Preview(context.getBlockPos(), state);
    }
}
