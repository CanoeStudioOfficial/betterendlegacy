package mod.beethoven92.betterendforge.core.duck;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;

/**
 * Duck interface injected into {@link Block} by
 * {@link mod.beethoven92.betterendforge.core.asm.BetterEndTransformer}.
 * Replaces the former Mixin {@code @Invoker("setSoundType")} accessor.
 */
public interface BlockAccessor {

    Block invokeSetSoundType(SoundType soundType);
}
