package com.macc.observer.placement;

import com.macc.observer.config.ModConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class PlacementOverride {
    private static final Map<UUID, Direction> SERVER = new ConcurrentHashMap<>();
    /** Set by the client initializer, so this class never loads client code. */
    public static Supplier<Direction> client = () -> null;

    private PlacementOverride() {}

    public static void setServer(UUID player, int id) {
        if (id >= 0 && id < 6) SERVER.put(player, Direction.byId(id));
        else SERVER.remove(player);
    }

    /** Returns the vanilla state, the re-oriented state, or null if that orientation cannot be placed. */
    public static BlockState apply(ItemPlacementContext context, BlockState state) {
        PlayerEntity player = context.getPlayer();
        if (state == null || player == null) return state;
        SupportedBlock type = SupportedBlock.of(state.getBlock());
        if (type == null || !ModConfig.get().allows(type)) return state;
        Direction wanted = context.getWorld().isClient ? client.get() : SERVER.get(player.getUuid());
        if (wanted == null || !state.contains(Properties.FACING)) return state;
        BlockState result = state.with(Properties.FACING, wanted);
        boolean valid = result.canPlaceAt(context.getWorld(), context.getBlockPos())
                && context.getWorld().canPlace(result, context.getBlockPos(), ShapeContext.of(player));
        return valid ? result : null;
    }
}
