package mod.beethoven92.betterendforge.core.duck;

import net.minecraft.block.BlockWorkbench;

/**
 * Replaces the former Mixin {@code @Invoker("<init>")} declaration.
 * <p>
 * 1.12.2 的构造器是 protected，匿名子类可以直接调用它，不需要访问转换器。
 */
public interface BlockWorkbenchAccessor {

    static BlockWorkbench constructNew() {
        return new BlockWorkbench() {
        };
    }
}
