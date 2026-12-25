package com.macc.observer.rotation;

import com.macc.observer.MaccObserverAssistant;
import com.macc.observer.config.ModConfig;
import com.macc.observer.network.FacingPayload;
import com.macc.observer.placement.SupportedBlock;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class RotationController {
    private static final Direction[] ORDER =
            {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN};
    private static Direction manual = Direction.NORTH;
    private static Direction pending;
    private static int lastSent = -1;

    private RotationController() {}

    public static void reset() {
        manual = ModConfig.get().defaultDirection;
        pending = null;
        lastSent = -1;
    }

    /** The FACING that will be applied; null means vanilla. */
    public static Direction pending() { return pending; }
    public static Direction manual() { return manual; }

    public static boolean serverSupported() { return ClientPlayNetworking.canSend(FacingPayload.ID); }

    public static boolean active(ItemStack stack) {
        SupportedBlock type = SupportedBlock.of(stack);
        ModConfig c = ModConfig.get();
        return type != null && c.allows(type) && c.smartPlacement && serverSupported();
    }

    public static void prepare(ClientPlayerEntity player, ItemStack stack, BlockHitResult hit) {
        pending = active(stack) ? compute(player, SupportedBlock.of(stack), hit) : null;
    }

    private static Direction compute(ClientPlayerEntity player, SupportedBlock type, BlockHitResult hit) {
        ModConfig c = ModConfig.get();
        if (c.mode == ModConfig.Mode.MANUAL) return manual;
        Direction working; // piston head, item output, or observer redstone output
        switch (c.autoRule) {
            case SURFACE -> working = hit.getSide();
            case TOWARD_PLAYER -> {
                Vec3d d = player.getEyePos().subtract(Vec3d.ofCenter(hit.getBlockPos().offset(hit.getSide())));
                working = Direction.getFacing(d.x, d.y, d.z);
            }
            default -> { return null; } // CAMERA: vanilla already follows the camera
        }
        return type == SupportedBlock.OBSERVER ? working.getOpposite() : working;
    }

    public static void sync() {
        if (!serverSupported()) return;
        int id = pending == null ? -1 : pending.getId();
        if (id != lastSent) {
            ClientPlayNetworking.send(new FacingPayload(id));
            lastSent = id;
            MaccObserverAssistant.debug("sent facing " + pending);
        }
    }

    /** Manual override: leaves automatic mode, starting from the direction currently shown. */
    public static void set(Direction direction) {
        ModConfig c = ModConfig.get();
        manual = direction;
        if (c.mode != ModConfig.Mode.MANUAL) {
            c.mode = ModConfig.Mode.MANUAL;
            ModConfig.save();
        }
        notify("Facing " + direction.getName().toUpperCase());
    }

    public static void rotate(int step) {
        Direction from = ModConfig.get().mode == ModConfig.Mode.AUTOMATIC && pending != null ? pending : manual;
        int i = 0;
        while (ORDER[i] != from) i++;
        set(ORDER[Math.floorMod(i + step, ORDER.length)]);
    }

    public static void notify(String message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (ModConfig.get().notifications && client.player != null)
            client.player.sendMessage(Text.literal(message), true);
    }
}
