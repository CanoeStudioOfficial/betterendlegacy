package mod.beethoven92.betterendforge.core.duck;

import net.minecraft.block.BlockWorkbench;

/**
 * Replaces the former Mixin {@code @Invoker("<init>")} declaration.
 */
public interface BlockWorkbenchAccessor {

    static BlockWorkbench constructNew() {
        return new BlockWorkbench();
    }
}
