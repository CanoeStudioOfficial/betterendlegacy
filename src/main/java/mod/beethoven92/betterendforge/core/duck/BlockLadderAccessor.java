package mod.beethoven92.betterendforge.core.duck;

import net.minecraft.block.BlockLadder;

/**
 * Replaces the former Mixin {@code @Invoker("<init>")} declaration.
 */
public interface BlockLadderAccessor {

    static BlockLadder constructNew() {
        return new BlockLadder();
    }
}
