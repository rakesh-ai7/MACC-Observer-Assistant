package com.macc.observer.placement;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;

/** To add a directional block, add a line here. It must use the six-way FACING property. */
public enum SupportedBlock {
    OBSERVER(Blocks.OBSERVER), PISTON(Blocks.PISTON), STICKY_PISTON(Blocks.STICKY_PISTON),
    DISPENSER(Blocks.DISPENSER), DROPPER(Blocks.DROPPER);

    public final Block block;

    SupportedBlock(Block block) { this.block = block; }

    public static SupportedBlock of(Block block) {
        for (SupportedBlock s : values()) if (s.block == block) return s;
        return null;
    }

    public static SupportedBlock of(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item ? of(item.getBlock()) : null;
    }
}
