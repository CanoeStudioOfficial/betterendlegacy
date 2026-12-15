package mod.beethoven92.betterendforge.core.duck;

import net.minecraft.block.BlockFurnace;

/**
 * Replaces the former Mixin {@code @Accessor("keepInventory")} declaration.
 */
public interface BlockFurnaceAccessor {

    static void setKeepInventory(boolean newValue) {
        BlockFurnace.keepInventory = newValue;
    }
}
